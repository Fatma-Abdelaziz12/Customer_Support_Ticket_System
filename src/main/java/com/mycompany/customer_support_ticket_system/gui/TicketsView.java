package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import com.mycompany.customer_support_ticket_system.TicketService;
import com.mycompany.customer_support_ticket_system.TicketService.ServedRecord;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** The Tickets screen: search, filter, sort, ticket cards and the details panel. */
class TicketsView extends JPanel implements View {
    private final AppContext ctx;
    private final ModernTextField search = new ModernTextField();
    private final ModernComboBox<TicketSorter.Mode> sort = new ModernComboBox<>(TicketSorter.Mode.values());
    private final ModernButton waitingTab = new ModernButton("Waiting", ModernButton.Style.CHIP);
    private final ModernButton servedTab = new ModernButton("Served", ModernButton.Style.CHIP);
    private final ModernButton[] priorityChips = new ModernButton[4];   // All, Critical, High, Normal
    private final JLabel countLabel = new JLabel(" ");
    private final VerticalList list = new VerticalList();
    private final JScrollPane scroll;
    private final TicketDetailsPanel details;

    private boolean showServed;
    private Priority filter;          // null = all priorities
    private Integer selectedId;
    private String lastDetailsKey = "";

    TicketsView(AppContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setName("ticketsView");
        setLayout(new BorderLayout(0, 16));

        // ---------------------------------------------------------------- toolbar
        RoundedPanel toolbar = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        toolbar.setLayout(new BorderLayout(0, 12));
        toolbar.setBorder(new EmptyBorder(16, 18, 14, 18));

        search.setPlaceholder("Search by customer, issue, #id or priority...");
        search.setLeadingIcon(Icons.Kind.SEARCH);
        search.setName("searchField");
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        sort.setName("sortCombo");
        sort.addActionListener(e -> refresh());
        ModernButton serve = new ModernButton("Serve next", ModernButton.Style.PRIMARY).icon(Icons.Kind.ARROW);
        serve.setName("serveNextButton");
        serve.addActionListener(e -> serveNext());

        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setOpaque(false);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(sort);
        right.add(serve);
        row1.add(search, BorderLayout.CENTER);
        row1.add(right, BorderLayout.EAST);

        JPanel row2 = new JPanel(new BorderLayout());
        row2.setOpaque(false);
        waitingTab.setName("tabWaiting");
        servedTab.setName("tabServed");
        waitingTab.addActionListener(e -> setShowServed(false));
        servedTab.addActionListener(e -> setShowServed(true));
        java.util.List<Component> chipItems = new java.util.ArrayList<>();
        chipItems.add(waitingTab);
        chipItems.add(servedTab);
        chipItems.add(Box.createHorizontalStrut(6));
        String[] names = {"All", "Critical", "High", "Normal"};
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            ModernButton chip = new ModernButton(names[i], ModernButton.Style.CHIP);
            chip.setName("filter" + names[i]);
            chip.addActionListener(e -> {
                filter = idx == 0 ? null : Priority.values()[idx - 1];
                refresh();
            });
            priorityChips[i] = chip;
            chipItems.add(chip);
        }
        JPanel chips = Rows.left(8, chipItems.toArray(new Component[0]));
        countLabel.setFont(Theme.font(Font.PLAIN, 12.5f));
        countLabel.setForeground(Theme.MUTED);
        countLabel.setName("countLabel");
        row2.add(chips, BorderLayout.WEST);
        row2.add(countLabel, BorderLayout.EAST);
        toolbar.add(row1, BorderLayout.NORTH);
        toolbar.add(row2, BorderLayout.SOUTH);
        add(toolbar, BorderLayout.NORTH);

