/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

/**
 * A flight handled by the airport, either arriving or departing.
 *
 * <p>
 * Every flight has a callsign, a scheduled time (of arrival for an arriving
 * flight, of departure for a departing flight, in simulated minutes), the fuel
 * remaining (in minutes of flight), the number of passengers and an assigned
 * gate (from {@code 0} to {@code SimulationParameters.NUM_GATES - 1}).
 *
 * <p>
 * Time passes for a flight through {@link #tick()}: an airborne flight burns
 * one minute of fuel at each tick, while a flight on the ground is not
 * affected.
 *
 * @author marcoortolani
 */
public interface Flight {

    /**
     * Returns the callsign of the flight, which identifies it uniquely.
     *
     * @return the callsign
     */
    String getCallsign();

    /**
     * Returns the scheduled time of the flight, in simulated minutes: the
     * scheduled arrival time for an arriving flight, the scheduled departure
     * time for a departing flight.
     *
     * @return the scheduled time, in minutes
     */
    int getScheduledTime();

    /**
     * Returns the fuel remaining, in minutes of flight.
     *
     * @return the fuel remaining, in minutes
     */
    int getFuelRemaining();

    /**
     * Returns the number of passengers on board.
     *
     * @return the number of passengers
     */
    int getPassengers();

    /**
     * Returns the gate assigned to this flight.
     *
     * @return the gate, from 0 to {@code SimulationParameters.NUM_GATES - 1}
     */
    int getGate();

    /**
     * Applies one simulated minute of waiting to the flight. An airborne flight
     * burns one minute of fuel; a flight on the ground is not affected.
     */
    void tick();

    /**
     * Returns a standard description of a flight. The printing methods of the
     * airports use it, so implementations of this interface do not need to
     * override {@code toString()}.
     *
     * @param flight the flight to describe
     * @return a description of the flight
     */
    static String describe(Flight flight) {
        return String.format("%-8s [sched %3d, fuel %3d, pax %3d, gate %d]",
                flight.getCallsign(), flight.getScheduledTime(), flight.getFuelRemaining(),
                flight.getPassengers(), flight.getGate());
    }
}
