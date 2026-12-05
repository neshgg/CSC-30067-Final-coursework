/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.sample;

import uk.ac.keele.csc30067.airport.Airport;
import uk.ac.keele.csc30067.airport.DepartureFlight;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

/**
 * A very basic sequential airport, provided as a reference for the expected
 * output. It does <b>not</b> meet the requirements of the tasks: it uses no
 * priority policy (first come, first served), it handles only native flights
 * and it is not concurrent.
 *
 * @author marcoortolani
 */
public class SampleAirport extends Airport {
    private final FifoQueue landing = new FifoQueue();
    private final FifoQueue departure = new FifoQueue();

    /**
     * Creates the sample airport, which generates native flights only.
     */
    public SampleAirport() {
        super(0, 0);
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
    public void simulate() {
        int minute = 0;
        while (!allFlightsGenerated() || !landing.isEmpty() || !departure.isEmpty()) {
            printMinute(minute);
            for (Flight f : generateFlights(minute)) {
                landing.add(f);
                printGenerated(f);
            }
            landing.tick();
            printQueues();
            Flight arrival = landing.remove();
            if (arrival != null) {
                printLanded(arrival);
                printServiced(arrival);
                departure.add(DepartureFlight.turnaround(arrival));
            }
            Flight next = departure.peek();
            if (next != null && next.getScheduledTime() <= minute) {
                printTakenOff(departure.remove());
            }
            minute++;
        }
    }

    /**
     * Runs the sample simulation.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        new SampleAirport().simulate();
    }
}
