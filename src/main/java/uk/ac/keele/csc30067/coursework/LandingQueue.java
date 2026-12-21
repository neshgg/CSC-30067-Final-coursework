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
 * The landing queue (Task 2): arrivals are ordered by fuel remaining, then
 * by scheduled arrival time.
 *
 * @author 25022852
 */
public class LandingQueue implements FlightQueue {
    // Lowest fuel goes first; ties break by earlier scheduled time
    private static final Comparator<Flight> LANDING_ORDER =
            Comparator.comparingInt(Flight::getFuelRemaining)
                    .thenComparingInt(Flight::getScheduledTime);

    private final PriorityQueue<Flight> queue = new PriorityQueue<>(LANDING_ORDER);

    @Override
    public void add(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("flight must not be null");
        }
        queue.add(flight);
    }

    @Override
    public Flight remove() {
        return queue.poll();
    }

    @Override
    public Flight peek() {
        return queue.peek();
    }

    @Override
    public void tick() {
        List<Flight> updated = new ArrayList<>(queue);
        queue.clear();
        for (Flight flight : updated) {
            flight.tick();
            queue.add(flight);
        }
    }

    @Override
    public int size() {
        return queue.size();
    }

    @Override
    public List<Flight> snapshot() {
        List<Flight> copy = new ArrayList<>(queue);
        copy.sort(LANDING_ORDER);
        return copy;
    }
}
