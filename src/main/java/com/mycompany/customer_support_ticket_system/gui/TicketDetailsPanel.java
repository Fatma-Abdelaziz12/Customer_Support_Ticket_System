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
import java.awt.Graphics;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Right-hand panel of the Tickets screen: full details and actions for the selected ticket. */
class TicketDetailsPanel extends RoundedPanel {
    private final AppContext ctx;
    private final JPanel holder = new VerticalList(new BorderLayout());
    private final Timer liveTimer;
    private JLabel liveWait;
    private Ticket liveTicket;
    private Integer shownId;

    TicketDetailsPanel(AppContext ctx) {
        super(18, Color.WHITE, Theme.BORDER);
        this.ctx = ctx;
        setName("detailsPanel");
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(370, 400));
        holder.setOpaque(false);
        JScrollPane sp = new JScrollPane(holder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        liveTimer = new Timer(1000, e -> {
            if (liveWait != null && liveTicket != null) {
                liveWait.setText(TicketService.formatDuration(TicketService.secondsSince(liveTicket.getArrivalTime())));
            }
        });
        liveTimer.start();
        showEmpty();
    }

    Integer shownTicketId() { return shownId; }

    /** Shows the empty "select a ticket" state. */
    final void showEmpty() {
        shownId = null;
        liveWait = null;
        liveTicket = null;
        holder.removeAll();
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(90, 30, 30, 30));
        p.add(centered(new IconBox(Icons.Kind.TICKETS)));
        p.add(Box.createVerticalStrut(16));
        p.add(centered(label("Ticket details", Font.BOLD, 17f, Theme.TEXT)));
        p.add(Box.createVerticalStrut(6));
        p.add(centered(label("Select a ticket from the list", Font.PLAIN, 13f, Theme.MUTED)));
        p.add(centered(label("to see everything about it.", Font.PLAIN, 13f, Theme.MUTED)));
        holder.add(p, BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    /** Shows a waiting ticket together with the actions that can be applied to it. */
    void showWaiting(Ticket t) {
        shownId = t.getId();
        liveTicket = t;
        int position = ctx.service.positionOf(t.getId());
        int total = ctx.service.waitingCount();
        Priority p = t.getPriority();

        JPanel c = column();
        BoardingPass pass = boardingPass(t, p, position == 1
                ? new PillLabel("Next to be served", Theme.SUCCESS, Theme.SUCCESS_SOFT) : null, false);
        liveWait = BoardingPass.value(TicketService.formatDuration(TicketService.secondsSince(t.getArrivalTime())));
        liveWait.setName("detailsWait");
        pass.addStub(BoardingPass.grid(3,
                BoardingPass.field("Queue", BoardingPass.value(p.isUrgent() ? "Urgent" : "Regular")),
                BoardingPass.field("Position", BoardingPass.value("#" + position + " of " + total)),
                BoardingPass.field("Waiting", liveWait)));
        if (position > 1) {
            pass.addStub(note((position - 1) + (position == 2 ? " ticket" : " tickets") + " ahead in line"));
        }
        c.add(pass.finish());
        c.add(Box.createVerticalStrut(8));
        c.add(divider());

        // --- update priority
        c.add(label("Change priority", Font.BOLD, 13f, Theme.TEXT, true));
        c.add(Box.createVerticalStrut(8));
        Priority[] levels = Priority.values();
        ModernComboBox<Priority> combo = new ModernComboBox<>(levels);
        combo.setName("detailsPriorityCombo");
        combo.setSelectedItem(p);
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(javax.swing.JList<?> list, Object v, int i,
                    boolean sel, boolean foc) {
                super.getListCellRendererComponent(list, v, i, false, false);
                Priority pr = (Priority) v;
                setText(Theme.label(pr) + (pr.isUrgent() ? "  (urgent)" : "  (regular)"));
                setBorder(new EmptyBorder(8, 12, 8, 12));
                setFont(Theme.font(Font.PLAIN, 13.5f));
                setForeground(Theme.TEXT);
                setOpaque(i >= 0 && sel);
                setBackground(Theme.PRIMARY_SOFT);
                return this;
            }
        });
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        c.add(combo);
        c.add(Box.createVerticalStrut(6));
        JLabel hint = label(" ", Font.PLAIN, 12f, Theme.MUTED, true);
        c.add(hint);
        c.add(Box.createVerticalStrut(8));
        ModernButton apply = new ModernButton("Update priority", ModernButton.Style.PRIMARY).icon(Icons.Kind.BOLT);
        apply.setName("detailsApply");
        apply.setAlignmentX(Component.LEFT_ALIGNMENT);
        apply.setEnabled(false);
        c.add(apply);
        combo.addActionListener(e -> {
            Priority chosen = (Priority) combo.getSelectedItem();
            apply.setEnabled(chosen != p);
            hint.setText(chosen == p ? " " : chosen.isUrgent()
                    ? "Moves to the urgent queue, ordered by priority then arrival."
                    : "Moves to the back of the regular queue.");
        });
        apply.addActionListener(e -> {
            Priority chosen = (Priority) combo.getSelectedItem();
            try {
                Priority before = t.getPriority();
                ctx.service.reprioritize(t.getId(), chosen);
                ctx.toaster.success("Ticket #" + t.getId() + ": " + Theme.label(before) + " to "
                        + Theme.label(chosen) + " (" + Theme.queueName(chosen).toLowerCase() + ")");
            } catch (IllegalArgumentException ex) {
                ctx.toaster.error(ex.getMessage());
            }
        });

