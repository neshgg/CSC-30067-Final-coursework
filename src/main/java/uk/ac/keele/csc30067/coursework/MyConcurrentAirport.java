/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.DepartureFlight;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;
import uk.ac.keele.csc30067.airport.SimulationParameters;
import uk.ac.keele.csc30067.airport.Station;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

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
        // Adapt incoming legacy records for the concurrent landing queue
        return new LegacyFlight(record);
    }

    @Override
    protected Flight createEmergency(Flight flight) {
        // Reuse the existing wrapper if emergency handling was already applied
        return EmergencyFlight.wrap(flight);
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
        return new Thread(() -> {
            try {
                // Keep taking arrivals until the landing queue is closed and empty
                Flight flight;
                while ((flight = landing.remove()) != null) {
                    getRunway().work(SimulationParameters.LANDING_MINUTES);
                    printLanded(flight);

                    Station gate = getGate(flight.getGate());
                    gate.work(SimulationParameters.SERVICE_MINUTES);
                    printServiced(flight);

                    departure.add(DepartureFlight.turnaround(flight));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, name);
    }

    @Override
    protected Thread createDepartureHandler(String name) {
        return new Thread(() -> {
            try {
                // Keep taking departures until the departure queue is closed and empty
                Flight flight;
                while ((flight = departure.remove()) != null) {
                    getRunway().work(SimulationParameters.TAKE_OFF_MINUTES);
                    printTakenOff(flight, 0);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, name);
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
