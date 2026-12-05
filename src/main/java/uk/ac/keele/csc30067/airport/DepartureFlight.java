/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

/**
 * A flight on the ground, serviced at its gate and waiting to take off. Its
 * tanks are full and ticks do not affect it.
 *
 * <p>
 * A departure is normally obtained from an arrival that has been serviced, with
 * {@link #turnaround(Flight)}.
 *
 * @author marcoortolani
 */
public class DepartureFlight implements Flight {
    /** Fuel of a departing flight (full tanks), in minutes of flight. */
    public static final int FULL_TANKS = 180;

    private final String callsign;
    private final int scheduledDeparture;
    private final int passengers;
    private final int gate;

    /**
     * Creates a departing flight.
     *
     * @param callsign           the callsign
     * @param scheduledDeparture the scheduled departure time, in minutes
     * @param passengers         the number of passengers
     * @param gate               the gate where the flight is parked
     */
    public DepartureFlight(String callsign, int scheduledDeparture, int passengers, int gate) {
        this.callsign = callsign;
        this.scheduledDeparture = scheduledDeparture;
        this.passengers = passengers;
        this.gate = gate;
    }

    /**
     * Returns the departure obtained by servicing an arrival: same callsign,
     * passengers and gate; scheduled
     * {@link SimulationParameters#TURNAROUND_MINUTES} minutes after the
     * scheduled arrival. Works on any kind of {@link Flight}.
     *
     * @param arrival the flight that has been serviced at its gate
     * @return the corresponding departing flight
     */
    public static DepartureFlight turnaround(Flight arrival) {
        return new DepartureFlight(arrival.getCallsign(),
                arrival.getScheduledTime() + SimulationParameters.TURNAROUND_MINUTES,
                arrival.getPassengers(), arrival.getGate());
    }

    @Override
    public String getCallsign() {
        return callsign;
    }

    @Override
    public int getScheduledTime() {
        return scheduledDeparture;
    }

    @Override
    public int getFuelRemaining() {
        return FULL_TANKS;
    }

    @Override
    public int getPassengers() {
        return passengers;
    }

    @Override
    public int getGate() {
        return gate;
    }

    /**
     * Does nothing: a flight on the ground burns no fuel.
     */
    @Override
    public void tick() {
        // on the ground: nothing changes
    }

    /**
     * Returns a description of the flight.
     *
     * @return a description of the flight
     */
    @Override
    public String toString() {
        return Flight.describe(this);
    }
}