        // --- cancel
        c.add(Box.createVerticalStrut(14));
        ModernButton cancel = new ModernButton("Cancel this ticket", ModernButton.Style.SECONDARY).icon(Icons.Kind.TRASH);
        cancel.setName("detailsCancel");
        cancel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancel.addActionListener(e -> {
            boolean yes = ConfirmDialog.ask(this, "Cancel ticket #" + t.getId() + "?",
                    "This removes the ticket from the queue. " + t.getCustomerName()
                    + "'s request will no longer be served.", "Cancel ticket", true);
            if (yes) {
                try {
                    ctx.service.cancel(t.getId());
                    ctx.toaster.success("Ticket #" + t.getId() + " cancelled");
                } catch (IllegalArgumentException ex) {
                    ctx.toaster.error(ex.getMessage());
                }
            }
        });
        c.add(cancel);
        setContent(c);
    }

    /** Shows a ticket that has already been served (read-only). */
    void showServed(ServedRecord r) {
        Ticket t = r.getTicket();
        shownId = t.getId();
        liveWait = null;
        liveTicket = null;
        JPanel c = column();
        BoardingPass pass = boardingPass(t, t.getPriority(),
                new PillLabel("Served", Theme.SUCCESS, Theme.SUCCESS_SOFT), true);
        pass.addStub(BoardingPass.grid(3,
                BoardingPass.field("Arrived", BoardingPass.value(t.getArrivalTime().toString())),
                BoardingPass.field("Served", BoardingPass.value(r.getServedAt().toString())),
                BoardingPass.field("Waited", BoardingPass.value(TicketService.formatDuration(r.getWaitedSeconds())))));
        c.add(pass.finish());
        setContent(c);
    }

    /** Builds the boarding pass body: passenger, priority, flight details, issue and arrival. */
    private BoardingPass boardingPass(Ticket t, Priority p, JComponent status, boolean served) {
        String code = "SD-" + String.format("%05d", t.getId())
                + (t.getBookingRef().isEmpty() ? "" : "   " + t.getBookingRef().toUpperCase());
        BoardingPass pass = new BoardingPass(t.getId(), code);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel name = new JLabel(t.getCustomerName());
        name.setFont(Theme.font(Font.BOLD, 17f));
        name.setForeground(Theme.TEXT);
        top.add(BoardingPass.field("Name of passenger", name), BorderLayout.CENTER);
        JPanel pills = new JPanel();
        pills.setOpaque(false);
        pills.setLayout(new BoxLayout(pills, BoxLayout.Y_AXIS));
        PillLabel pl = new PillLabel(Theme.label(p), Theme.accent(p), Theme.soft(p));
        pl.setName("detailsPriorityPill");
        pl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        pills.add(pl);
        if (status != null) {
            status.setAlignmentX(Component.RIGHT_ALIGNMENT);
            pills.add(Box.createVerticalStrut(4));
            pills.add(status);
        }
        top.add(pills, BorderLayout.EAST);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, top.getPreferredSize().height));
        pass.addBody(top);

        if (t.hasFlight()) {
            pass.addBody(BoardingPass.grid(2,
                    BoardingPass.field("Flight", BoardingPass.value(dash(t.getFlightNumber()))),
                    BoardingPass.field("To", BoardingPass.value(dash(t.getDestination()))),
                    BoardingPass.field("Date", BoardingPass.value(t.getTravelDate() == null ? "-" : t.getTravelDate().toString())),
                    BoardingPass.field("Booking ref", BoardingPass.value(dash(t.getBookingRef())))));
        }
        JLabel issue = new JLabel("<html><body style='width:215px'>" + Theme.html(t.getDescription()) + "</body></html>");
        issue.setFont(Theme.font(Font.PLAIN, 13.5f));
        issue.setForeground(Theme.TEXT);
        pass.addBody(BoardingPass.field("Issue", issue));
        if (!served) {
            pass.addBody(BoardingPass.field("Arrived at", BoardingPass.value(t.getArrivalTime().toString())));
        }
        return pass;
    }

    private static String dash(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private JLabel note(String text) {
        JLabel l = label(text, Font.PLAIN, 12f, Theme.MUTED, true);
        return l;
    }

    // ------------------------------------------------------------------ building blocks

    private void setContent(JPanel c) {
        holder.removeAll();
        holder.add(c, BorderLayout.NORTH);
        holder.revalidate();
        holder.repaint();
    }

    private JPanel column() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(new EmptyBorder(20, 24, 20, 24));
        return c;
    }

    private JComponent header(Ticket t, Priority p) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = label("Ticket #" + t.getId(), Font.BOLD, 21f, Theme.TEXT);
        row.add(title, BorderLayout.WEST);
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        pill.setOpaque(false);
        PillLabel pl = new PillLabel(Theme.label(p), Theme.accent(p), Theme.soft(p));
        pl.setName("detailsPriorityPill");
        pill.add(pl);
        row.add(pill, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return row;
    }

    private JPanel field(String caption, JComponent value) {
        JPanel f = new JPanel();
        f.setOpaque(false);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(new EmptyBorder(0, 0, 9, 0));
        JLabel cap = label(caption.toUpperCase(), Font.BOLD, 10.5f, Theme.SUBTLE, true);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.add(cap);
        f.add(Box.createVerticalStrut(3));
        f.add(value);
        return f;
    }

    private JLabel value(String text) {
        return label(text, Font.PLAIN, 14.5f, Theme.TEXT, true);
    }

    private JLabel wrapped(String text) {
        JLabel l = new JLabel("<html><body style='width:290px'>" + Theme.html(text) + "</body></html>");
        l.setFont(Theme.font(Font.PLAIN, 14.5f));
        l.setForeground(Theme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent divider() {
        JPanel d = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDER);
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        d.setOpaque(false);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        d.setPreferredSize(new Dimension(10, 18));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        return d;
    }

    private static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel label(String text, int style, float size, Color color, boolean left) {
        JLabel l = label(text, style, size, color);
        if (left) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return l;
    }

    private static JComponent centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    /** Round icon used in empty states. */
    static final class IconBox extends JComponent {
        private final Icons.Kind kind;

        IconBox(Icons.Kind kind) {
            this.kind = kind;
            setPreferredSize(new Dimension(64, 64));
            setMaximumSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            Theme.quality(g2);
            if (kind == Icons.Kind.TICKETS) {
                TicketArt.paintTicket(g2, 2, 12, 60, 40);
            } else {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillOval(0, 0, 64, 64);
                Icons.draw(kind, g2, 18, 18, 28, Theme.PRIMARY);
            }
            g2.dispose();
        }
    }
}
