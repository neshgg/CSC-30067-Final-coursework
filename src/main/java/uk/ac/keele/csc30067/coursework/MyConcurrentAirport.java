/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;
import uk.ac.keele.csc30067.airport.SimulationParameters;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * The concurrent airport of Tasks 3 and 4.
 *
 * <h2>Report</h2>
 *
 * <p>
 * <b>Design choices (Tasks 1 and 2).</b> TODO
 *
 * <p>
 * <b>Concurrent access.</b> TODO
 *
 * <p>
 * <b>Shutdown.</b> TODO
 *
 * <p>
 * <b>Deadlock and livelock.</b> TODO
 *
 * <p>
 * <b>Starvation.</b> TODO
 *
 * <p>
 * <b>Testing.</b> TODO
 *
 * <pre>
 * TODO: paste the Metrics summary of one of your runs here
 * </pre>
 *
 * <p>
 * TODO: acknowledgement of the use of GenAI, or statement that GenAI was not used.
 *
 * @author xxxxxxxx
 */
public class MyConcurrentAirport extends ConcurrentAirport {
    private final FlightQueue landing = new ConcurrentLandingQueue(SimulationParameters.MAX_LANDING_QUEUE);
    private final FlightQueue departure = new ConcurrentDepartureQueue(SimulationParameters.MAX_DEPARTURE_QUEUE);

    @Override
    protected Flight createLegacyFlight(LegacyInboundRecord record) {
        // TODO (Task 1): return your flight for the record (as in MyAirport)
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    protected Flight createEmergency(Flight flight) {
        // TODO (Task 1): return the flight with emergency handling (as in MyAirport)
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

    @Override
    protected Thread createArrivalHandler(String name) {
        // TODO (Task 3): return a new arrival handler with the given name
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    protected Thread createDepartureHandler(String name) {
        // TODO (Task 3): return a new departure handler with the given name
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Runs the concurrent simulation.
     *
     * @param args command line arguments (not used)
     * @throws InterruptedException if interrupted
     */
    public static void main(String[] args) throws InterruptedException {
        new MyConcurrentAirport().simulate();
    }
}
