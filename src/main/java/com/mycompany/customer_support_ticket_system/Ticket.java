package com.mycompany.customer_support_ticket_system;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * A customer support ticket. The id is assigned in increasing order of arrival,
 * so comparing ids is the same as comparing arrival times.
 */
public class Ticket {
    private final int id;
    private final String customerName;
    private final String description;
    private final Instant arrivalInstant;
    private Priority priority;

    public Ticket(int id, String customerName, String description, Priority priority) {
        this.id = id;
        this.customerName = customerName;
        this.description = description;
        this.priority = priority;
        this.arrivalInstant = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getDescription() { return description; }
    /** Returns the arrival time in the machine's local time zone for display. */
    public LocalTime getArrivalTime() { return arrivalInstant.atZone(ZoneId.systemDefault()).toLocalTime(); }
    /** Returns the full arrival instant for accurate elapsed-time calculations. */
    public Instant getArrivalInstant() { return arrivalInstant; }
    public Priority getPriority() { return priority; }

    /** Package-private: priority changes must go through SupportSystem to preserve heap order. */
    void setPriority(Priority priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priority + "] " + customerName
                + " - " + description + " (arrived " + getArrivalTime() + ")";
    }
}
