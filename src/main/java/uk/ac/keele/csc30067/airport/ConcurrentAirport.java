/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

import java.util.ArrayList;
import java.util.List;

import uk.ac.keele.csc30067.airport.engine.ArrivalGenerator;
import uk.ac.keele.csc30067.airport.engine.Clock;
import uk.ac.keele.csc30067.airport.engine.FlightGenerator;
import uk.ac.keele.csc30067.airport.engine.Metrics;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

/**
 * A concurrent airport (Tasks 3 and 4): flights are generated, landed,
 * serviced and sent off by several threads at the same time.
 *
 * <p>
 * This class creates the {@link Metrics}, the runway and the
 * {@link SimulationParameters#NUM_GATES} gates, and runs the simulation
 * ({@link #simulate()}): it starts the clock, the arrival generator and the
 * handlers, and stops them when all the flights have left. Subclasses provide
 * the two queues and the handlers, and use the printing methods of this class
 * to show and record the events of the flights. The printing
 * methods are thread-safe; they print only if
 * {@link SimulationParameters#VERBOSE} is true, but always record the event in
 * the metrics.
 *
 * @author marcoortolani
 */
public abstract class ConcurrentAirport {
    private final long startTime = System.nanoTime();
    private final Metrics metrics = new Metrics();
    private final Station runway = new Station("Runway", Station.Kind.RUNWAY, metrics);
    private final Station[] gates = new Station[SimulationParameters.NUM_GATES];
    private final FlightGenerator flights = new FlightGenerator(SimulationParameters.SEED,
            SimulationParameters.NUM_FLIGHTS, SimulationParameters.LEGACY_PERCENT,
            SimulationParameters.EMERGENCY_PERCENT, this::createLegacyFlight, this::createEmergency);

    /**
     * Creates the airport, with its runway and gates.
     */
    protected ConcurrentAirport() {
        for (int i = 0; i < gates.length; i++) {
            gates[i] = new Station("Gate " + i, Station.Kind.GATE, metrics);
        }
    }

