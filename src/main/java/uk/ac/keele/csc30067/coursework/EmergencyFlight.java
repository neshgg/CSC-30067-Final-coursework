/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.Flight;

/**
 * Decorator that applies emergency handling to any {@link Flight}, reporting
 * 50% of its remaining fuel (rounded down). Applying it more than once has no
 * extra effect.
 *
 * @author 25022852
 */
public class EmergencyFlight implements Flight {
    private final Flight wrapped;

    /**
     * Wraps a flight with emergency handling. If the flight is already an
     * {@code EmergencyFlight}, its inner flight is reused so the reduction is
     * never applied twice.
     *
     * @param flight the flight to wrap
     */
    public EmergencyFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("flight must not be null");
        }
        // Unwrap if already an emergency flight so the 50% rule doesn't stack
        this.wrapped = (flight instanceof EmergencyFlight e) ? e.wrapped : flight;
    }

    /**
     * Returns a flight with emergency handling, reusing the existing instance
     * if it is already an {@code EmergencyFlight}.
     *
     * @param flight the flight to wrap
     * @return the flight with emergency handling
     */
    public static Flight wrap(Flight flight) {
        return (flight instanceof EmergencyFlight) ? flight : new EmergencyFlight(flight);
    }

    @Override
    public String getCallsign() {
        return wrapped.getCallsign();
    }

    @Override
    public int getScheduledTime() {
        return wrapped.getScheduledTime();
    }

    @Override
    public int getFuelRemaining() {
        // Integer division rounds down to 50%
        return wrapped.getFuelRemaining() / 2;
    }

    @Override
    public int getPassengers() {
        return wrapped.getPassengers();
    }

    @Override
    public int getGate() {
        return wrapped.getGate();
    }

    @Override
    public void tick() {
        // Advance the real flight so reported fuel stays 50% of actual fuel
        wrapped.tick();
    }
}
