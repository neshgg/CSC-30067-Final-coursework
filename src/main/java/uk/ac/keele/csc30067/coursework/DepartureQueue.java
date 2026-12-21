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
 * The departure queue (Task 2): departures are ordered by scheduled departure
 * time, then by number of passengers.
 *
 * @author 25022852
 */
public class DepartureQueue implements FlightQueue {
    // Earlier scheduled time goes first; ties break by more passengers
    private static final Comparator<Flight> DEPARTURE_ORDER =
            Comparator.comparingInt(Flight::getScheduledTime)
                    .thenComparing(Comparator.comparingInt(Flight::getPassengers).reversed());

    private final PriorityQueue<Flight> queue = new PriorityQueue<>(DEPARTURE_ORDER);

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
        // Departures are on the ground so ticking has no effect
        for (Flight flight : queue) {
            flight.tick();
        }
    }

    @Override
    public int size() {
        return queue.size();
    }

    @Override
    public List<Flight> snapshot() {
        // Copy and sort so the caller gets flights in exact departure order
        List<Flight> copy = new ArrayList<>(queue);
        copy.sort(DEPARTURE_ORDER);
        return copy;
    }
}
