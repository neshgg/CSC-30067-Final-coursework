/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.engine;

import uk.ac.keele.csc30067.airport.FlightQueue;
import uk.ac.keele.csc30067.airport.SimulationParameters;

/**
 * A thread that makes time pass: every simulated minute (that is, every
 * {@link SimulationParameters#TICK_LENGTH} ms) it applies one minute of
 * waiting to the flights in a queue ({@link FlightQueue#tick()}). Only the
 * flights in that queue age: a flight that has been taken out of the queue
 * keeps its fuel unchanged.
 *
 * <p>
 * The clock is a daemon thread; stop it with {@link #shutdown()} when the
 * simulation is over.
 *
 * @author marcoortolani
 */
public class Clock extends Thread {
    private final FlightQueue queue;
    private volatile boolean running = true;
    private volatile int minute;

    /**
     * Creates a clock.
     *
     * @param queue the queue to tick (normally the landing queue)
     */
    public Clock(FlightQueue queue) {
        super("Clock");
        this.queue = queue;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(SimulationParameters.TICK_LENGTH);
            } catch (InterruptedException e) {
                break;
            }
            queue.tick();
            minute++;
        }
    }

    /**
     * Returns the current simulated minute.
     *
     * @return the number of ticks so far
     */
    public int getMinute() {
        return minute;
    }

    /**
     * Stops the clock.
     */
    public void shutdown() {
        running = false;
        interrupt();
    }
}
