package com.mycompany.customer_support_ticket_system;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Application-level facade used by the GUI. It delegates every queue operation to
 * {@link SupportSystem} (and therefore to the hand-written queue and heap) and only adds
 * what a graphical front end needs on top: a history of served tickets, counters for
 * statistics, an activity log, and change notifications so views can refresh.
 * It contains no queue or sorting logic of its own.
 */
public class TicketService {

    public enum ActivityType { CREATED, SERVED, UPDATED, CANCELLED, INFO }

    /** One line of the activity log. */
    public static final class ActivityEntry {
        private final LocalTime time;
        private final ActivityType type;
        private final String message;

        ActivityEntry(ActivityType type, String message) {
            this.time = LocalTime.now().withNano(0);
            this.type = type;
            this.message = message;
        }

        public LocalTime getTime() { return time; }
        public ActivityType getType() { return type; }
        public String getMessage() { return message; }
    }

    /** A ticket that has been served, with when it was served and how long it waited. */
    public static final class ServedRecord {
        private final Ticket ticket;
        private final LocalTime servedAt;
        private final long waitedSeconds;

        ServedRecord(Ticket ticket, LocalTime servedAt, long waitedSeconds) {
            this.ticket = ticket;
            this.servedAt = servedAt;
            this.waitedSeconds = waitedSeconds;
        }

        public Ticket getTicket() { return ticket; }
        public LocalTime getServedAt() { return servedAt; }
        public long getWaitedSeconds() { return waitedSeconds; }
    }

    private final SupportSystem system;
    private final List<ServedRecord> served = new ArrayList<>();
    private final List<ActivityEntry> activity = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private int createdCount;
    private int cancelledCount;
    private int reprioritizedCount;

    public TicketService() {
        this(new SupportSystem());
    }

    public TicketService(SupportSystem system) {
        this.system = system;
        log(ActivityType.INFO, "Support desk opened");
    }

    // ------------------------------------------------------------------ commands

    /** Creates a ticket (validation is done by SupportSystem). */
    public Ticket submit(String customer, String description, Priority priority) {
        Ticket t = system.submitTicket(customer, description, priority);
        createdCount++;
        log(ActivityType.CREATED, "Ticket #" + t.getId() + " created for " + t.getCustomerName()
                + " (" + pretty(priority) + ")");
        fireChanged();
        return t;
    }

    /** Serves the next ticket (urgent first). Returns null when nothing is waiting. */
    public Ticket serveNext() {
        Ticket t = system.serveNext();
        if (t == null) {
            return null;
        }
        LocalTime now = LocalTime.now().withNano(0);
        long waited = secondsBetween(t.getArrivalInstant(), Instant.now());
        served.add(new ServedRecord(t, now, waited));
        log(ActivityType.SERVED, "Ticket #" + t.getId() + " served (" + t.getCustomerName() + ")");
        fireChanged();
        return t;
    }

    /** Changes a waiting ticket's priority; returns SupportSystem's description of the result. */
    public String reprioritize(int ticketId, Priority newPriority) {
        Ticket t = find(ticketId);
        Priority old = t == null ? null : t.getPriority();
        String message = system.reprioritize(ticketId, newPriority);
        if (old != null && old != newPriority) {
            reprioritizedCount++;
            log(ActivityType.UPDATED, "Ticket #" + ticketId + " changed from " + pretty(old)
                    + " to " + pretty(newPriority));
            fireChanged();
        }
        return message;
    }

    /** Withdraws a waiting ticket. */
    public Ticket cancel(int ticketId) {
        Ticket t = system.cancelTicket(ticketId);
        cancelledCount++;
        log(ActivityType.CANCELLED, "Ticket #" + t.getId() + " cancelled (" + t.getCustomerName() + ")");
        fireChanged();
        return t;
    }

    /** Adds the same five sample tickets as the console version. Returns how many were added. */
    public int loadSamples() {
        submit("Alice", "Cannot reset password", Priority.NORMAL);
        submit("Bob", "Invoice question", Priority.NORMAL);
        submit("Carol", "Payment page is down", Priority.CRITICAL);
        submit("Dave", "Slow dashboard", Priority.HIGH);
        submit("Erin", "Change email address", Priority.NORMAL);
        return 5;
    }

    // ------------------------------------------------------------------ queries

    /** Next ticket to be served, or null. */
    public Ticket peekNext() { return system.peekNext(); }

