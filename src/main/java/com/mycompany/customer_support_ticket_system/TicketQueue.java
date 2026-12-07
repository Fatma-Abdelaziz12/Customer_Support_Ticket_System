package com.mycompany.customer_support_ticket_system;

/**
 * A FIFO queue of tickets implemented from scratch as a singly linked list
 * with head and tail references. Enqueue and dequeue are both O(1).
 */
public class TicketQueue {

    private static class Node {
        final Ticket ticket;
        Node next;

        Node(Ticket ticket) {
            this.ticket = ticket;
        }
    }

    private Node head; // front: next ticket to be served
    private Node tail; // back: most recently added ticket
    private int size;

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** Adds a ticket at the back of the queue. */
    public void enqueue(Ticket ticket) {
        Node node = new Node(ticket);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /** Removes and returns the ticket at the front, or null if the queue is empty. */
    public Ticket dequeue() {
        if (head == null) {
            return null;
        }
        Ticket ticket = head.ticket;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return ticket;
    }

    /** Returns the front ticket without removing it, or null if empty. */
    public Ticket peek() {
        return head == null ? null : head.ticket;
    }

    /** Returns the ticket with the given id without removing it, or null. */
    public Ticket findById(int id) {
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.ticket.getId() == id) {
                return cur.ticket;
            }
        }
        return null;
    }

    /**
     * Removes the ticket with the given id from anywhere in the queue,
     * keeping the order of the remaining tickets. Returns it, or null if not found.
     */
    public Ticket removeById(int id) {
        Node prev = null;
        Node cur = head;
        while (cur != null && cur.ticket.getId() != id) {
            prev = cur;
            cur = cur.next;
        }
        if (cur == null) {
            return null;
        }
        if (prev == null) {
            head = cur.next;
        } else {
            prev.next = cur.next;
        }
        if (cur == tail) {
            tail = prev;
        }
        size--;
        return cur.ticket;
    }

    /** Returns the tickets in FIFO order (front first) without changing the queue. */
    public Ticket[] toArray() {
        Ticket[] result = new Ticket[size];
        int i = 0;
        for (Node cur = head; cur != null; cur = cur.next) {
            result[i++] = cur.ticket;
        }
        return result;
    }
}
