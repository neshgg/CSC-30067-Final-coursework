/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import java.util.ArrayDeque;
import java.util.Deque;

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
 * <b>Design choices (Tasks 1 and 2).</b>
 * Legacy arrivals are handled via the Adapter pattern: {@link LegacyFlight}
 * implements {@link Flight} and wraps a {@link LegacyInboundRecord} without
 * modifying the legacy package. It converts fuel on board from kilograms to
 * minutes using {@code getFuelOnBoardKg() / getBurnRateKgPerMinute()} and
 * updates each {@code tick()}.
 * Emergency handling uses the Decorator pattern: {@link EmergencyFlight} wraps
 * any {@link Flight} (including {@link LegacyFlight}), delegates {@code tick()}
 * so fuel keeps decreasing, and overrides {@code getFuelRemaining()} to
 * return half the wrapped value. To prevent
 * stacking (50% rather than 25%), the constructor unwraps an existing
 * {@code EmergencyFlight} and {@code EmergencyFlight.wrap(Flight)} reuses it;
 * both {@link MyAirport} and {@link MyConcurrentAirport} delegate to these
 * classes through {@code createLegacyFlight} and {@code createEmergency}.
 * For Task 2, {@link LandingQueue} and {@link DepartureQueue} each wrap a
 * {@link java.util.PriorityQueue} with a dedicated {@link java.util.Comparator}:
 * landing orders by lowest fuel remaining then earliest scheduled arrival time,
 * while departure orders by earliest scheduled departure time then highest
 * passenger count. 
 * {@code LandingQueue.tick()} removes all flights, calls {@code tick()} on
 * each, and re-inserts them so priority order stays valid—including when
 * emergency flights drop fuel on alternating ticks. Both queues implement
 * {@code snapshot()} by copying and sorting so output always reflects service
 * order.
 *
 * <p>
 * <b>Concurrent access.</b>
 * {@link ConcurrentLandingQueue} and {@link ConcurrentDepartureQueue} access the
 * {@link java.util.PriorityQueue} with {@code synchronized},
 * {@code wait()}, and {@code notifyAll()} to enforce bounded capacity without
 * busy waiting. The runway and gates are coordinated by a single monitor
 * ({@code lock}) that tracks boolean occupancy flags ({@code runwayBusy} and
 * {@code gateBusy[]}). Threads acquire permission inside
 * {@code synchronized (lock)} and then call {@code Station.work(...)} 
 * so different gates can service flights concurrently with zero
 * overlapping access to any {@code Station}.
 *
 * <p>
 * <b>Shutdown.</b>
 * When the arrival generator finishes, it calls {@code close()} on the landing
 * queue, which sets {@code closed = true} and calls {@code notifyAll()}. Once
 * done, {@code remove()} returns {@code null} and each arrival handler exits
 * cleanly. The simulation then closes the departure queue so all departure
 * handlers drain remaining flights and terminate cleanly.
 *
 * <p>
 * <b>Deadlock and livelock.</b>
 * Deadlock is prevented by design: neither arrivals nor departures ever hold
 * one resource while blocking for another. Both acquire the runway and their
 * target gate atomically inside {@code synchronized (lock)} before begining 
 * their job. Arrivals release the runway as soon as landing
 * finishes while keeping the gate for servicing. There are no timeouts,
 * retries, or random delays.
 *
 * <p>
 * <b>Starvation.</b>
 * Arrivals take precedence over departures, but waiting departures are tracked
 * in a FIFO queue. Whenever an arrival uses the
 * runway ahead of waiting departures, each waiting departure's overtake count
 * is incremented. Once the top departure reaches
 * {@code SimulationParameters.MAX_OVERTAKES}, arrivals yield so it clears onto
 * the runway (even if its gate is temporarily busy, which frees promptly once
 * the current occupant finishes servicing). Gate requests wait  and are woken 
 * on every release.
 *
 * <p>
 * <b>Testing.</b>
 * Verified with {@code mvn verify} (compilation and Checkstyle) and by running
 * {@link MyConcurrentAirport} with the default parameters. All 30 flights
 * completed (30/30/30/30, 6 legacy, 3 emergency) in 134.6 min elapsed time with
 * 0 station errors, 67% runway utilisation, 1.88 overlap, and a maximum of 3 overtakes (within the limit of 3).
 *
 * <p>

 * GenAI was used to assist in polishing the report above. 
 *
 
 * <pre><p>
 * ==== Metrics summary ====
