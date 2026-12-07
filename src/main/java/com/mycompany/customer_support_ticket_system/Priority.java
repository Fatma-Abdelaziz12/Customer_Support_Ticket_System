package com.mycompany.customer_support_ticket_system;

/**
 * Priority levels of a ticket. A smaller level number means more urgent.
 * CRITICAL and HIGH are "urgent" and are handled by the priority queue;
 * NORMAL tickets are handled by the FIFO queue.
 */
public enum Priority {
    CRITICAL(1),
    HIGH(2),
    NORMAL(3);

    private final int level;

    Priority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    /** Urgent tickets go to the priority queue, everything else to the regular queue. */
    public boolean isUrgent() {
        return this != NORMAL;
    }

    /** Converts 1..3 to a Priority, or returns null if the level is invalid. */
    public static Priority fromLevel(int level) {
        for (Priority p : values()) {
            if (p.level == level) {
                return p;
            }
        }
        return null;
    }
}
