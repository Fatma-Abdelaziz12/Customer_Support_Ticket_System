package com.mycompany.customer_support_ticket_system;

import java.util.Random;

/** Plain-Java self-test (the pom has no JUnit). Run its main method; exits 1 on failure. */
public class TicketSystemTest {
    private static int checks = 0;
    private static int failures = 0;

    private static void check(boolean ok, String name) {
        checks++;
        if (!ok) { failures++; System.out.println("FAIL: " + name); }
    }

    private static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    public static void main(String[] args) {
        testFifoQueue();
        testHeapOrdering();
        testHeapRandomized();
        testSystemServing();
        testReprioritize();
        testValidation();
        testFlightDetails();
        testHeapLayout();
        System.out.println(checks + " checks, " + failures + " failures");
        if (failures > 0) System.exit(1);
    }

    private static Ticket t(int id, Priority p) { return new Ticket(id, "c" + id, "d" + id, p); }

    static void testFifoQueue() {
        TicketQueue q = new TicketQueue();
        check(q.isEmpty() && q.dequeue() == null && q.peek() == null, "empty queue");
        for (int i = 1; i <= 5; i++) q.enqueue(t(i, Priority.NORMAL));
        check(q.size() == 5 && q.peek().getId() == 1, "enqueue/peek");
        check(q.removeById(3).getId() == 3 && q.removeById(3) == null, "remove middle");
        check(q.removeById(5).getId() == 5, "remove tail");
        q.enqueue(t(6, Priority.NORMAL));            // tail must still be valid
        check(q.dequeue().getId() == 1 && q.dequeue().getId() == 2
                && q.dequeue().getId() == 4 && q.dequeue().getId() == 6, "FIFO order after removals");
        check(q.isEmpty() && q.dequeue() == null, "empty again");
        q.enqueue(t(7, Priority.NORMAL));            // reuse after becoming empty
        check(q.dequeue().getId() == 7, "reuse after empty");
    }

    static void testHeapOrdering() {
        TicketPriorityQueue h = new TicketPriorityQueue();
        check(h.extractMin() == null && h.peek() == null, "empty heap");
        h.insert(t(1, Priority.HIGH));
        h.insert(t(2, Priority.CRITICAL));
        h.insert(t(3, Priority.HIGH));
        h.insert(t(4, Priority.CRITICAL));
        Ticket[] sorted = h.toSortedArray();
        check(h.size() == 4, "toSortedArray does not modify heap");
        int[] expected = {2, 4, 1, 3};   // critical by arrival, then high by arrival
        boolean ok = true;
        for (int i = 0; i < 4; i++) ok &= sorted[i].getId() == expected[i];
        check(ok, "priority then arrival ordering");
        for (int i = 0; i < 4; i++) check(h.extractMin().getId() == expected[i], "extract " + i);
    }

    static void testHeapRandomized() {
        Random rnd = new Random(42);
        Priority[] urgent = {Priority.CRITICAL, Priority.HIGH};
        TicketPriorityQueue h = new TicketPriorityQueue();
        boolean[] present = new boolean[501];
        for (int id = 1; id <= 500; id++) {         // forces several array growths
            h.insert(t(id, urgent[rnd.nextInt(2)]));
            present[id] = true;
        }
        for (int i = 0; i < 200; i++) {
            int id = 1 + rnd.nextInt(500);
            boolean removed = h.removeById(id) != null;
            check(removed == present[id], "removeById presence " + id);
            present[id] = false;
        }
        Ticket[] all = h.toSortedArray();
        boolean sortedOk = true;
        for (int i = 1; i < all.length; i++) {
            Ticket a = all[i - 1], b = all[i];
            int la = a.getPriority().getLevel(), lb = b.getPriority().getLevel();
            if (la > lb || (la == lb && a.getId() >= b.getId())) sortedOk = false;
        }
        int expectedCount = 0;
        for (int id = 1; id <= 500; id++) if (present[id]) expectedCount++;
        check(sortedOk && all.length == expectedCount && h.size() == expectedCount, "random heap stays ordered");
    }

    static void testSystemServing() {
        SupportSystem s = new SupportSystem();
        check(s.serveNext() == null && s.peekNext() == null, "empty system");
        s.submitTicket("A", "x", Priority.NORMAL);    // 1
        s.submitTicket("B", "x", Priority.NORMAL);    // 2
        s.submitTicket("C", "x", Priority.HIGH);      // 3
        s.submitTicket("D", "x", Priority.CRITICAL);  // 4
        s.submitTicket("E", "x", Priority.NORMAL);    // 5
        check(s.peekNext().getId() == 4, "peek is most urgent");
        int[] order = {4, 3, 1, 2, 5};
        for (int id : order) check(s.serveNext().getId() == id, "serve order " + id);
        check(s.totalWaiting() == 0, "all served");
    }

