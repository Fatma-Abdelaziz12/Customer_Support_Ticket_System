package com.mycompany.customer_support_ticket_system;

/**
 * Priority levels of a ticket. A smaller level number means more urgent.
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