    /** All waiting tickets in serving order: urgent (most urgent first), then regular (FIFO). */
    public Ticket[] waiting() {
        Ticket[] urgent = system.getUrgentTickets();
        Ticket[] regular = system.getRegularTickets();
        Ticket[] all = new Ticket[urgent.length + regular.length];
        for (int i = 0; i < urgent.length; i++) {
            all[i] = urgent[i];
        }
        for (int i = 0; i < regular.length; i++) {
            all[urgent.length + i] = regular[i];
        }
        return all;
    }

    public Ticket[] urgentTickets() { return system.getUrgentTickets(); }
    public Ticket[] regularTickets() { return system.getRegularTickets(); }
    public int urgentCount() { return system.urgentCount(); }
    public int regularCount() { return system.regularCount(); }
    public int waitingCount() { return system.totalWaiting(); }

    /** Waiting ticket by id, or null. */
    public Ticket find(int id) {
        Ticket[] all = waiting();
        for (Ticket t : all) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    /** 1-based place in the serving order, or -1 if the ticket is not waiting. */
    public int positionOf(int id) {
        Ticket[] all = waiting();
        for (int i = 0; i < all.length; i++) {
            if (all[i].getId() == id) {
                return i + 1;
            }
        }
        return -1;
    }

    /** Served tickets in the order they were served (oldest first). */
    public ServedRecord[] servedRecords() {
        return served.toArray(new ServedRecord[0]);
    }

    public ServedRecord findServed(int id) {
        for (ServedRecord r : served) {
            if (r.getTicket().getId() == id) {
                return r;
            }
        }
        return null;
    }

    /** Activity log, newest first. */
    public ActivityEntry[] activityNewestFirst() {
        ActivityEntry[] result = new ActivityEntry[activity.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = activity.get(activity.size() - 1 - i);
        }
        return result;
    }

    // ------------------------------------------------------------------ statistics

    public int createdCount() { return createdCount; }
    public int servedCount() { return served.size(); }
    public int cancelledCount() { return cancelledCount; }
    public int reprioritizedCount() { return reprioritizedCount; }

    public int waitingCount(Priority p) {
        int n = 0;
        for (Ticket t : waiting()) {
            if (t.getPriority() == p) {
                n++;
            }
        }
        return n;
    }

    /** The waiting ticket that arrived first, or null. */
    public Ticket oldestWaiting() {
        Ticket oldest = null;
        for (Ticket t : waiting()) {
            if (oldest == null || t.getId() < oldest.getId()) {
                oldest = t;
            }
        }
        return oldest;
    }

    /** Average seconds the currently waiting tickets have waited (0 if none). */
    public long averageWaitingSeconds() {
        Ticket[] all = waiting();
        if (all.length == 0) {
            return 0;
        }
        long sum = 0;
        for (Ticket t : all) {
            sum += secondsSince(t.getArrivalInstant());
        }
        return sum / all.length;
    }

    /** Average seconds served tickets waited before being served (0 if none). */
    public long averageServedWaitSeconds() {
        if (served.isEmpty()) {
            return 0;
        }
        long sum = 0;
        for (ServedRecord r : served) {
            sum += r.getWaitedSeconds();
        }
        return sum / served.size();
    }

    // ------------------------------------------------------------------ listeners

    /** Registers a callback that runs after every change to the queues or history. */
    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        for (Runnable r : listeners) {
            r.run();
        }
    }

    private void log(ActivityType type, String message) {
        activity.add(new ActivityEntry(type, message));
    }

    // ------------------------------------------------------------------ helpers

    /** "CRITICAL" -> "Critical". */
    public static String pretty(Priority p) {
        String n = p.name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }

    /** Elapsed whole seconds from an arrival instant to now, including multi-day waits. */
    public static long secondsSince(Instant from) {
        return secondsBetween(from, Instant.now().truncatedTo(ChronoUnit.SECONDS));
    }

    /** Elapsed whole seconds between two instants; future start times are treated as zero. */
    public static long secondsBetween(Instant from, Instant to) {
        return Math.max(0L, Duration.between(from, to).getSeconds());
    }

    /** 75 -> "1m 15s", 3700 -> "1h 1m", 12 -> "12s". */
    public static String formatDuration(long seconds) {
        if (seconds < 60) {
            return seconds + "s";
        }
        if (seconds < 3600) {
            return (seconds / 60) + "m " + (seconds % 60) + "s";
        }
        return (seconds / 3600) + "h " + ((seconds % 3600) / 60) + "m";
    }
}