    static void testReprioritize() {
        SupportSystem s = new SupportSystem();
        for (int i = 1; i <= 4; i++) s.submitTicket("N" + i, "x", Priority.NORMAL); // 1..4 normal
        s.submitTicket("H", "x", Priority.HIGH);                                   // 5 high
        s.reprioritize(3, Priority.CRITICAL);                      // normal -> urgent
        check(s.urgentCount() == 2 && s.regularCount() == 3, "normal->urgent moves queue");
        check(s.peekNext().getId() == 3, "promoted ticket jumps to front");
        s.reprioritize(5, Priority.CRITICAL);                      // urgent -> more urgent
        check(s.getUrgentTickets()[0].getId() == 3 && s.getUrgentTickets()[1].getId() == 5,
                "same level ordered by arrival");
        s.reprioritize(3, Priority.NORMAL);                        // urgent -> normal (back of queue)
        Ticket[] reg = s.getRegularTickets();
        check(reg.length == 4 && reg[3].getId() == 3, "demoted ticket joins back of FIFO queue");
        check(s.peekNext().getId() == 5, "remaining urgent served first");
        String msg = s.reprioritize(1, Priority.NORMAL);           // no-op keeps position
        check(msg.contains("No change") && s.getRegularTickets()[0].getId() == 1, "no-op keeps place");
        check(throwsIAE(() -> s.reprioritize(99, Priority.HIGH)), "unknown id rejected");
        check(throwsIAE(() -> s.reprioritize(1, null)), "null priority rejected");
        s.serveNext();                                              // serve #5
        check(throwsIAE(() -> s.reprioritize(5, Priority.HIGH)), "served ticket cannot be changed");
    }

    static void testValidation() {
        SupportSystem s = new SupportSystem();
        check(throwsIAE(() -> s.submitTicket("", "x", Priority.NORMAL)), "empty name");
        check(throwsIAE(() -> s.submitTicket("a", "  ", Priority.NORMAL)), "blank description");
        check(throwsIAE(() -> s.submitTicket("a", "x", null)), "null priority");
        check(Priority.fromLevel(0) == null && Priority.fromLevel(4) == null
                && Priority.fromLevel(2) == Priority.HIGH, "fromLevel");
        check(s.totalWaiting() == 0, "invalid tickets not stored");
    }

    static void testFlightDetails() {
        SupportSystem sys = new SupportSystem();
        java.time.LocalDate day = java.time.LocalDate.now().plusDays(2);
        Ticket a = sys.submitTicket(" Amal ", " Lost bag ", Priority.NORMAL, " MS985 ", " Dubai ", day, " K7M2QP ");
        check(a.getFlightNumber().equals("MS985") && a.getBookingRef().equals("K7M2QP")
                && a.getDestination().equals("Dubai") && a.getTravelDate().equals(day), "flight details are trimmed and stored");
        check(a.hasFlight() && a.route().equals("MS985 to Dubai"), "route text");
        Ticket plain = sys.submitTicket("Hany", "Question", Priority.NORMAL);
        check(!plain.hasFlight() && plain.route().isEmpty() && plain.getTravelDate() == null, "ticket without flight details still works");
        sys.submitTicket("Karim", "Cancelled", Priority.CRITICAL, "BA155", "London", day, "C9X3WZ");
        check(sys.serveNext().getCustomerName().equals("Karim") && sys.serveNext().getId() == a.getId(), "serving order is unchanged");
        check(throwsIAE(() -> sys.submitTicket(" ", "x", Priority.NORMAL, "", "", null, "")), "blank name still rejected");
    }

    static void testHeapLayout() {
        TicketPriorityQueue h = new TicketPriorityQueue();
        check(h.toHeapArray().length == 0, "empty heap layout");
        h.insert(t(1, Priority.HIGH));
        h.insert(t(2, Priority.CRITICAL));
        h.insert(t(3, Priority.HIGH));
        Ticket[] layout = h.toHeapArray();
        check(layout.length == 3 && layout[0].getId() == 2, "root of the layout is the most urgent ticket");
        layout[0] = null;
        check(h.peek().getId() == 2, "layout is a copy");
    }
}
