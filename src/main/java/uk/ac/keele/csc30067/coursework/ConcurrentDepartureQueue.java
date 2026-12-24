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
 * The departure queue of the concurrent airport (Task 3): same order as the
 * {@link DepartureQueue}, with limited capacity, shared by several threads.
 *
 * @author 25022852
 */
public class ConcurrentDepartureQueue implements FlightQueue {
    // Earlier scheduled time goes first; ties break by more passengers
    private static final Comparator<Flight> DEPARTURE_ORDER =
            Comparator.comparingInt(Flight::getScheduledTime)
                    .thenComparing(Comparator.comparingInt(Flight::getPassengers).reversed());

    private final PriorityQueue<Flight> queue = new PriorityQueue<>(DEPARTURE_ORDER);
    private final int capacity;
    private boolean closed = false;

    /**
     * Creates the queue.
     *
     * @param capacity the maximum number of flights in the queue
     */
    public ConcurrentDepartureQueue(int capacity) {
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
        // Wait until there is a flight to take ooff, or the queue is closed and drained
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
        // Departures are on the ground so ticking has no effect
        for (Flight flight : queue) {
            flight.tick();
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
        // Copy and sort so callers get flights in exact departure order
        List<Flight> copy = new ArrayList<>(queue);
        copy.sort(DEPARTURE_ORDER);
        return copy;
    }
}