    /**
     * Returns a flight for a record of the legacy systems (Task 1). The
     * provided code calls this method every time it generates a flight from
     * the legacy systems.
     *
     * <p>
     * Override it to return your flight; until then it throws an exception.
     * To run the simulation before completing Task 1, set
     * {@link SimulationParameters#LEGACY_PERCENT} to 0.
     *
     * @param record the record of the flight
     * @return the flight
     */
    protected Flight createLegacyFlight(LegacyInboundRecord record) {
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Returns the given flight with emergency handling (Task 1). The provided
     * code calls this method every time it gives emergency handling to a
     * flight, sometimes twice on the same flight.
     *
     * <p>
     * Override it to return your flight; until then it throws an exception.
     * To run the simulation before completing Task 1, set
     * {@link SimulationParameters#EMERGENCY_PERCENT} to 0.
     *
     * @param flight the flight
     * @return the flight with emergency handling
     */
    protected Flight createEmergency(Flight flight) {
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Returns the landing queue.
     *
     * @return the landing queue
     */
    public abstract FlightQueue getLandingQueue();

    /**
     * Returns the departure queue.
     *
     * @return the departure queue
     */
    public abstract FlightQueue getDepartureQueue();

    /**
     * Creates an arrival handler: a thread that repeatedly takes the most
     * urgent flight from the landing queue, lands it, services it and places
     * it in the departure queue, and stops when the landing queue is closed
     * and empty.
     *
     * @param name the name of the thread
     * @return the arrival handler, not started yet
     */
    protected abstract Thread createArrivalHandler(String name);

    /**
     * Creates a departure handler: a thread that repeatedly takes the first
     * flight from the departure queue and sends it off, and stops when the
     * departure queue is closed and empty.
     *
     * @param name the name of the thread
     * @return the departure handler, not started yet
     */
    protected abstract Thread createDepartureHandler(String name);

    /**
     * Runs the simulation: starts the clock, the arrival generator and the
     * handlers ({@link SimulationParameters#NUM_ARRIVAL_HANDLERS} and
     * {@link SimulationParameters#NUM_DEPARTURE_HANDLERS}), waits until all the
     * flights have left, stops the clock and prints the metrics summary.
     *
     * <p>
     * Termination: the generator closes the landing queue after the last
     * flight, and each arrival handler must stop when the landing queue is
     * closed and empty. When all the arrival handlers have stopped, no flight
     * can enter the departure queue any more, so this method closes it, and
     * each departure handler must stop when it is empty.
     *
     * @throws InterruptedException if interrupted while waiting for the threads
     */
    public void simulate() throws InterruptedException {
        Clock clock = new Clock(getLandingQueue());
        ArrivalGenerator generator = new ArrivalGenerator(this, flights, clock);
        List<Thread> arrivals = new ArrayList<>();
        for (int i = 0; i < SimulationParameters.NUM_ARRIVAL_HANDLERS; i++) {
            arrivals.add(createArrivalHandler("Arrival-" + i));
        }
        List<Thread> departures = new ArrayList<>();
        for (int i = 0; i < SimulationParameters.NUM_DEPARTURE_HANDLERS; i++) {
            departures.add(createDepartureHandler("Departure-" + i));
        }

        clock.start();
        generator.start();
        arrivals.forEach(Thread::start);
        departures.forEach(Thread::start);

        generator.join();
        for (Thread t : arrivals) {
            t.join();
        }
        getDepartureQueue().close();
        for (Thread t : departures) {
            t.join();
        }
        clock.shutdown();
        metrics.recordMix(flights.getLegacyCount(), flights.getEmergencyCount());
        metrics.printSummary();
    }

    /**
     * Returns the metrics of this airport.
     *
     * @return the metrics
     */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Returns the runway.
     *
     * @return the runway
     */
    public Station getRunway() {
        return runway;
    }

    /**
     * Returns a gate.
     *
     * @param gate the number of the gate, from 0 to {@code NUM_GATES - 1}
     * @return the gate
     */
    public Station getGate(int gate) {
        return gates[gate];
    }

    /**
     * Returns the number of gates.
     *
     * @return the number of gates
     */
    public int getNumGates() {
        return gates.length;
    }

    /**
     * Prints and records that a flight was generated.
     *
     * @param flight the flight
     */
    public void printGenerated(Flight flight) {
        metrics.flightGenerated(flight);
        log("new arrival  " + Flight.describe(flight));
    }

    /**
     * Prints and records that a flight has landed (and docked at its gate).
     *
     * @param flight the flight
     */
    public void printLanded(Flight flight) {
        metrics.flightLanded(flight);
        log("landed       " + Flight.describe(flight));
    }

    /**
     * Prints and records that a flight has been serviced at its gate.
     *
     * @param flight the flight
     */
    public void printServiced(Flight flight) {
        metrics.flightServiced(flight);
        log("serviced     " + Flight.describe(flight));
    }

    /**
     * Prints and records that a flight has taken off.
     *
     * @param flight    the flight
     * @param overtakes the number of arrivals that overtook the flight at the
     *                  runway while it was waiting
     */
    public void printTakenOff(Flight flight, int overtakes) {
        metrics.flightDeparted(flight, overtakes);
        log("taken off    " + Flight.describe(flight) + " overtaken " + overtakes + " times");
    }

    /**
     * Prints a message, with the elapsed time and the name of the current
     * thread, if {@link SimulationParameters#VERBOSE} is true.
     *
     * @param message the message
     */
    public void log(String message) {
        if (SimulationParameters.VERBOSE) {
            double minutes = SimulationParameters.toMinutes(System.nanoTime() - startTime);
            System.out.printf("%6.1f min  %-12s %s%n", minutes, Thread.currentThread().getName(), message);
        }
    }
}
