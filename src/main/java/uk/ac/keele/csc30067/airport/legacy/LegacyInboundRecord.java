/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.legacy;

/**
 * A record of an inbound flight, as produced by the tracking system of a
 * partner airport.
 *
 * <p>
 * The system was developed separately and uses its own conventions:
 * <ul>
 * <li>the fuel on board is measured in <b>kilograms</b>; each aircraft burns
 * fuel at its own constant rate, {@link #getBurnRateKgPerMinute()} kilograms
 * per minute of flight, so that the fuel on board is enough for
 * {@code getFuelOnBoardKg() / getBurnRateKgPerMinute()} whole minutes of
 * flight;</li>
 * <li>the scheduled time is called the estimated time of arrival (ETA), in
 * minutes from the start of the simulation;</li>
 * <li>gates are called <b>stands</b> (numbered from 0, like gates).</li>
 * </ul>
 *
 * <p>
 * The tracking system updates the fuel on board with
 * {@link #setFuelOnBoardKg(int)} as the flight burns fuel.
 *
 * @author marcoortolani
 */
public class LegacyInboundRecord {
    private final String flightCode;
    private final int etaMinutes;
    private final int burnRateKgPerMinute;
    private final int paxCount;
    private final int standNumber;
    private int fuelOnBoardKg;

    /**
     * Creates a record.
     *
     * @param flightCode          the code of the flight
     * @param etaMinutes          estimated time of arrival, in minutes
     * @param fuelOnBoardKg       fuel on board, in kilograms
     * @param burnRateKgPerMinute fuel burnt per minute of flight, in kilograms
     * @param paxCount            number of passengers
     * @param standNumber         assigned stand, numbered from 0
     */
    public LegacyInboundRecord(String flightCode, int etaMinutes, int fuelOnBoardKg,
            int burnRateKgPerMinute, int paxCount, int standNumber) {
        if (burnRateKgPerMinute <= 0) {
            throw new IllegalArgumentException("burn rate must be positive");
        }
        this.flightCode = flightCode;
        this.etaMinutes = etaMinutes;
        this.fuelOnBoardKg = fuelOnBoardKg;
        this.burnRateKgPerMinute = burnRateKgPerMinute;
        this.paxCount = paxCount;
        this.standNumber = standNumber;
    }

    /**
     * Returns the flight code.
     *
     * @return the flight code
     */
    public String getFlightCode() {
        return flightCode;
    }

    /**
     * Returns the estimated time of arrival.
     *
     * @return the estimated time of arrival, in minutes
     */
    public int getEtaMinutes() {
        return etaMinutes;
    }

    /**
     * Returns the fuel on board.
     *
     * @return the fuel on board, in kilograms
     */
    public int getFuelOnBoardKg() {
        return fuelOnBoardKg;
    }

    /**
     * Updates the fuel on board.
     *
     * @param fuelOnBoardKg the new fuel on board, in kilograms
     */
    public void setFuelOnBoardKg(int fuelOnBoardKg) {
        this.fuelOnBoardKg = fuelOnBoardKg;
    }

    /**
     * Returns the fuel burnt per minute of flight.
     *
     * @return the burn rate, in kilograms per minute
     */
    public int getBurnRateKgPerMinute() {
        return burnRateKgPerMinute;
    }

    /**
     * Returns the number of passengers.
     *
     * @return the number of passengers
     */
    public int getPaxCount() {
        return paxCount;
    }

    /**
     * Returns the assigned stand.
     *
     * @return the stand number, from 0
     */
    public int getStandNumber() {
        return standNumber;
    }

    /**
     * Returns a description of the record, in the legacy format.
     *
     * @return a description of the record
     */
    @Override
    public String toString() {
        return "INB " + flightCode + " ETA " + etaMinutes + "min FOB " + fuelOnBoardKg + "kg BURN "
                + burnRateKgPerMinute + "kg/min PAX " + paxCount + " STAND " + standNumber;
    }
}