        // ---------------------------------------------------------------- list + details
        scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(scroll);
        details = new TicketDetailsPanel(ctx);
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);
        body.add(details, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        refresh();
    }

    // ------------------------------------------------------------------ actions

    private void setShowServed(boolean served) {
        showServed = served;
        selectedId = null;
        lastDetailsKey = "";
        refresh();
    }

    private void serveNext() {
        Ticket t = ctx.service.serveNext();
        if (t == null) {
            ctx.toaster.info("No tickets are waiting.");
        } else {
            ctx.toaster.success("Now serving #" + t.getId() + " - " + t.getCustomerName());
        }
    }

    /** Called by the main window: show the waiting list with this ticket selected. */
    void selectTicket(int id) {
        showServed = false;
        filter = null;
        search.setText("");
        selectedId = id;
        lastDetailsKey = "";
        refresh();
        SwingUtilities.invokeLater(() -> {
            for (Component c : list.getComponents()) {
                if (c instanceof TicketCard && ((TicketCard) c).ticketId() == id) {
                    list.scrollRectToVisible(c.getBounds());
                }
            }
        });
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void refresh() {
        TicketService svc = ctx.service;
        Point viewPos = scroll.getViewport().getViewPosition();

        waitingTab.setText("Waiting (" + svc.waitingCount() + ")");
        servedTab.setText("Served (" + svc.servedCount() + ")");
        waitingTab.setActive(!showServed);
        servedTab.setActive(showServed);
        for (int i = 0; i < priorityChips.length; i++) {
            priorityChips[i].setActive(i == 0 ? filter == null : filter == Priority.values()[i - 1]);
        }

        // 1. base list
        Ticket[] base;
        if (!showServed) {
            base = svc.waiting();
        } else {
            ServedRecord[] recs = svc.servedRecords();
            base = new Ticket[recs.length];
            for (int i = 0; i < recs.length; i++) {          // most recently served first
                base[i] = recs[recs.length - 1 - i].getTicket();
            }
        }
        // 2. filter by priority and search text
        String q = search.getText().trim().toLowerCase();
        Ticket[] shown = new Ticket[base.length];
        int n = 0;
        for (Ticket t : base) {
            if (filter != null && t.getPriority() != filter) {
                continue;
            }
            if (!q.isEmpty() && !matches(t, q)) {
                continue;
            }
            shown[n++] = t;
        }
        Ticket[] filtered = new Ticket[n];
        for (int i = 0; i < n; i++) {
            filtered[i] = shown[i];
        }
        // 3. sort with the hand-written merge sort
        Ticket[] ordered = TicketSorter.sort(filtered, (TicketSorter.Mode) sort.getSelectedItem());

        countLabel.setText("Showing " + ordered.length + " of " + base.length + " tickets");

        // Selection must still be visible after the current search and filters.
        boolean selectedExists = false;
        for (Ticket t : ordered) {
            if (selectedId != null && t.getId() == selectedId) {
                selectedExists = true;
            }
        }
        if (!selectedExists) {
            selectedId = null;
        }

        list.removeAll();
        if (ordered.length == 0) {
            list.add(emptyState(base.length > 0));
        }
        for (Ticket t : ordered) {
            list.add(buildCard(t));
            list.add(Box.createVerticalStrut(10));
        }
        list.revalidate();
        list.repaint();
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(viewPos));

        updateDetails();
    }

    private TicketCard buildCard(Ticket t) {
        boolean sel = selectedId != null && selectedId == t.getId();
        Runnable click = () -> {
            selectedId = t.getId();
            lastDetailsKey = "";
            refresh();
        };
        if (showServed) {
            ServedRecord r = ctx.service.findServed(t.getId());
            return new TicketCard(t, 0, true, "Served at " + r.getServedAt(),
                    "Waited " + TicketService.formatDuration(r.getWaitedSeconds()), sel, click);
        }
        return new TicketCard(t, ctx.service.positionOf(t.getId()), false,
                "Arrived " + t.getArrivalTime(),
                "Waiting " + TicketService.formatDuration(TicketService.secondsSince(t.getArrivalInstant())),
                sel, click);
    }

    private void updateDetails() {
        if (selectedId == null) {
            if (!"empty".equals(lastDetailsKey)) {
                details.showEmpty();
                lastDetailsKey = "empty";
            }
            return;
        }
        Ticket t = showServed ? null : ctx.service.find(selectedId);
        ServedRecord r = showServed ? ctx.service.findServed(selectedId) : null;
        String key = (showServed ? "S" : "W") + selectedId
                + (t != null ? "|" + t.getPriority() + "|" + ctx.service.positionOf(selectedId)
                        + "|" + ctx.service.waitingCount() : "");
        if (key.equals(lastDetailsKey)) {
            return;
        }
        lastDetailsKey = key;
        if (t != null) {
            details.showWaiting(t);
        } else if (r != null) {
            details.showServed(r);
        } else {
            details.showEmpty();
        }
    }

    private static boolean matches(Ticket t, String q) {
        String hay = ("#" + t.getId() + " " + t.getCustomerName() + " " + t.getDescription()
                + " " + Theme.label(t.getPriority())).toLowerCase();
        return hay.contains(q);
    }

    private JPanel emptyState(boolean filtersHideEverything) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setName("emptyState");
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(70, 20, 20, 20));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        String title;
        String sub;
        if (filtersHideEverything) {
            title = "No tickets match your filters";
            sub = "Try a different search term or clear the filters.";
        } else if (showServed) {
            title = "Nothing served yet";
            sub = "Tickets you serve will appear here.";
        } else {
            title = "No tickets are waiting";
            sub = "Create a ticket, or load a few samples to try the system out.";
        }
        TicketDetailsPanel.IconBox icon = new TicketDetailsPanel.IconBox(Icons.Kind.INBOX);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(icon);
        p.add(Box.createVerticalStrut(14));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 18f));
        t.setForeground(Theme.TEXT);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = new JLabel(sub);
        s.setFont(Theme.font(Font.PLAIN, 13.5f));
        s.setForeground(Theme.MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(6));
        p.add(s);
        p.add(Box.createVerticalStrut(18));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        if (filtersHideEverything) {
            ModernButton clear = new ModernButton("Clear filters", ModernButton.Style.PRIMARY);
            clear.setName("clearFilters");
            clear.addActionListener(e -> {
                filter = null;
                search.setText("");
                refresh();
            });
            buttons.add(clear);
        } else if (!showServed) {
            ModernButton add = new ModernButton("New ticket", ModernButton.Style.PRIMARY).icon(Icons.Kind.ADD);
            add.setName("emptyAdd");
            add.addActionListener(e -> ctx.navigator.showView(AppContext.ADD));
            ModernButton sample = new ModernButton("Load sample tickets", ModernButton.Style.SECONDARY);
            sample.setName("emptySamples");
            sample.addActionListener(e -> {
                int count = ctx.service.loadSamples();
                ctx.toaster.success(count + " sample tickets added");
            });
            buttons.add(add);
            buttons.add(sample);
        }
        p.add(buttons);
        return p;
    }
}
