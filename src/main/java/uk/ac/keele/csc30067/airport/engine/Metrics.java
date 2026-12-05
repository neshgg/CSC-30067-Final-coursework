/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.engine;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.SimulationParameters;
import uk.ac.keele.csc30067.airport.Station;

/**
 * Collects statistics on a run of the concurrent simulation and prints a
 * summary at the end.
 *
 * <p>
 * The use of the stations is recorded automatically by {@link Station}; the
 * events of the flights are recorded by the printing methods of
 * {@link ConcurrentAirport}. All methods are thread-safe.
 *
 * <p>
 * The <b>overlap</b> is the total time during which stations were in use,
 * divided by the elapsed time: a value close to 1 means that the stations were
 * used one at a time; larger values mean that activities overlapped (at most
 * {@code NUM_GATES + 1}).
 *
 * @author marcoortolani
 */
public class Metrics {
    private final long startTime = System.nanoTime();
    private final Map<String, Long> generatedAt = new ConcurrentHashMap<>();
    private final Map<String, Long> servicedAt = new ConcurrentHashMap<>();

    private int generated;
    private int landed;
    private int serviced;
    private int departed;
    private int errors;
    private int busyStations;
    private int maxBusyStations;
    private int busyGates;
    private int maxBusyGates;
    private long runwayBusyNanos;
    private long gatesBusyNanos;
    private long totalLandingWait;
    private long maxLandingWait;
    private long totalDepartureWait;
    private long maxDepartureWait;
    private int lowestFuelAtLanding = Integer.MAX_VALUE;
    private int landedWithoutFuel;
    private int maxOvertakes;
    private int legacyFlights;
    private int emergencies;

    /**
     * Records that a flight was generated.
     *
     * @param flight the flight
     */
    public synchronized void flightGenerated(Flight flight) {
        generated++;
        generatedAt.put(flight.getCallsign(), System.nanoTime());
    }

    /**
     * Records that a flight has landed.
     *
     * @param flight the flight
     */
    public synchronized void flightLanded(Flight flight) {
        landed++;
        Long t = generatedAt.get(flight.getCallsign());
        if (t != null) {
            long wait = System.nanoTime() - t;
            totalLandingWait += wait;
            maxLandingWait = Math.max(maxLandingWait, wait);
        }
        int fuel = flight.getFuelRemaining();
        lowestFuelAtLanding = Math.min(lowestFuelAtLanding, fuel);
        if (fuel <= 0) {
            landedWithoutFuel++;
        }
    }

    /**
     * Records that a flight has been serviced at its gate.
     *
     * @param flight the flight
     */
    public synchronized void flightServiced(Flight flight) {
        serviced++;
        servicedAt.put(flight.getCallsign(), System.nanoTime());
    }

    /**
     * Records that a flight has taken off.
     *
     * @param flight    the flight
     * @param overtakes the number of arrivals that overtook it at the runway
     */
    public synchronized void flightDeparted(Flight flight, int overtakes) {
        departed++;
        maxOvertakes = Math.max(maxOvertakes, overtakes);
        Long t = servicedAt.get(flight.getCallsign());
        if (t != null) {
            long wait = System.nanoTime() - t;
            totalDepartureWait += wait;
            maxDepartureWait = Math.max(maxDepartureWait, wait);
        }
    }

    /**
     * Records how many of the generated flights came from the legacy systems
     * and how many received emergency handling.
     *
     * @param legacy      the number of flights from the legacy systems
     * @param emergency   the number of flights with emergency handling
     */
    public synchronized void recordMix(int legacy, int emergency) {
        legacyFlights = legacy;
        emergencies = emergency;
    }

    /**
     * Records that two flights were inside a station at the same time.
     *
     * @param station the station
     */
    public synchronized void stationError(Station station) {
        errors++;
    }

    /**
     * Records that a flight started using a station.
     *
     * @param station the station
     */
    public synchronized void stationEntered(Station station) {
        busyStations++;
        maxBusyStations = Math.max(maxBusyStations, busyStations);
        if (station.getKind() == Station.Kind.GATE) {
            busyGates++;
            maxBusyGates = Math.max(maxBusyGates, busyGates);
        }
    }

