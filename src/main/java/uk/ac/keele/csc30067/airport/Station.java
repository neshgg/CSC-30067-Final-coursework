/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

import java.util.concurrent.atomic.AtomicInteger;

import uk.ac.keele.csc30067.airport.engine.Metrics;

/**
 * A resource of the airport that can be used by one flight at a time: the
 * runway or a gate.
 *
 * <p>
 * Using the station is simulated by {@link #work(int)}, which waits for the
 * given number of simulated minutes. This class is <b>not</b> thread-safe and does not provide mutual
 * exclusion: if two threads are inside the same station at the same time, an
 * error is reported (on {@code System.err} and in the {@link Metrics}). It is
 * up to the code using the station to make sure that this never happens.
 *
 * @author marcoortolani
 */
public class Station {

    /** The kinds of station. */
    public enum Kind {
        /** The runway. */
        RUNWAY,
        /** A gate. */
        GATE
    }

    private final String name;
    private final Kind kind;
    private final Metrics metrics;
    private final AtomicInteger occupants = new AtomicInteger();

    /**
     * Creates a station.
     *
     * @param name    the name of the station, used in messages
     * @param kind    the kind of station
     * @param metrics where the use of the station is recorded
     */
    public Station(String name, Kind kind, Metrics metrics) {
        this.name = name;
        this.kind = kind;
        this.metrics = metrics;
    }

    /**
     * Uses the station for the given time (landing or take-off for the runway,
     * servicing for a gate).
     *
     * @param minutes the time, in simulated minutes
     * @throws InterruptedException if interrupted while working
     */
    public void work(int minutes) throws InterruptedException {
        int inside = occupants.incrementAndGet();
        if (inside > 1) {
            metrics.stationError(this);
            System.err.println("ERROR: " + inside + " flights inside " + name + " at the same time ["
                    + Thread.currentThread().getName() + "]");
        }
        metrics.stationEntered(this);
        long start = System.nanoTime();
        try {
            Thread.sleep(SimulationParameters.toMillis(minutes));
        } finally {
            metrics.stationLeft(this, System.nanoTime() - start);
            occupants.decrementAndGet();
        }
    }

    /**
     * Returns the name of the station.
     *
     * @return the name of the station
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the kind of the station.
     *
     * @return the kind of the station
     */
    public Kind getKind() {
        return kind;
    }

    /**
     * Returns the name of the station.
     *
     * @return the name of the station
     */
    @Override
    public String toString() {
        return name;
    }
}
