package com.mycompany.customer_support_ticket_system;

import java.time.LocalDate;

/**
 * The support desk. Owns the two queues and decides where each ticket lives:
 *  - urgent tickets (CRITICAL, HIGH) live in the priority queue,
 *  - NORMAL tickets live in the FIFO queue.
 * Urgent tickets are always served before any normal ticket.
 */
public class SupportSystem {

    private final TicketQueue regularQueue = new TicketQueue();
    private final TicketPriorityQueue urgentQueue = new TicketPriorityQueue();
    private int nextId = 1;

    public Ticket submitTicket(String customerName, String description, Priority priority) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description must not be empty.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Priority must not be null.");
        }
        Ticket ticket = new Ticket(nextId++, customerName.trim(), description.trim(), priority);
        place(ticket);
        return ticket;
    }

    public Ticket submitTicket(String customerName, String description, Priority priority,
            String flightNumber, String destination, LocalDate travelDate, String bookingRef) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description must not be empty.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Priority must not be null.");
        }
        Ticket ticket = new Ticket(nextId++, customerName.trim(), description.trim(), priority,
                flightNumber == null ? "" : flightNumber.trim(),
                destination == null ? "" : destination.trim(),
                travelDate,
                bookingRef == null ? "" : bookingRef.trim());
        place(ticket);
        return ticket;
    }

    public Ticket peekNext() {
        return urgentQueue.isEmpty() ? regularQueue.peek() : urgentQueue.peek();
    }

    public Ticket serveNext() {
        return urgentQueue.isEmpty() ? regularQueue.dequeue() : urgentQueue.extractMin();
    }

    /**
     * Changes the priority of a waiting ticket, moving it between queues if needed.
     * A ticket demoted to NORMAL joins the back of the regular queue.
     *
     * @return a short description of what happened
     * @throws IllegalArgumentException if the ticket is not waiting or the priority is null
     */
    public String reprioritize(int ticketId, Priority newPriority) {
        if (newPriority == null) {
            throw new IllegalArgumentException("Priority must not be null.");
        }
        // Look the ticket up first so a no-op change never disturbs queue order.
        Ticket ticket = urgentQueue.findById(ticketId);
        boolean wasUrgent = ticket != null;
        if (ticket == null) {
            ticket = regularQueue.findById(ticketId);
        }
        if (ticket == null) {
            throw new IllegalArgumentException("No waiting ticket with id " + ticketId + ".");
        }

        Priority oldPriority = ticket.getPriority();
        if (oldPriority == newPriority) {
            return "Ticket #" + ticketId + " already has priority " + newPriority + ". No change made.";
        }

        // Remove with the OLD priority still set (the heap's ordering depends on it),
        // then change the priority and insert into the correct queue.
        if (wasUrgent) {
            urgentQueue.removeById(ticketId);
        } else {
            regularQueue.removeById(ticketId);
        }
        ticket.setPriority(newPriority);
        place(ticket);
        return "Ticket #" + ticketId + ": " + oldPriority + " -> " + newPriority
                + (newPriority.isUrgent()
                    ? " (now in the urgent queue)"
                    : " (now in the regular queue)");
    }

    /**
     * Removes a waiting ticket from whichever queue holds it (used when a customer
     * withdraws a ticket).
     *
     * @throws IllegalArgumentException if no waiting ticket has this id
     */
    public Ticket cancelTicket(int ticketId) {
        Ticket ticket = urgentQueue.removeById(ticketId);
        if (ticket == null) {
            ticket = regularQueue.removeById(ticketId);
        }
        if (ticket == null) {
            throw new IllegalArgumentException("No waiting ticket with id " + ticketId + ".");
        }
        return ticket;
    }

    private void place(Ticket ticket) {
        if (ticket.getPriority().isUrgent()) {
            urgentQueue.insert(ticket);
        } else {
            regularQueue.enqueue(ticket);
        }
    }

    public Ticket[] getUrgentTickets() { return urgentQueue.toSortedArray(); }
    public Ticket[] getRegularTickets() { return regularQueue.toArray(); }
    /** The urgent heap as it is stored in its array (index 0 is the root). */
    public Ticket[] getUrgentHeapLayout() { return urgentQueue.toHeapArray(); }
    public int urgentCount() { return urgentQueue.size(); }
    public int regularCount() { return regularQueue.size(); }
    public int totalWaiting() { return urgentQueue.size() + regularQueue.size(); }
}
