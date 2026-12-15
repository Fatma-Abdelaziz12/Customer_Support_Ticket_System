package com.mycompany.customer_support_ticket_system;

/**
 * A priority queue of tickets implemented from scratch as a binary min-heap
 * stored in a resizable array.
 *
 * Ordering: the ticket with the smallest priority level comes first (CRITICAL
 * before HIGH). Tickets of equal priority are ordered by arrival (smaller id first),
 * so equally urgent tickets are still served first-come, first-served.
 *
 * insert / extractMin / removeById are O(log n); findById is O(n).
 * peek, extractMin, findById and removeById return null when there is nothing to return.
 */
public class TicketPriorityQueue {

    private static final int INITIAL_CAPACITY = 8;

    private Ticket[] heap = new Ticket[INITIAL_CAPACITY];
    private int size;

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** True if ticket a must be served before ticket b. */
    private static boolean before(Ticket a, Ticket b) {
        int pa = a.getPriority().getLevel();
        int pb = b.getPriority().getLevel();
        if (pa != pb) {
            return pa < pb;
        }
        return a.getId() < b.getId();
    }

    public void insert(Ticket ticket) {
        if (size == heap.length) {
            grow();
        }
        heap[size] = ticket;
        siftUp(size);
        size++;
    }

    public Ticket extractMin() {
        if (size == 0) {
            return null;
        }
        Ticket top = heap[0];
        removeAt(0);
        return top;
    }

    public Ticket peek() {
        return size == 0 ? null : heap[0];
    }

    public Ticket findById(int id) {
        int index = indexOf(id);
        return index < 0 ? null : heap[index];
    }

    public Ticket removeById(int id) {
        int index = indexOf(id);
        if (index < 0) {
            return null;
        }
        Ticket removed = heap[index];
        removeAt(index);
        return removed;
    }

    /** Returns all tickets in serving order without changing this queue. */
    public Ticket[] toSortedArray() {
        // Work on a copy of the heap so the real one is left untouched.
        TicketPriorityQueue copy = new TicketPriorityQueue();
        copy.heap = new Ticket[heap.length];
        for (int i = 0; i < size; i++) {
            copy.heap[i] = heap[i];
        }
        copy.size = size;

        Ticket[] result = new Ticket[size];
        for (int i = 0; i < result.length; i++) {
            result[i] = copy.extractMin();
        }
        return result;
    }

    /**
     * Returns a copy of the tickets in the order they are stored in the heap's array
     * (index 0 is the root; the children of index i are 2i+1 and 2i+2). Not the serving order.
     */
    public Ticket[] toHeapArray() {
        Ticket[] result = new Ticket[size];
        for (int i = 0; i < size; i++) {
            result[i] = heap[i];
        }
        return result;
    }

    private int indexOf(int id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void removeAt(int index) {
        size--;
        if (index == size) {          // removing the last element: nothing to repair
            heap[size] = null;
            return;
        }
        heap[index] = heap[size];     // move the last element into the hole
        heap[size] = null;
        // The moved element may need to go up or down, depending on its new neighbours.
        siftDown(index);
        siftUp(index);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (before(heap[i], heap[parent])) {
                swap(i, parent);
                i = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int best = i;
            if (left < size && before(heap[left], heap[best])) {
                best = left;
            }
            if (right < size && before(heap[right], heap[best])) {
                best = right;
            }
            if (best == i) {
                break;
            }
            swap(i, best);
            i = best;
        }
    }

    private void swap(int i, int j) {
        Ticket tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    private void grow() {
        Ticket[] bigger = new Ticket[heap.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = heap[i];
        }
        heap = bigger;
    }
}
