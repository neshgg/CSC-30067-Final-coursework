/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.Airport;
import uk.ac.keele.csc30067.airport.DepartureFlight;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * The sequential airport of Task 2.
 *
 * <p>
 * The simulation loop in {@link #simulate()} is complete. It uses your
 * {@link LandingQueue} and {@link DepartureQueue} and, through the two methods
 * of Task 1, your flights.
 *
 * @author xxxxxxxx
 */
public class MyAirport extends Airport {
    private final FlightQueue landing = new LandingQueue();
    private final FlightQueue departure = new DepartureQueue();

    @Override
    protected Flight createLegacyFlight(LegacyInboundRecord record) {
        // TODO (Task 1): return your flight for the record
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    protected Flight createEmergency(Flight flight) {
        // TODO (Task 1): return the flight with emergency handling
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public FlightQueue getLandingQueue() {
        return landing;
    }

    @Override
    public FlightQueue getDepartureQueue() {
        return departure;
    }

    /**
     * Runs the simulation, one minute at a time, until all the flights have
     * been generated and have left. At each minute, at most one flight lands
     * and at most one takes off, if its scheduled departure time has come.
     *
     * @throws InterruptedException if interrupted
     */
    @Override
    public void simulate() throws InterruptedException {
        int minute = 0;
        while (!allFlightsGenerated() || !landing.isEmpty() || !departure.isEmpty()) {
            printMinute(minute);
            for (Flight f : generateFlights(minute)) {
                landing.add(f);
                printGenerated(f);
            }
            landing.tick();
            printQueues();
            Flight arrival = landing.remove();
            if (arrival != null) {
                printLanded(arrival);
                printServiced(arrival);
                departure.add(DepartureFlight.turnaround(arrival));
            }
            Flight next = departure.peek();
            if (next != null && next.getScheduledTime() <= minute) {
                printTakenOff(departure.remove());
            }
            minute++;
        }
    }

    /**
     * Runs the sequential simulation.
     *
     * @param args command line arguments (not used)
     * @throws InterruptedException if interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        new MyAirport().simulate();
    }
}
