/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.engine;

import uk.ac.keele.csc30067.airport.Flight;

/**
 * An airborne flight approaching the airport: while waiting to land it burns
 * one minute of fuel at each tick.
 *
 * @author marcoortolani
 */
public class ArrivalFlight implements Flight {
    private final String callsign;
    private final int scheduledArrival;
    private final int passengers;
    private final int gate;
    private int fuelRemaining;

    /**
     * Creates an arriving flight.
     *
     * @param callsign         the callsign
     * @param scheduledArrival the scheduled arrival time, in minutes
     * @param fuelRemaining    the fuel remaining, in minutes of flight
     * @param passengers       the number of passengers
     * @param gate             the assigned gate
     */
    public ArrivalFlight(String callsign, int scheduledArrival, int fuelRemaining, int passengers, int gate) {
        this.callsign = callsign;
        this.scheduledArrival = scheduledArrival;
        this.fuelRemaining = fuelRemaining;
        this.passengers = passengers;
        this.gate = gate;
    }

    @Override
    public String getCallsign() {
        return callsign;
    }

    @Override
    public int getScheduledTime() {
        return scheduledArrival;
    }

    @Override
    public int getFuelRemaining() {
        return fuelRemaining;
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
     * Burns one minute of fuel.
     */
    @Override
    public void tick() {
        fuelRemaining--;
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
