/* ************************
 * CSC-30067 2026/27      *
 * Programming assignment *
 * ************************/
package uk.ac.keele.csc30067.airport.sample;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import uk.ac.keele.csc30067.airport.Flight;
import uk.ac.keele.csc30067.airport.FlightQueue;

/**
 * A sequential queue of flights with no priority: flights are served in the
 * order in which they were added. Not thread-safe.
 *
 * @author marcoortolani
 */
public class FifoQueue implements FlightQueue {
    private final Deque<Flight> flights = new ArrayDeque<>();

    @Override
    public void add(Flight flight) {
        flights.addLast(flight);
    }

    @Override
    public Flight remove() {
        return flights.pollFirst();
    }

    @Override
    public Flight peek() {
        return flights.peekFirst();
    }

    @Override
    public void tick() {
        for (Flight f : flights) {
            f.tick();
        }
    }

    @Override
    public int size() {
        return flights.size();
    }

    @Override
    public List<Flight> snapshot() {
        return new ArrayList<>(flights);
    }
}
