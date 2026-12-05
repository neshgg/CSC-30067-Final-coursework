/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

/**
 * Parameters of the simulation.
 *
 * <p>
 * The values below are an initial choice: you can change the defaults to
 * experiment, but your code must work for <b>any meaningful choice</b> of the
 * parameters (at least one gate, one handler of each kind, queues of capacity
 * at least one, non-negative times).
 *
 * <p>
 * Each value can also be overridden without recompiling, through a system
 * property with the name shown in its documentation, for instance:
 * {@code mvn exec:java -Dairport.numGates=1 -Dairport.verbose=false}.
 *
 * <p>
 * All times are in simulated minutes: one minute is one tick of the clock.
 * The only exception is {@link #TICK_LENGTH}, the real duration of a minute in
 * milliseconds, which sets the speed of the concurrent simulation: for
 * instance, with the default values a flight is serviced at its gate in
 * {@link #SERVICE_MINUTES} = 5 minutes, which take 5 &times; 20 = 100 ms.
 *
 * @author marcoortolani
 */
public final class SimulationParameters {

    /** Number of gates (property {@code airport.numGates}). */
    public static final int NUM_GATES = intParam("airport.numGates", 4);

    /** Capacity of the landing queue in Tasks 3 and 4 ({@code airport.maxLandingQueue}). */
    public static final int MAX_LANDING_QUEUE = intParam("airport.maxLandingQueue", 5);

    /** Capacity of the departure queue in Tasks 3 and 4 ({@code airport.maxDepartureQueue}). */
    public static final int MAX_DEPARTURE_QUEUE = intParam("airport.maxDepartureQueue", 3);

    /** Number of flights produced by the generator ({@code airport.numFlights}). */
    public static final int NUM_FLIGHTS = intParam("airport.numFlights", 30);

    /**
     * Percentage of the generated flights that come from the legacy systems
     * ({@code airport.legacyPercent}). Set it to 0 to run the simulation
     * before completing Task 1.
     */
    public static final int LEGACY_PERCENT = intParam("airport.legacyPercent", 30);

    /**
     * Percentage of the generated flights that receive emergency handling
     * ({@code airport.emergencyPercent}). Set it to 0 to run the simulation
     * before completing Task 1.
     */
    public static final int EMERGENCY_PERCENT = intParam("airport.emergencyPercent", 15);

    /** Number of arrival handler threads ({@code airport.numArrivalHandlers}). */
    public static final int NUM_ARRIVAL_HANDLERS = intParam("airport.numArrivalHandlers", 4);

    /** Number of departure handler threads ({@code airport.numDepartureHandlers}). */
    public static final int NUM_DEPARTURE_HANDLERS = intParam("airport.numDepartureHandlers", 2);

    /**
     * Maximum number of arrivals that may overtake a waiting departure at the
     * runway ({@code airport.maxOvertakes}).
     */
    public static final int MAX_OVERTAKES = intParam("airport.maxOvertakes", 3);

    /** Time to land, in minutes ({@code airport.landingMinutes}). */
    public static final int LANDING_MINUTES = intParam("airport.landingMinutes", 1);

    /** Time to service a flight at its gate, in minutes ({@code airport.serviceMinutes}). */
    public static final int SERVICE_MINUTES = intParam("airport.serviceMinutes", 5);

    /** Time to take off, in minutes ({@code airport.takeOffMinutes}). */
    public static final int TAKE_OFF_MINUTES = intParam("airport.takeOffMinutes", 1);

    /** Minutes between two generated flights ({@code airport.generatorMinutes}). */
    public static final int GENERATOR_MINUTES = intParam("airport.generatorMinutes", 2);

    /**
     * Real duration of a simulated minute (one tick of the clock), in ms, at
     * least 1 ({@code airport.tickLength}). Change it to make the whole
     * concurrent simulation faster or slower.
     */
    public static final int TICK_LENGTH = Math.max(1, intParam("airport.tickLength", 20));

    /**
     * Minutes between the scheduled arrival of a flight and its scheduled
     * departure after the turnaround ({@code airport.turnaroundMinutes}).
     */
    public static final int TURNAROUND_MINUTES = intParam("airport.turnaroundMinutes", 30);

    /** Seed of the flight generator, for reproducible runs ({@code airport.seed}). */
    public static final long SEED = intParam("airport.seed", 30067);

    /** Whether the concurrent simulation prints every event ({@code airport.verbose}). */
    public static final boolean VERBOSE = Boolean.parseBoolean(System.getProperty("airport.verbose", "true"));

    private SimulationParameters() {
        // not to be instantiated
    }

    /**
     * Reads an integer parameter from a system property.
     *
     * @param name         the name of the property
     * @param defaultValue the value used when the property is not set
     * @return the value of the parameter
     */
    private static int intParam(String name, int defaultValue) {
        return Integer.getInteger(name, defaultValue);
    }

    /**
     * Converts simulated minutes into real milliseconds.
     *
     * @param minutes a time in simulated minutes
     * @return the same time in milliseconds
     */
    public static long toMillis(int minutes) {
        return (long) minutes * TICK_LENGTH;
    }

    /**
     * Converts real nanoseconds into simulated minutes.
     *
     * @param nanos a time in nanoseconds
     * @return the same time in simulated minutes
     */
    public static double toMinutes(long nanos) {
        return nanos / (TICK_LENGTH * 1_000_000.0);
    }

    /**
     * Returns a one-line description of the parameters, useful in reports.
     *
     * @return the current values of the parameters
     */
    public static String describe() {
        return "gates=" + NUM_GATES
                + " maxLandingQueue=" + MAX_LANDING_QUEUE
                + " maxDepartureQueue=" + MAX_DEPARTURE_QUEUE
                + " flights=" + NUM_FLIGHTS
                + " legacy/emergency=" + LEGACY_PERCENT + "/" + EMERGENCY_PERCENT + "%"
                + " arrivalHandlers=" + NUM_ARRIVAL_HANDLERS
                + " departureHandlers=" + NUM_DEPARTURE_HANDLERS
                + " maxOvertakes=" + MAX_OVERTAKES
                + " landing/service/takeOff=" + LANDING_MINUTES + "/" + SERVICE_MINUTES + "/" + TAKE_OFF_MINUTES
                + "min generatorInterval=" + GENERATOR_MINUTES + "min"
                + " tick=" + TICK_LENGTH + "ms"
                + " seed=" + SEED;
    }
}
