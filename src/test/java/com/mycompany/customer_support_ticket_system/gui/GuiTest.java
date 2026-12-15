package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import com.mycompany.customer_support_ticket_system.TicketService;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * End-to-end test of the GUI. It opens the real window and drives the real buttons, fields,
 * cards and dialogs. Needs a display (on a server run it under xvfb-run).
 * Run: java -cp out com.mycompany.customer_support_ticket_system.gui.GuiTest [screenshotDir]
 */
public class GuiTest {
    private static int checks;
    private static int failures;
    private static String shotDir;

    private static MainFrame frame;
    private static TicketService svc;
    private static AppContext ctx;

    // ------------------------------------------------------------------ helpers

    private static void check(boolean ok, String name) {
        checks++;
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + name);
        }
    }

    private static <T> T edt(Callable<T> c) {
        try {
            if (SwingUtilities.isEventDispatchThread()) {
                return c.call();
            }
            Object[] box = new Object[1];
            SwingUtilities.invokeAndWait(() -> {
                try { box[0] = c.call(); } catch (Exception e) { throw new RuntimeException(e); }
            });
            @SuppressWarnings("unchecked") T t = (T) box[0];
            return t;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void edt(Runnable r) {
        edt(() -> { r.run(); return null; });
    }

    private static <T extends Component> T find(Container root, String name, Class<T> type) {
        if (name.equals(root.getName()) && type.isInstance(root)) {
            return type.cast(root);
        }
        for (Component c : root.getComponents()) {
            if (c instanceof Container) {
                T r = find((Container) c, name, type);
                if (r != null) {
                    return r;
                }
            } else if (name.equals(c.getName()) && type.isInstance(c)) {
                return type.cast(c);
            }
        }
        return null;
    }

    private static <T extends Component> T get(String name, Class<T> type) {
        T t = edt(() -> find(frame.getRootPane(), name, type));
        if (t == null) {
            failures++;
            checks++;
            System.out.println("FAIL: component not found: " + name);
            throw new IllegalStateException("missing " + name);
        }
        return t;
    }

    @SuppressWarnings("unchecked")
    private static JComboBox<Priority> priorityCombo() {
        return get("detailsPriorityCombo", JComboBox.class);
    }

    private static boolean exists(String name) {
        return edt(() -> find(frame.getRootPane(), name, Component.class)) != null;
    }

    private static void click(String name) {
        AbstractButton b = get(name, AbstractButton.class);
        edt(() -> b.doClick());
    }

    private static void clickPanel(String name) {
        Component c = get(name, Component.class);
        edt(() -> c.dispatchEvent(new MouseEvent(c, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, 5, 5, 1, false)));
    }

    private static String text(String name) {
        JLabel l = get(name, JLabel.class);
        return edt(() -> l.getText());
    }

    private static void type(String fieldName, String value) {
        javax.swing.text.JTextComponent t = get(fieldName, javax.swing.text.JTextComponent.class);
        edt(() -> t.setText(value));
    }

    private static boolean toastHas(String part) {
        return edt(() -> {
            for (String m : ctx.toaster.activeMessages()) {
                if (m.contains(part)) {
                    return true;
                }
            }
            return false;
        });
    }

    private static void go(String view) {
        click("nav-" + view);
    }

    private static int cardCount() {
        return edt(() -> {
            int n = 0;
            for (Ticket t : svc.waiting()) {
                if (find(frame.getRootPane(), "card-" + t.getId(), Component.class) != null) {
                    n++;
                }
            }
            for (TicketService.ServedRecord r : svc.servedRecords()) {
                if (find(frame.getRootPane(), "card-" + r.getTicket().getId(), Component.class) != null) {
                    n++;
                }
            }
            return n;
        });
    }

    private static int cardY(int id) {
        Component c = get("card-" + id, Component.class);
        return edt(() -> c.getY());
    }

    /** Opens a confirmation dialog by running the action, then answers it with the named button. */
    private static boolean answerDialog(Runnable action, String buttonName) throws Exception {
        SwingUtilities.invokeLater(action);
        long end = System.currentTimeMillis() + 5000;
        JDialog dlg = null;
        while (System.currentTimeMillis() < end && dlg == null) {
            Thread.sleep(50);
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && "confirmDialog".equals(w.getName()) && w.isVisible()) {
                    dlg = (JDialog) w;
                }
            }
        }
        if (dlg == null) {
            return false;
        }
        final JDialog d = dlg;
        AbstractButton b = edt(() -> find(d.getRootPane(), buttonName, AbstractButton.class));
        edt(() -> b.doClick());
        Thread.sleep(150);
        return !d.isVisible();
    }

    private static void shot(String name) throws Exception {
        if (shotDir == null) {
            return;
        }
        Thread.sleep(300);
        edt(() -> {
            try {
                BufferedImage img = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_RGB);
                frame.getRootPane().paint(img.getGraphics());
                ImageIO.write(img, "png", new File(shotDir, name + ".png"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void freshApp() {
        edt(() -> {
            if (frame != null) {
                frame.dispose();
            }
            svc = new TicketService();
            frame = new MainFrame(svc);
            ctx = frame.context();
            frame.setVisible(true);
        });
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            shotDir = args[0];
            new File(shotDir).mkdirs();
        }
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        testSorter();
        freshApp();
        Thread.sleep(300);
        testStartupAndNavigation();
        testDashboardSamples();
        testAddValidation();
        testAddTicket();
        testInternals();
        testTicketsSearchFilterSort();
        testDetailsAndReprioritize();
        testCancel();
        testServe();
        testStatistics();
        testEmptyStates();
        System.out.println(checks + " GUI checks, " + failures + " failures");
        System.exit(failures > 0 ? 1 : 0);
    }

    // ------------------------------------------------------------------ tests

    static void testSorter() {
        Ticket[] in = {
            new Ticket(1, "hany", "x", Priority.NORMAL), new Ticket(2, "Ahmed", "x", Priority.HIGH),
            new Ticket(3, "karim", "x", Priority.CRITICAL), new Ticket(4, "ahmed", "x", Priority.NORMAL),
            new Ticket(5, "Mona", "x", Priority.HIGH)};
        Ticket[] oldest = TicketSorter.sort(in, TicketSorter.Mode.OLDEST);
        Ticket[] newest = TicketSorter.sort(in, TicketSorter.Mode.NEWEST);
        Ticket[] prio = TicketSorter.sort(in, TicketSorter.Mode.PRIORITY);
        Ticket[] cust = TicketSorter.sort(in, TicketSorter.Mode.CUSTOMER);
        Ticket[] same = TicketSorter.sort(in, TicketSorter.Mode.SERVING_ORDER);
        check(ids(oldest).equals("12345"), "sorter oldest " + ids(oldest));
        check(ids(newest).equals("54321"), "sorter newest " + ids(newest));
        check(ids(prio).equals("32514"), "sorter priority " + ids(prio));
        check(ids(cust).equals("24135"), "sorter customer (stable, case-insensitive) " + ids(cust));
        check(ids(same).equals("12345") && same != in, "sorter serving order is a copy");
        check(ids(in).equals("12345"), "sorter does not change its input");
        check(TicketSorter.sort(new Ticket[0], TicketSorter.Mode.PRIORITY).length == 0, "sorter empty");
        Ticket[] one = {in[0]};
        check(TicketSorter.sort(one, TicketSorter.Mode.PRIORITY).length == 1, "sorter single");
    }

    private static String ids(Ticket[] a) {
        StringBuilder sb = new StringBuilder();
        for (Ticket t : a) {
            sb.append(t.getId());
        }
        return sb.toString();
    }

    static void testStartupAndNavigation() {
        check("dashboard".equals(edt(() -> frame.currentView())), "starts on dashboard");
        check(text("pageTitle").equals("Dashboard"), "dashboard title");
        check(text("statWaiting").equals("0") && text("statServed").equals("0"), "stats start at zero");
        check(text("sidebarWaiting").equals("0 waiting"), "sidebar starts at 0");
        check(text("heroSummary").contains("empty"), "hero says desk is empty");
        go("tickets");
        check("tickets".equals(edt(() -> frame.currentView())) && text("pageTitle").equals("Tickets"), "nav tickets");
        go("add");
        check(text("pageTitle").equals("New ticket"), "nav add");
        go("stats");
        check(text("pageTitle").equals("Statistics"), "nav stats");
        go("internals");
        check(text("pageTitle").equals("Data Structures"), "nav data structures");
        go("dashboard");
        check(text("pageTitle").equals("Dashboard"), "nav dashboard");
    }

    static void testDashboardSamples() throws Exception {
        click("dashSamples");
        check(svc.waitingCount() == 5, "samples add 5 tickets");
        check(text("statWaiting").equals("5") && text("statUrgent").equals("2") && text("statRegular").equals("3"),
                "dashboard stats follow the data");
        check(text("sidebarWaiting").equals("5 waiting"), "sidebar follows the data");
        check(text("heroSummary").contains("5 tickets waiting") && text("heroSummary").contains("2 of them urgent"),
                "hero summary: " + text("heroSummary"));
        check(text("nextTitle").contains("#3") && text("nextTitle").contains("Karim"), "next up is the critical ticket");
        check(toastHas("5 sample tickets"), "toast after loading samples");
        shot("g1_dashboard");
    }

    static void testAddValidation() throws Exception {
        go("add");
        int before = svc.waitingCount();
        click("addSubmit");
        check(svc.waitingCount() == before, "empty form creates nothing");
        check(!text("addNameError").trim().isEmpty() && !text("addDescError").trim().isEmpty(), "both errors shown");
        check(toastHas("fix the highlighted"), "error toast for invalid form");
        shot("g2_add_errors");
        type("addName", "Youssef");
        check(text("addNameError").trim().isEmpty(), "name error clears while typing");
        click("addSubmit");
        check(svc.waitingCount() == before && !text("addDescError").trim().isEmpty(), "missing description rejected");
        type("addName", "   ");
        type("addDesc", "Something broke");
        click("addSubmit");
        check(svc.waitingCount() == before && !text("addNameError").trim().isEmpty(), "blank name rejected");
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 61; i++) {
            longName.append('a');
        }
        type("addName", longName.toString());
        click("addSubmit");
        check(svc.waitingCount() == before && text("addNameError").contains("60"), "name over 60 chars rejected");
        StringBuilder longDesc = new StringBuilder();
        for (int i = 0; i < 301; i++) {
            longDesc.append('b');
        }
        type("addName", "Youssef");
        type("addDesc", longDesc.toString());
        click("addSubmit");
        check(svc.waitingCount() == before && text("addDescError").contains("300"), "description over 300 chars rejected");
        click("addClear");
        check(get("addName", javax.swing.text.JTextComponent.class).getText().isEmpty()
                && get("addDesc", JTextArea.class).getText().isEmpty()
                && text("addNameError").trim().isEmpty() && text("addDescError").trim().isEmpty(), "clear resets the form");
    }

    static void testAddTicket() throws Exception {
        go("add");
        // waiting now: Karim(crit,3) Mona(high,4) | Ahmed(1) Hany(2) Nour(5)
        check(text("addPrediction").equals("#6"), "prediction for normal: " + text("addPrediction"));
        clickPanel("priority-CRITICAL");
        check(text("addPrediction").equals("#2"), "prediction for critical: " + text("addPrediction"));
        clickPanel("priority-HIGH");
        check(text("addPrediction").equals("#3"), "prediction for high: " + text("addPrediction"));
        clickPanel("priority-CRITICAL");
        type("addName", "Youssef");
        type("addDesc", "Login broken for the whole team");
        type("addFlight", "MS985");
        type("addDestination", "Dubai");
        type("addDate", java.time.LocalDate.now().toString());
        type("addRef", "K7M2QP");
        click("addSubmit");
        check(svc.waitingCount() == 6, "valid form creates a ticket");
        Ticket z = edt(() -> svc.find(6));
        check(z != null && z.getCustomerName().equals("Youssef") && z.getPriority() == Priority.CRITICAL, "ticket data correct");
        check(z != null && z.getFlightNumber().equals("MS985") && z.getDestination().equals("Dubai")
                && z.getBookingRef().equals("K7M2QP") && z.getTravelDate() != null, "flight details saved");
        check(svc.positionOf(6) == 2, "critical ticket placed right behind the existing critical one");
        check(text("addBannerText").contains("#6") && text("addBannerText").contains("position 2"), "banner: " + text("addBannerText"));
        check(toastHas("Ticket #6 created"), "success toast");
        check(get("addName", javax.swing.text.JTextComponent.class).getText().isEmpty(), "form cleared after success");
        check(text("addPrediction").equals("#7"), "prediction reset to normal: " + text("addPrediction"));
        shot("g3_add_success");
        click("addViewTicket");
        check("tickets".equals(edt(() -> frame.currentView())), "View ticket opens the Tickets screen");
        check(edt(() -> get("detailsPanel", TicketDetailsPanel.class).shownTicketId()) == 6, "and selects the new ticket");
    }

    static void testInternals() throws Exception {
        go("internals");
        // urgent heap: Karim(crit,3) Youssef(crit,6) Mona(high,4)   regular list: Ahmed(1) Hany(2) Nour(5)
        check(exists("listDiagram") && exists("heapDiagram"), "data structures: both diagrams are shown");
        check(svc.urgentHeapLayout().length == 3 && svc.urgentHeapLayout()[0].getId() == 3, "heap array starts with the root");
        shot("g4a_internals");
    }

    static void testTicketsSearchFilterSort() throws Exception {
        go("tickets");
        check(cardCount() == 6, "6 cards shown");
        check(text("countLabel").equals("Showing 6 of 6 tickets"), "count label");
        type("searchField", "karim");
        check(cardCount() == 1 && exists("card-3"), "search by customer");
        type("searchField", "#4");
        check(cardCount() == 1 && exists("card-4"), "search by #id");
        type("searchField", "LOGIN");
        check(cardCount() == 1 && exists("card-6"), "search in description, case-insensitive");
        type("searchField", "critical");
        check(cardCount() == 2, "search by priority name");
        shot("g4_search");
        type("searchField", "zzzz");
        check(cardCount() == 0 && exists("emptyState") && exists("clearFilters"), "no-match empty state");
        check(text("countLabel").equals("Showing 0 of 6 tickets"), "count label for no match");
        shot("g5_no_match");
        click("clearFilters");
        check(cardCount() == 6, "clear filters restores the list");
        click("filterCritical");
        check(cardCount() == 2 && exists("card-3") && exists("card-6"), "filter Critical");
        click("filterHigh");
        check(cardCount() == 1 && exists("card-4"), "filter High");
        click("filterNormal");
        check(cardCount() == 3, "filter Normal");
        type("searchField", "hany");
        check(cardCount() == 1 && exists("card-2"), "search and filter combine");
        type("searchField", "");
        click("filterAll");
        check(cardCount() == 6, "filter All");

        @SuppressWarnings("unchecked")
        JComboBox<TicketSorter.Mode> sort = get("sortCombo", JComboBox.class);
        edt(() -> sort.setSelectedItem(TicketSorter.Mode.CUSTOMER));
        // Ahmed(1) Hany(2) Karim(3) Mona(4) Nour(5) Youssef(6) from top to bottom
        check(cardY(1) < cardY(2) && cardY(2) < cardY(3) && cardY(3) < cardY(4) && cardY(4) < cardY(5) && cardY(5) < cardY(6),
                "sort by customer A-Z");
        edt(() -> sort.setSelectedItem(TicketSorter.Mode.NEWEST));
        check(cardY(6) < cardY(5) && cardY(5) < cardY(4) && cardY(2) < cardY(1), "sort newest first");
        edt(() -> sort.setSelectedItem(TicketSorter.Mode.OLDEST));
        check(cardY(1) < cardY(2) && cardY(5) < cardY(6), "sort oldest first");
        edt(() -> sort.setSelectedItem(TicketSorter.Mode.PRIORITY));
        check(cardY(3) < cardY(6) && cardY(6) < cardY(4) && cardY(4) < cardY(1), "sort by priority");
        edt(() -> sort.setSelectedItem(TicketSorter.Mode.SERVING_ORDER));
        // serving order: Karim(3) Youssef(6) Mona(4) Ahmed(1) Hany(2) Nour(5)
        check(cardY(3) < cardY(6) && cardY(6) < cardY(4) && cardY(4) < cardY(1) && cardY(1) < cardY(2) && cardY(2) < cardY(5),
                "serving order matches the queues");
    }

    static void testDetailsAndReprioritize() throws Exception {
        TicketDetailsPanel details = get("detailsPanel", TicketDetailsPanel.class);
        clickPanel("card-4");
        check(edt(() -> details.shownTicketId()) == 4, "clicking a card shows its details");
        clickPanel("card-1");
        check(edt(() -> details.shownTicketId()) == 1, "details follow the selection");
        check(text("detailsWait").matches("\\d+[smh].*"), "live waiting time: " + text("detailsWait"));

        JComboBox<Priority> combo = priorityCombo();
        AbstractButton apply = get("detailsApply", AbstractButton.class);
        check(!edt(() -> apply.isEnabled()), "update disabled while priority unchanged");
        edt(() -> combo.setSelectedItem(Priority.HIGH));
        check(edt(() -> apply.isEnabled()), "update enabled after choosing a new priority");
        edt(() -> apply.doClick());
        Ticket ahmed = svc.find(1);
        check(ahmed.getPriority() == Priority.HIGH, "normal -> high applied");
        check(svc.urgentCount() == 4 && svc.regularCount() == 2, "ticket moved to the urgent queue");
        // urgent order: Karim(crit) Youssef(crit) Ahmed(high, id1) Mona(high, id4)
        check(svc.positionOf(1) == 3 && svc.positionOf(4) == 4, "re-prioritized ticket ordered by arrival among equals");
        check(toastHas("Ticket #1"), "toast for priority change");
        check(edt(() -> details.shownTicketId()) == 1, "details stay open after update");

        // promote to critical: jumps ahead of the high tickets, behind older critical ones
        JComboBox<Priority> combo2 = priorityCombo();
        edt(() -> combo2.setSelectedItem(Priority.CRITICAL));
        edt(() -> get("detailsApply", AbstractButton.class).doClick());
        check(svc.positionOf(1) == 1, "promoted to critical, oldest critical goes first: " + svc.positionOf(1));

        // demote to normal: joins the back of the regular queue
        JComboBox<Priority> combo3 = priorityCombo();
        edt(() -> combo3.setSelectedItem(Priority.NORMAL));
        edt(() -> get("detailsApply", AbstractButton.class).doClick());
        check(svc.find(1).getPriority() == Priority.NORMAL && svc.regularTickets()[svc.regularCount() - 1].getId() == 1,
                "demoted ticket joins the back of the regular queue");
        check(svc.reprioritizedCount() == 3, "three priority changes counted");
        shot("g6_details");
    }

    static void testCancel() throws Exception {
        clickPanel("card-2");
        int before = svc.waitingCount();
        boolean closed = answerDialog(() -> get("detailsCancel", AbstractButton.class).doClick(), "dialogCancel");
        check(closed && svc.waitingCount() == before && svc.find(2) != null, "declining the dialog keeps the ticket");
        closed = answerDialog(() -> get("detailsCancel", AbstractButton.class).doClick(), "dialogConfirm");
        check(closed && svc.waitingCount() == before - 1 && svc.find(2) == null, "confirming removes the ticket");
        check(svc.cancelledCount() == 1, "cancel counted");
        check(!exists("card-2"), "card disappears from the list");
        check(edt(() -> get("detailsPanel", TicketDetailsPanel.class).shownTicketId()) == null, "details reset after cancel");
        check(toastHas("cancelled"), "toast after cancel");
    }

    static void testServe() throws Exception {
        // waiting now: Karim(3) Youssef(6) Mona(4) | Nour(5) Ahmed(1)
        int w = svc.waitingCount();
        click("serveNextButton");
        check(svc.servedCount() == 1 && svc.waitingCount() == w - 1 && svc.find(3) == null, "serve next takes the most urgent ticket");
        check(toastHas("Now serving #3"), "serving toast");
        check(text("sidebarWaiting").equals((w - 1) + " waiting"), "sidebar updates after serving");
        click("tabServed");
        check(cardCount() == 1 && exists("card-3"), "served tab lists the served ticket");
        clickPanel("card-3");
        check(edt(() -> get("detailsPanel", TicketDetailsPanel.class).shownTicketId()) == 3, "served ticket details");
        check(!exists("detailsApply") && !exists("detailsCancel"), "served tickets have no actions");
        shot("g7_served");
        click("tabWaiting");
        go("dashboard");
        click("heroServe");
        check(svc.servedCount() == 2 && svc.servedRecords()[1].getTicket().getId() == 6, "dashboard Serve next works");
        click("dashServe");
        check(svc.servedCount() == 3 && svc.servedRecords()[2].getTicket().getId() == 4, "Serve now works");
        click("dashDetails");
        check("tickets".equals(edt(() -> frame.currentView())), "View details opens Tickets");
        check(edt(() -> get("detailsPanel", TicketDetailsPanel.class).shownTicketId()) == svc.peekNext().getId(), "and selects the next ticket");
        while (svc.waitingCount() > 0) {
            click("serveNextButton");
        }
        int served = svc.servedCount();
        click("serveNextButton");
        check(svc.servedCount() == served && toastHas("No tickets are waiting"), "serving an empty desk is handled");
        check(cardCount() == 0 && exists("emptyState"), "empty waiting list shows empty state");
        shot("g8_empty_waiting");
    }

    static void testStatistics() throws Exception {
        go("stats");
        check(text("statCreated").equals(String.valueOf(svc.createdCount())) && svc.createdCount() == 6, "created stat");
        check(text("statsServed").equals(String.valueOf(svc.servedCount())) && svc.servedCount() == 5, "served stat");
        check(text("statCancelled").equals("1"), "cancelled stat");
        check(text("statUpdated").equals("3"), "priority-change stat");
        shot("g9_stats");
    }

    static void testEmptyStates() throws Exception {
        freshApp();
        go("tickets");
        check(exists("emptyState") && exists("emptySamples") && exists("emptyAdd"), "fresh desk: empty state with actions");
        click("emptySamples");
        check(svc.waitingCount() == 5 && cardCount() == 5, "sample button in empty state fills the list");
        click("tabServed");
        check(exists("emptyState") && !exists("emptySamples"), "served tab empty state");
        click("tabWaiting");
        // keep the original console backend intact: same ordering rules through the GUI service
        check(svc.waiting()[0].getId() == 3 && svc.waiting()[1].getId() == 4 && svc.waiting()[2].getId() == 1,
                "service order = urgent by priority, then regular FIFO");
        freshApp();
        check(edt(() -> svc.waitingCount()) == 0, "new window starts with an empty desk");
    }
}
