package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import com.mycompany.customer_support_ticket_system.TicketService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/** Statistics screen: totals, distribution charts, timing figures and the full activity log. */
class StatisticsView extends JPanel implements View {
    private final AppContext ctx;
    private final StatCard created = new StatCard("Tickets created", Icons.Kind.ADD, Theme.PRIMARY, Theme.PRIMARY_SOFT);
    private final StatCard served = new StatCard("Tickets served", Icons.Kind.CHECK, Theme.SUCCESS, Theme.SUCCESS_SOFT);
    private final StatCard cancelled = new StatCard("Tickets cancelled", Icons.Kind.TRASH, Theme.DANGER, Theme.DANGER_SOFT);
    private final StatCard updated = new StatCard("Priority changes", Icons.Kind.BOLT, Theme.ORANGE, Theme.ORANGE_SOFT);
    private final Charts.BarChart bars = new Charts.BarChart();
    private final Charts.Donut donut = new Charts.Donut();
    private final JLabel avgWaiting = metric();
    private final JLabel longest = metric();
    private final JLabel avgServed = metric();
    private final JLabel nextUp = metric();
    private final JLabel legend = new JLabel(" ");
    private final ActivityList log = new ActivityList();

    StatisticsView(AppContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setName("statsView");
        setLayout(new BorderLayout());

        JPanel page = new VerticalList();

        JPanel top = new JPanel(new GridLayout(1, 4, 16, 0));
        top.setOpaque(false);
        created.setName2("statCreated");
        served.setName2("statsServed");
        cancelled.setName2("statCancelled");
        updated.setName2("statUpdated");
        top.add(created);
        top.add(served);
        top.add(cancelled);
        top.add(updated);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        page.add(top);
        page.add(Box.createVerticalStrut(18));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;

        // left column: distribution + timing
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(distributionCard());
        left.add(Box.createVerticalStrut(18));
        left.add(timingCard());
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 0.58;
        gc.insets = new java.awt.Insets(0, 0, 0, 18);
        grid.add(left, gc);

        gc.gridx = 1;
        gc.weightx = 0.42;
        gc.insets = new java.awt.Insets(0, 0, 0, 0);
        grid.add(logCard(), gc);
        page.add(grid);

        JScrollPane sp = new JScrollPane(page, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    private RoundedPanel card(String title) {
        RoundedPanel c = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        c.setLayout(new BorderLayout(0, 14));
        c.setBorder(new EmptyBorder(20, 24, 22, 24));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 15.5f));
        t.setForeground(Theme.TEXT);
        c.add(t, BorderLayout.NORTH);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JComponent2 distributionCard() {
        RoundedPanel c = card("Waiting tickets");
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        JPanel barsWrap = new JPanel(new BorderLayout());
        barsWrap.setOpaque(false);
        barsWrap.add(bars, BorderLayout.CENTER);
        JPanel donutWrap = new JPanel(new BorderLayout(0, 6));
        donutWrap.setOpaque(false);
        donutWrap.add(donut, BorderLayout.CENTER);
        legend.setFont(Theme.font(Font.PLAIN, 12.5f));
        legend.setForeground(Theme.MUTED);
        legend.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        donutWrap.add(legend, BorderLayout.SOUTH);
        body.add(barsWrap, BorderLayout.CENTER);
        body.add(donutWrap, BorderLayout.EAST);
        c.add(body, BorderLayout.CENTER);
        return new JComponent2(c);
    }

    private JComponent2 timingCard() {
        RoundedPanel c = card("Timing");
        JPanel g = new JPanel(new GridLayout(2, 2, 18, 16));
        g.setOpaque(false);
        g.add(metricBlock("Average wait (waiting now)", avgWaiting));
        g.add(metricBlock("Longest wait", longest));
        g.add(metricBlock("Average wait before served", avgServed));
        g.add(metricBlock("Next to be served", nextUp));
        c.add(g, BorderLayout.CENTER);
        return new JComponent2(c);
    }

    private JComponent logCard() {
        RoundedPanel c = card("Activity log");
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(log, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(holder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        c.add(sp, BorderLayout.CENTER);
        c.setPreferredSize(new Dimension(380, 420));
        return c;
    }

    private JPanel metricBlock(String caption, JLabel value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel c = new JLabel(caption);
        c.setFont(Theme.font(Font.PLAIN, 12.5f));
        c.setForeground(Theme.MUTED);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
        p.add(Box.createVerticalStrut(4));
        p.add(value);
        return p;
    }

    private static JLabel metric() {
        JLabel l = new JLabel("-");
        l.setFont(Theme.font(Font.BOLD, 21f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    @Override
    public void refresh() {
        TicketService s = ctx.service;
        created.set(s.createdCount(), "since the desk opened");
        served.set(s.servedCount(), "handled so far");
        cancelled.set(s.cancelledCount(), "withdrawn by customers");
        updated.set(s.reprioritizedCount(), "tickets re-prioritized");

        Priority[] ps = Priority.values();
        String[] labels = new String[ps.length];
        int[] counts = new int[ps.length];
        Color[] colors = new Color[ps.length];
        for (int i = 0; i < ps.length; i++) {
            labels[i] = Theme.label(ps[i]);
            counts[i] = s.waitingCount(ps[i]);
            colors[i] = Theme.accent(ps[i]);
        }
        bars.set(labels, counts, colors);
        donut.set(new int[] {s.urgentCount(), s.regularCount()}, new Color[] {Theme.DANGER, Theme.BLUE},
                String.valueOf(s.waitingCount()), "waiting");
        legend.setText("Urgent " + s.urgentCount() + "   |   Regular " + s.regularCount());

        avgWaiting.setText(s.waitingCount() == 0 ? "-" : TicketService.formatDuration(s.averageWaitingSeconds()));
        Ticket oldest = s.oldestWaiting();
        longest.setText(oldest == null ? "-" : TicketService.formatDuration(
                TicketService.secondsSince(oldest.getArrivalInstant())) + "  (#" + oldest.getId() + ")");
        avgServed.setText(s.servedCount() == 0 ? "-" : TicketService.formatDuration(s.averageServedWaitSeconds()));
        Ticket next = s.peekNext();
        nextUp.setText(next == null ? "-" : "#" + next.getId() + "  " + next.getCustomerName());
        log.update(s.activityNewestFirst(), 60);
    }

    /** Tiny wrapper so the two cards can be added to a BoxLayout with full width. */
    private static final class JComponent2 extends JPanel {
        JComponent2(RoundedPanel inner) {
            super(new BorderLayout());
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            add(inner, BorderLayout.CENTER);
        }
    }
}
