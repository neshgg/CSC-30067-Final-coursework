/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.coursework;

import java.util.List;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

// TODO: replace xxxxxxxx in the @author tag with your 8-digit Student ID
/**
 * The departure queue of the concurrent airport (Task 3): same order as the
 * {@link DepartureQueue}, with limited capacity, shared by several threads.
 *
 * <p>
 * Incomplete: every method throws an exception until you complete it. You
 * can change the declaration of the class, as long as it keeps its name and
 * its constructor and still implements {@link FlightQueue}.
 *
 * @author xxxxxxxx
 */
public class ConcurrentDepartureQueue implements FlightQueue {

    /**
     * Creates the queue.
     *
     * @param capacity the maximum number of flights in the queue
     */
    public ConcurrentDepartureQueue(int capacity) {
        // TODO (Task 3)
    }

    @Override
    public void add(Flight flight) throws InterruptedException {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public Flight remove() throws InterruptedException {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public Flight peek() {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public void tick() {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("not implemented");
    }

    @Override
    public List<Flight> snapshot() {
        throw new UnsupportedOperationException("not implemented");
    }
}
