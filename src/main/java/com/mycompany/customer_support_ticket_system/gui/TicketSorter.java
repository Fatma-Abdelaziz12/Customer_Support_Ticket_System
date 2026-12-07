package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Ticket;

/**
 * Sorting used by the Tickets screen. The sort itself is a hand-written, stable merge sort;
 * no library sorting method is used.
 */
final class TicketSorter {
    private TicketSorter() { }

    enum Mode {
        SERVING_ORDER("Serving order"),
        OLDEST("Oldest first"),
        NEWEST("Newest first"),
        PRIORITY("Priority"),
        CUSTOMER("Customer A-Z");

        private final String label;

        Mode(String label) { this.label = label; }

        @Override public String toString() { return label; }
    }

    /** Returns a sorted copy; the input array is not changed. SERVING_ORDER keeps the given order. */
    static Ticket[] sort(Ticket[] input, Mode mode) {
        Ticket[] copy = new Ticket[input.length];
        for (int i = 0; i < input.length; i++) {
            copy[i] = input[i];
        }
        if (mode != Mode.SERVING_ORDER && copy.length > 1) {
            mergeSort(copy, new Ticket[copy.length], 0, copy.length - 1, mode);
        }
        return copy;
    }

    private static void mergeSort(Ticket[] a, Ticket[] tmp, int lo, int hi, Mode mode) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) / 2;
        mergeSort(a, tmp, lo, mid, mode);
        mergeSort(a, tmp, mid + 1, hi, mode);
        int i = lo;
        int j = mid + 1;
        int k = lo;
        while (i <= mid && j <= hi) {
            // "<=" on the left element keeps equal items in their original order (stable)
            if (comesBeforeOrEqual(a[i], a[j], mode)) {
                tmp[k++] = a[i++];
            } else {
                tmp[k++] = a[j++];
            }
        }
        while (i <= mid) {
            tmp[k++] = a[i++];
        }
        while (j <= hi) {
            tmp[k++] = a[j++];
        }
        for (k = lo; k <= hi; k++) {
            a[k] = tmp[k];
        }
    }

    private static boolean comesBeforeOrEqual(Ticket x, Ticket y, Mode mode) {
        switch (mode) {
            case OLDEST:
                return x.getId() <= y.getId();
            case NEWEST:
                return x.getId() >= y.getId();
            case PRIORITY:
                if (x.getPriority().getLevel() != y.getPriority().getLevel()) {
                    return x.getPriority().getLevel() < y.getPriority().getLevel();
                }
                return x.getId() <= y.getId();
            case CUSTOMER:
                int c = x.getCustomerName().compareToIgnoreCase(y.getCustomerName());
                if (c != 0) {
                    return c < 0;
                }
                return x.getId() <= y.getId();
            default:
                return true;
        }
    }
}
