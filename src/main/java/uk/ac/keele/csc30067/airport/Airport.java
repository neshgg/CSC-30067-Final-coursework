/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

import java.util.List;
import java.util.stream.Collectors;

import uk.ac.keele.csc30067.airport.engine.FlightGenerator;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

/**
 * A sequential airport (Task 2): flights are generated, queued, landed,
 * serviced and sent off one step at a time, in a single thread.
 *
 * <p>
 * This class creates the flights ({@link #generateFlights(int)}): native
 * flights, flights from the legacy systems ({@link #createLegacyFlight}) and
 * flights with emergency handling ({@link #createEmergency}). Subclasses
 * provide the two queues and the simulation ({@link #simulate()}), and use the
 * printing methods of this class to show its steps.
 *
 * @author marcoortolani
 */
public abstract class Airport {
    private final FlightGenerator generator;

    /**
     * Creates the airport. The percentages of flights from the legacy systems
     * and with emergency handling are those in {@link SimulationParameters}.
     */
    protected Airport() {
        this(SimulationParameters.LEGACY_PERCENT, SimulationParameters.EMERGENCY_PERCENT);
    }

    /**
     * Creates the airport, with the given percentages of flights from the
     * legacy systems and with emergency handling.
     *
     * @param legacyPercent    the percentage of flights from the legacy systems
     * @param emergencyPercent the percentage of flights with emergency handling
     */
    protected Airport(int legacyPercent, int emergencyPercent) {
        generator = new FlightGenerator(SimulationParameters.SEED, SimulationParameters.NUM_FLIGHTS,
                legacyPercent, emergencyPercent, this::createLegacyFlight, this::createEmergency);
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
     * Generates the flights that arrive in one simulated minute (between zero
     * and two).
     *
     * @param minute the current simulated minute
     * @return the flights generated (possibly none)
     */
    protected List<Flight> generateFlights(int minute) {
        return generator.generate(minute);
    }

    /**
     * Returns whether all the flights ({@link SimulationParameters#NUM_FLIGHTS})
     * have been generated.
     *
     * @return true if no more flights will be generated
     */
    protected boolean allFlightsGenerated() {
        return generator.isFinished();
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
     * Runs the simulation.
     *
     * @throws InterruptedException if interrupted
     */
    public abstract void simulate() throws InterruptedException;

    /**
     * Prints the start of a simulated minute.
     *
     * @param minute the current minute
     */
    public void printMinute(int minute) {
        System.out.printf("--- minute %d ---%n", minute);
    }

    /**
     * Prints that a flight was generated.
     *
     * @param flight the flight
     */
    public void printGenerated(Flight flight) {
        System.out.println("  new arrival   " + Flight.describe(flight));
    }

    /**
     * Prints the content of both queues, in priority order.
     */
    public void printQueues() {
        System.out.println("  landing   [" + list(getLandingQueue().snapshot(), true) + "]");
        System.out.println("  departure [" + list(getDepartureQueue().snapshot(), false) + "]");
    }

    /**
     * Prints that a flight has landed.
     *
     * @param flight the flight
     */
    public void printLanded(Flight flight) {
        System.out.println("  landed        " + Flight.describe(flight));
    }

    /**
     * Prints that a flight has been serviced at its gate.
     *
     * @param flight the flight
     */
    public void printServiced(Flight flight) {
        System.out.println("  serviced      " + Flight.describe(flight));
    }

    /**
     * Prints that a flight has taken off.
     *
     * @param flight the flight
     */
    public void printTakenOff(Flight flight) {
        System.out.println("  taken off     " + Flight.describe(flight));
    }

    /**
     * Formats a list of flights compactly: callsign followed by fuel (for
     * arrivals) or scheduled time (for departures).
     *
     * @param flights the flights
     * @param fuel    whether to show the fuel rather than the scheduled time
     * @return the formatted list
     */
    private static String list(List<Flight> flights, boolean fuel) {
        return flights.stream()
                .map(f -> f.getCallsign() + (fuel ? "/f" + f.getFuelRemaining() : "/t" + f.getScheduledTime()))
                .collect(Collectors.joining(" "));
    }
}
