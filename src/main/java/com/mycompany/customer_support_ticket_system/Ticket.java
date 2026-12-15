package com.mycompany.customer_support_ticket_system;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A customer support ticket. The id is assigned in increasing order of arrival,
 * so comparing ids is the same as comparing arrival times.
 */
public class Ticket {
    private final int id;
    private final String customerName;
    private final String description;
    private final LocalTime arrivalTime;
    private Priority priority;

    // flight details (empty / null when the ticket was created without them)
    private String flightNumber = "";
    private String destination = "";
    private LocalDate travelDate;
    private String bookingRef = "";

    public Ticket(int id, String customerName, String description, Priority priority) {
        this.id = id;
        this.customerName = customerName;
        this.description = description;
        this.priority = priority;
        this.arrivalTime = LocalTime.now().withNano(0);
    }

    public Ticket(int id, String customerName, String description, Priority priority,
            String flightNumber, String destination, LocalDate travelDate, String bookingRef) {
        this(id, customerName, description, priority);
        this.flightNumber = flightNumber == null ? "" : flightNumber;
        this.destination = destination == null ? "" : destination;
        this.travelDate = travelDate;
        this.bookingRef = bookingRef == null ? "" : bookingRef;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getDescription() { return description; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public Priority getPriority() { return priority; }

    public String getFlightNumber() { return flightNumber; }
    public String getDestination() { return destination; }
    public LocalDate getTravelDate() { return travelDate; }
    public String getBookingRef() { return bookingRef; }

    public boolean hasFlight() {
        return !flightNumber.isEmpty() || !destination.isEmpty();
    }

    /** "MS985 to Dubai", or just the part that is known, or "" without flight details. */
    public String route() {
        if (flightNumber.isEmpty()) {
            return destination.isEmpty() ? "" : "To " + destination;
        }
        return destination.isEmpty() ? flightNumber : flightNumber + " to " + destination;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priority + "] " + customerName
                + " - " + description + " (arrived " + arrivalTime + ")";
    }
}