    /**
     * Records that a flight stopped using a station.
     *
     * @param station the station
     * @param nanos   how long the station was used, in nanoseconds
     */
    public synchronized void stationLeft(Station station, long nanos) {
        busyStations--;
        if (station.getKind() == Station.Kind.GATE) {
            busyGates--;
            gatesBusyNanos += nanos;
        } else {
            runwayBusyNanos += nanos;
        }
    }

    /**
     * Returns the number of flights that have landed.
     *
     * @return the number of flights that have landed
     */
    public synchronized int getLanded() {
        return landed;
    }

    /**
     * Returns the number of flights that have taken off.
     *
     * @return the number of flights that have taken off
     */
    public synchronized int getDeparted() {
        return departed;
    }

    /**
     * Returns the number of times two flights were inside a station together.
     *
     * @return the number of station errors
     */
    public synchronized int getErrors() {
        return errors;
    }

    /**
     * Returns the largest number of arrivals that overtook one departure.
     *
     * @return the maximum number of overtakes
     */
    public synchronized int getMaxOvertakes() {
        return maxOvertakes;
    }

    /**
     * Returns the overlap achieved so far (see the class documentation).
     *
     * @return the overlap
     */
    public synchronized double getOverlap() {
        long elapsed = System.nanoTime() - startTime;
        return elapsed == 0 ? 0 : (double) (runwayBusyNanos + gatesBusyNanos) / elapsed;
    }

    /**
     * Returns the summary of the run.
     *
     * @return the summary, on several lines
     */
    public synchronized String summary() {
        long elapsed = System.nanoTime() - startTime;
        StringBuilder sb = new StringBuilder();
        sb.append("==== Metrics summary ====\n");
        sb.append(String.format("Parameters: %s%n", SimulationParameters.describe()));
        sb.append(String.format("Flights generated/landed/serviced/departed: %d/%d/%d/%d%n",
                generated, landed, serviced, departed));
        sb.append(String.format("Of which from the legacy systems: %d, with emergency handling: %d%n",
                legacyFlights, emergencies));
        sb.append(String.format("Elapsed time: %.1f min%n", min(elapsed)));
        sb.append(String.format("Runway busy: %.1f min (%.0f%%)%n", min(runwayBusyNanos),
                100.0 * runwayBusyNanos / elapsed));
        sb.append(String.format("Gates busy: %.1f min, on average %.2f gates at a time, at most %d of %d%n",
                min(gatesBusyNanos), (double) gatesBusyNanos / elapsed, maxBusyGates,
                SimulationParameters.NUM_GATES));
        sb.append(String.format("Overlap (station busy time / elapsed): %.2f, at most %d stations busy%n",
                (double) (runwayBusyNanos + gatesBusyNanos) / elapsed, maxBusyStations));
        sb.append(String.format("Landing wait (generated to landed): average %.1f min, max %.1f min%n",
                landed == 0 ? 0 : min(totalLandingWait / landed), min(maxLandingWait)));
        sb.append(String.format("Departure wait (serviced to take-off): average %.1f min, max %.1f min%n",
                departed == 0 ? 0 : min(totalDepartureWait / departed), min(maxDepartureWait)));
        sb.append(String.format("Lowest fuel at landing: %s min, flights landed without fuel: %d%n",
                landed == 0 ? "-" : String.valueOf(lowestFuelAtLanding), landedWithoutFuel));
        sb.append(String.format("Max overtakes of a departure: %d (limit %d)%n", maxOvertakes,
                SimulationParameters.MAX_OVERTAKES));
        sb.append(String.format("Station errors: %d%n", errors));
        return sb.toString();
    }

    /**
     * Prints the summary of the run on standard output.
     */
    public void printSummary() {
        System.out.print(summary());
    }

    /**
     * Converts nanoseconds into simulated minutes.
     *
     * @param nanos a time in nanoseconds
     * @return the same time in simulated minutes
     */
    private static double min(long nanos) {
        return SimulationParameters.toMinutes(nanos);
    }
}
