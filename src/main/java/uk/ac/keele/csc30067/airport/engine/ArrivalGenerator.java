/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.engine;

import uk.ac.keele.csc30067.airport.ConcurrentAirport;
import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;
import uk.ac.keele.csc30067.airport.SimulationParameters;

/**
 * A thread that generates arriving flights and adds them to the landing queue
 * of a concurrent airport, one every
 * {@link SimulationParameters#GENERATOR_MINUTES} minutes. When all flights have
 * been generated, it closes the landing queue ({@link FlightQueue#close()})
 * and stops.
 *
 * @author marcoortolani
 */
public class ArrivalGenerator extends Thread {
    private final ConcurrentAirport airport;
    private final FlightGenerator generator;
    private final Clock clock;

    /**
     * Creates the arrival generator.
     *
     * @param airport   the airport, whose landing queue receives the flights
     * @param generator produces the flights
     * @param clock     gives the current simulated minute
     */
    public ArrivalGenerator(ConcurrentAirport airport, FlightGenerator generator, Clock clock) {
        super("Generator");
        this.airport = airport;
        this.generator = generator;
        this.clock = clock;
    }

    @Override
    public void run() {
        try {
            Flight flight;
            while ((flight = generator.next(clock.getMinute())) != null) {
                airport.getLandingQueue().add(flight);
                airport.printGenerated(flight);
                Thread.sleep(SimulationParameters.toMillis(SimulationParameters.GENERATOR_MINUTES));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            airport.getLandingQueue().close();
        }
    }
}
