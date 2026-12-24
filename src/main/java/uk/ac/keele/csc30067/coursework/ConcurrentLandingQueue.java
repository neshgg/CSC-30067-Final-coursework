/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

/**
 * The landing queue of the concurrent airport (Task 3): same order as the
 * {@link LandingQueue}, with limited capacity, shared by several threads.
 *
 * @author 25022852
 */
public class ConcurrentLandingQueue implements FlightQueue {
    // Lowest fuel goes first; ties break by earlier scheduled time
    private static final Comparator<Flight> LANDING_ORDER =
            Comparator.comparingInt(Flight::getFuelRemaining)
                    .thenComparingInt(Flight::getScheduledTime);

    private final PriorityQueue<Flight> queue = new PriorityQueue<>(LANDING_ORDER);
    private final int capacity;
    private boolean closed = false;

    /**
     * Creates the queue.
     *
     * @param capacity the maximum number of flights in the queue
     */
    public ConcurrentLandingQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
    }

    @Override
    public synchronized void add(Flight flight) throws InterruptedException {
        if (flight == null) {
            throw new IllegalArgumentException("flight must not be null");
        }
        // Wait while full unless the queue is closed
        while (queue.size() >= capacity && !closed) {
            wait();
        }
        if (closed) {
            throw new IllegalStateException("queue is closed");
        }
        queue.add(flight);
        notifyAll();
    }

    @Override
    public synchronized Flight remove() throws InterruptedException {
        // Wait until there is a flight to take, or the queue is closed and drained
        while (queue.isEmpty() && !closed) {
            wait();
        }
        if (queue.isEmpty()) {
            return null;
        }
        Flight next = queue.poll();
        notifyAll();
        return next;
    }

    @Override
    public synchronized Flight peek() {
        return queue.peek();
    }

    @Override
    public synchronized void tick() {
        // Tick each flight and rebuild the heap so priorities stay accurate
        List<Flight> updated = new ArrayList<>(queue);
        queue.clear();
        for (Flight flight : updated) {
            flight.tick();
            queue.add(flight);
        }
    }

    @Override
    public synchronized void close() {
        closed = true;
        // Wake any waiting threads so they can exit cleanly
        notifyAll();
    }

    @Override
    public synchronized int size() {
        return queue.size();
    }

    @Override
    public synchronized List<Flight> snapshot() {
        // Copy and sort so callers get flights in exact priority order
        List<Flight> copy = new ArrayList<>(queue);
        copy.sort(LANDING_ORDER);
        return copy;
    }
}
