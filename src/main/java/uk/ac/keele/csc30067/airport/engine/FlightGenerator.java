/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.SimulationParameters;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

/**
 * Generates arriving flights, in a reproducible way (the same seed gives the
 * same flights).
 *
 * <p>
 * Besides native {@link ArrivalFlight}s, the generator produces flights from
 * the legacy systems and flights with emergency handling, in the given
 * percentages, using the functions it is given to create them. Some flights
 * receive emergency handling twice. The airports create their generator
 * themselves: you do not need to use this class directly.
 *
 * <p>
 * All methods are thread-safe.
 *
 * @author marcoortolani
 */
public class FlightGenerator {
    private static final int MIN_FUEL = 5;
    private static final int MAX_FUEL = 45;
    private static final int[] BURN_RATES = {20, 35, 50, 80};

    private final Random random;
    private final int numFlights;
    private final int legacyPercent;
    private final int emergencyPercent;
    private final Function<LegacyInboundRecord, Flight> legacy;
    private final UnaryOperator<Flight> emergency;
    private int count;
    private int legacyCount;
    private int emergencyCount;

    /**
     * Creates a generator.
     *
     * @param seed             the seed of the random generator
     * @param numFlights       the number of flights to generate
     * @param legacyPercent    the percentage of flights from the legacy
     *                         systems (0 for none)
     * @param emergencyPercent the percentage of flights with emergency
     *                         handling (0 for none)
     * @param legacy           turns a legacy record into a flight
     * @param emergency        gives emergency handling to a flight
     */
    public FlightGenerator(long seed, int numFlights, int legacyPercent, int emergencyPercent,
            Function<LegacyInboundRecord, Flight> legacy, UnaryOperator<Flight> emergency) {
        this.random = new Random(seed);
        this.numFlights = numFlights;
        this.legacyPercent = legacyPercent;
        this.emergencyPercent = emergencyPercent;
        this.legacy = legacy;
        this.emergency = emergency;
    }

    /**
     * Generates the next flight.
     *
     * @param minute the current simulated minute: the scheduled arrival is a
     *               few minutes later
     * @return the next flight, or {@code null} if all flights were generated
     */
    public synchronized Flight next(int minute) {
        if (isFinished()) {
            return null;
        }
        count++;
        int scheduled = minute + random.nextInt(6);
        int fuel = MIN_FUEL + random.nextInt(MAX_FUEL - MIN_FUEL + 1);
        int passengers = 50 + random.nextInt(201);
        int gate = random.nextInt(SimulationParameters.NUM_GATES);
        Flight flight;
        if (legacyPercent > 0 && random.nextDouble() < legacyPercent / 100.0) {
            legacyCount++;
            int rate = BURN_RATES[random.nextInt(BURN_RATES.length)];
            LegacyInboundRecord rec = new LegacyInboundRecord(String.format("PTN%04d", count),
                    scheduled, fuel * rate + random.nextInt(rate), rate, passengers, gate);
            flight = legacy.apply(rec);
        } else {
            flight = new ArrivalFlight("KEE" + (100 + count), scheduled, fuel, passengers, gate);
        }
        if (emergencyPercent > 0 && random.nextDouble() < emergencyPercent / 100.0) {
            emergencyCount++;
            flight = emergency.apply(flight);
            if (random.nextInt(3) == 0) {
                flight = emergency.apply(flight);
            }
        }
        return flight;
    }

    /**
     * Generates the flights of one simulated minute (between zero and two), for
     * the sequential simulation.
     *
     * @param minute the current simulated minute
     * @return the flights generated (possibly none)
     */
    public synchronized List<Flight> generate(int minute) {
        List<Flight> flights = new ArrayList<>();
        int n = random.nextInt(3);
        for (int i = 0; i < n && !isFinished(); i++) {
            flights.add(next(minute));
        }
        return flights;
    }

    /**
     * Returns whether all the flights have been generated.
     *
     * @return true if all the flights have been generated
     */
    public synchronized boolean isFinished() {
        return count >= numFlights;
    }

    /**
     * Returns the number of flights from the legacy systems generated so far.
     *
     * @return the number of legacy flights
     */
    public synchronized int getLegacyCount() {
        return legacyCount;
    }

    /**
     * Returns the number of flights with emergency handling generated so far.
     *
     * @return the number of emergencies
     */
    public synchronized int getEmergencyCount() {
        return emergencyCount;
    }

    /**
     * Returns the number of flights generated so far.
     *
     * @return the number of flights generated so far
     */
    public synchronized int getCount() {
        return count;
    }
}
