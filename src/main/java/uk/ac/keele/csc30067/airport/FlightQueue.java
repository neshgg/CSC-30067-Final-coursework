/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport;

import java.util.List;

/**
 * A queue of flights waiting for the runway, ordered according to a priority
 * policy.
 *
 * <p>
 * The interface is shared by sequential queues (Task 2: unlimited capacity,
 * never blocking) and concurrent queues (Tasks 3 and 4: limited capacity,
 * blocking). The methods that may block declare {@link InterruptedException};
 * sequential implementations are free not to throw it.
 *
 * @author marcoortolani
 */
public interface FlightQueue {

    /**
     * Adds a flight to the queue. A queue with limited capacity waits until
     * there is room.
     *
     * @param flight the flight to add
     * @throws InterruptedException  if interrupted while waiting
     * @throws IllegalStateException if the queue has been closed
     */
    void add(Flight flight) throws InterruptedException;

    /**
     * Removes and returns the flight with the highest priority.
     *
     * <p>
     * A non-blocking queue returns {@code null} if it is empty. A blocking
     * queue waits until a flight is available; it returns {@code null} only
     * when it is empty and has been closed, which means that no flight will
     * ever be added again.
     *
     * @return the flight with the highest priority, or {@code null} (see above)
     * @throws InterruptedException if interrupted while waiting
     */
    Flight remove() throws InterruptedException;

    /**
     * Returns, without removing it, the flight with the highest priority (the
     * one that {@link #remove()} would return). It never waits.
     *
     * @return the flight with the highest priority, or {@code null} if the
     *         queue is empty
     */
    Flight peek();

    /**
     * Applies one simulated minute of waiting ({@link Flight#tick()}) to all the
     * flights in the queue, and leaves the queue correctly ordered afterwards.
     */
    void tick();

    /**
     * Closes the queue: no more flights will be added. Flights already in the
     * queue can still be removed.
     *
     * <p>
     * This only matters for blocking queues (Task 3), which must override it;
     * by default it does nothing.
     */
    default void close() {
    }

    /**
     * Returns the number of flights in the queue. By default it is the size
     * of {@link #snapshot()}; a queue can override it with a faster version.
     *
     * @return the number of flights in the queue
     */
    default int size() {
        return snapshot().size();
    }

    /**
     * Returns whether the queue is empty.
     *
     * @return true if there are no flights in the queue
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns a copy of the content of the queue, in priority order (the first
     * element is the next flight that {@link #remove()} would return). Used for
     * printing.
     *
     * @return the flights in the queue, in priority order
     */
    List<Flight> snapshot();
}