Parameters: gates=4 maxLandingQueue=5 maxDepartureQueue=3 flights=30 legacy/emergency=30/15% arrivalHandlers=4 departureHandlers=2 maxOvertakes=3 landing/service/takeOff=1/5/1min generatorInterval=2min tick=20ms seed=30067
Flights generated/landed/serviced/departed: 30/30/30/30
Of which from the legacy systems: 6, with emergency handling: 3
Elapsed time: 134.6 min
Runway busy: 89.8 min (67%)
Gates busy: 162.8 min, on average 1.21 gates at a time, at most 3 of 4
Overlap (station busy time / elapsed): 1.88, at most 3 stations busy
Landing wait (generated to landed): average 18.0 min, max 47.0 min
Departure wait (serviced to take-off): average 24.7 min, max 42.2 min
Lowest fuel at landing: 4 min, flights landed without fuel: 0
Max overtakes of a departure: 3 (limit 3)
Station errors: 0
 * 
 * 
 *</pre>
 * @author 25022852
 */
public class MyConcurrentAirport extends ConcurrentAirport {
    private final FlightQueue landing = new ConcurrentLandingQueue(SimulationParameters.MAX_LANDING_QUEUE);
    private final FlightQueue departure = new ConcurrentDepartureQueue(SimulationParameters.MAX_DEPARTURE_QUEUE);

    // Single coordinator monitor for runway + gates (prevents hold-and-wait deadlock)
    private final Object lock = new Object();
    private boolean runwayBusy = false;
    private final boolean[] gateBusy = new boolean[SimulationParameters.NUM_GATES];
    private int waitingArrivals = 0;

    // Tracks waiting departures in FIFO order so overtakes are bounded fairly
    private final Deque<WaitingDeparture> waitingDepartures = new ArrayDeque<>();

    private static final class WaitingDeparture {
        private final int gate;
        private int overtakes = 0;

        private WaitingDeparture(int gate) {
            this.gate = gate;
        }
    }

    private void acquireForLanding(int gate) throws InterruptedException {
        synchronized (lock) {
            waitingArrivals++;
            try {
                while (runwayBusy || gateBusy[gate] || departureMustGoFirst()) {
                    lock.wait();
                }
                // Count this landing as an overtake for any departures waiting ahead of it
                for (WaitingDeparture dep : waitingDepartures) {
                    dep.overtakes++;
                }
                runwayBusy = true;
                gateBusy[gate] = true;
            } finally {
                waitingArrivals--;
            }
        }
    }

    private void releaseRunwayAfterLanding() {
        synchronized (lock) {
            runwayBusy = false;
            lock.notifyAll();
        }
    }

    private void releaseGate(int gate) {
        synchronized (lock) {
            gateBusy[gate] = false;
            lock.notifyAll();
        }
    }

    private int acquireForTakeOff(int gate) throws InterruptedException {
        synchronized (lock) {
            WaitingDeparture ticket = new WaitingDeparture(gate);
            waitingDepartures.addLast(ticket);
            try {
                while (runwayBusy || gateBusy[gate] || !canDepartureProceed(ticket)) {
                    lock.wait();
                }
                waitingDepartures.remove(ticket);
                runwayBusy = true;
                gateBusy[gate] = true;
                return ticket.overtakes;
            } catch (InterruptedException e) {
                waitingDepartures.remove(ticket);
                lock.notifyAll();
                throw e;
            }
        }
    }

    private void releaseAfterTakeOff(int gate) {
        synchronized (lock) {
            runwayBusy = false;
            gateBusy[gate] = false;
            lock.notifyAll();
        }
    }

    private boolean departureMustGoFirst() {
        if (waitingDepartures.isEmpty()) {
            return false;
        }
        WaitingDeparture first = waitingDepartures.peekFirst();
        return first.overtakes >= SimulationParameters.MAX_OVERTAKES;
    }

    private boolean canDepartureProceed(WaitingDeparture ticket) {
        if (waitingArrivals == 0) {
            return true;
        }
        // Only bypass waiting arrivals when this departure is at the front and hit the limit
        return waitingDepartures.peekFirst() == ticket
                && ticket.overtakes >= SimulationParameters.MAX_OVERTAKES;
    }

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
                    int gateIndex = flight.getGate();
                    Station gate = getGate(gateIndex);

                    // Hold runway and gate atomically to land/dock, then free the runway
                    acquireForLanding(gateIndex);
                    try {
                        getRunway().work(SimulationParameters.LANDING_MINUTES);
                        printLanded(flight);
                    } finally {
                        releaseRunwayAfterLanding();
                    }

                    // Service at the gate without holding the runway
                    try {
                        gate.work(SimulationParameters.SERVICE_MINUTES);
                        printServiced(flight);
                    } finally {
                        releaseGate(gateIndex);
                    }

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
                    int gateIndex = flight.getGate();
                    int overtakes = acquireForTakeOff(gateIndex);
                    try {
                        getRunway().work(SimulationParameters.TAKE_OFF_MINUTES);
                        printTakenOff(flight, overtakes);
                    } finally {
                        releaseAfterTakeOff(gateIndex);
                    }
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
