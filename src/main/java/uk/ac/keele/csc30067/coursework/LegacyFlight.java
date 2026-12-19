/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.legacy.LegacyInboundRecord;

/**
 * Adapts a {@link LegacyInboundRecord} to the {@link Flight} interface.
 *
 * @author 25022852
 */
public class LegacyFlight implements Flight {
    private final LegacyInboundRecord record;

    /**
     * Creates a legacy flight from an inbound record.
     *
     * @param record the legacy inbound record
     */
    public LegacyFlight(LegacyInboundRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("record must not be null");
        }
        this.record = record;
    }

    @Override
    public String getCallsign() {
        return record.getFlightCode();
    }

    @Override
    public int getScheduledTime() {
        return record.getEtaMinutes();
    }

    @Override
    public int getFuelRemaining() {
        // Whole minutes of flight remaining based on the burn rate
        return record.getFuelOnBoardKg() / record.getBurnRateKgPerMinute();
    }

    @Override
    public int getPassengers() {
        return record.getPaxCount();
    }

    @Override
    public int getGate() {
        return record.getStandNumber();
    }

    @Override
    public void tick() {
        // Burn one minute of fuel without going below zero
        int nextFuel = Math.max(0, record.getFuelOnBoardKg() - record.getBurnRateKgPerMinute());
        record.setFuelOnBoardKg(nextFuel);
    }
}
