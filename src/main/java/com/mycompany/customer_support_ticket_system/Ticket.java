package com.mycompany.customer_support_ticket_system;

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

    public Ticket(int id, String customerName, String description, Priority priority) {
        this.id = id;
        this.customerName = customerName;
        this.description = description;
        this.priority = priority;
        this.arrivalTime = LocalTime.now().withNano(0);
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getDescription() { return description; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public Priority getPriority() { return priority; }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priority + "] " + customerName
                + " - " + description + " (arrived " + arrivalTime + ")";
    }
}
