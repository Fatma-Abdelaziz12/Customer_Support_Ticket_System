package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import com.mycompany.customer_support_ticket_system.TicketService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/** The welcome screen: greeting, key numbers, next ticket, queue overview and recent activity. */
class DashboardView extends JPanel implements View {
    private final AppContext ctx;
    private final JLabel heroSummary = new JLabel(" ");
    private final StatCard waiting = new StatCard("Waiting", Icons.Kind.TICKETS, Theme.PRIMARY, Theme.PRIMARY_SOFT);
    private final StatCard urgent = new StatCard("Urgent", Icons.Kind.BOLT, Theme.DANGER, Theme.DANGER_SOFT);
    private final StatCard regular = new StatCard("Regular", Icons.Kind.CLOCK, Theme.BLUE, Theme.BLUE_SOFT);
    private final StatCard served = new StatCard("Served", Icons.Kind.CHECK, Theme.SUCCESS, Theme.SUCCESS_SOFT);
    private final JPanel nextBody = new JPanel(new BorderLayout());
    private final JPanel urgentRows = column();
    private final JPanel regularRows = column();
    private final JLabel urgentTitle = sectionTitle("Urgent queue");
    private final JLabel regularTitle = sectionTitle("Regular queue");
    private final ActivityList activity = new ActivityList();

    DashboardView(AppContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setName("dashboardView");
        setLayout(new BorderLayout());

        JPanel page = new VerticalList();

        page.add(hero());
        page.add(Box.createVerticalStrut(18));

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        waiting.setName2("statWaiting");
        urgent.setName2("statUrgent");
        regular.setName2("statRegular");
        served.setName2("statServed");
        stats.add(waiting);
        stats.add(urgent);
        stats.add(regular);
        stats.add(served);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        page.add(stats);
        page.add(Box.createVerticalStrut(18));

        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;

        JPanel leftCol = new JPanel(new BorderLayout(0, 18));
        leftCol.setOpaque(false);
        leftCol.add(nextCard(), BorderLayout.NORTH);
        leftCol.add(overviewCard(), BorderLayout.CENTER);
        gc.gridx = 0;
        gc.weightx = 0.62;
        gc.insets = new java.awt.Insets(0, 0, 0, 18);
        lower.add(leftCol, gc);

        gc.gridx = 1;
        gc.weightx = 0.38;
        gc.insets = new java.awt.Insets(0, 0, 0, 0);
        lower.add(activityCard(), gc);
        page.add(lower);

        JScrollPane sp = new JScrollPane(page, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    // ------------------------------------------------------------------ sections

    private JComponent hero() {
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.quality(g2);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.VIOLET));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.setColor(new Color(255, 255, 255, 28));
                g2.fillOval(getWidth() - 250, -90, 300, 300);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 400, 60, 220, 220);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(26, 30, 26, 30));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 176));
        hero.setPreferredSize(new Dimension(600, 176));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Welcome to SupportDesk");
        title.setFont(Theme.font(Font.BOLD, 27f));
        title.setForeground(Color.WHITE);
        heroSummary.setFont(Theme.font(Font.PLAIN, 14.5f));
        heroSummary.setForeground(new Color(224, 231, 255));
        heroSummary.setName("heroSummary");
        text.add(title);
        text.add(Box.createVerticalStrut(6));
        text.add(heroSummary);
        text.add(Box.createVerticalStrut(18));

        ModernButton add = new ModernButton("New ticket", ModernButton.Style.LIGHT).icon(Icons.Kind.ADD);
        add.setName("heroNew");
        add.addActionListener(e -> ctx.navigator.showView(AppContext.ADD));
        ModernButton serve = new ModernButton("Serve next", ModernButton.Style.GLASS).icon(Icons.Kind.ARROW);
        serve.setName("heroServe");
        serve.addActionListener(e -> serveNext());
        text.add(Rows.left(10, add, serve));
        hero.add(text, BorderLayout.CENTER);
        return hero;
    }

    private JComponent nextCard() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 24, 22, 24));
        card.add(sectionTitle("Next up"), BorderLayout.NORTH);
        nextBody.setOpaque(false);
        nextBody.setName("nextBody");
        card.add(nextBody, BorderLayout.CENTER);
        return card;
    }

    private JComponent overviewCard() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 24, 22, 24));
        card.add(sectionTitle("Queue overview"), BorderLayout.NORTH);
        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);
        JPanel u = new JPanel(new BorderLayout(0, 8));
        u.setOpaque(false);
        u.add(urgentTitle, BorderLayout.NORTH);
        u.add(urgentRows, BorderLayout.CENTER);
        JPanel r = new JPanel(new BorderLayout(0, 8));
        r.setOpaque(false);
        r.add(regularTitle, BorderLayout.NORTH);
        r.add(regularRows, BorderLayout.CENTER);
        cols.add(u);
        cols.add(r);
        card.add(cols, BorderLayout.CENTER);
        return card;
    }

    private JComponent activityCard() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 24, 22, 24));
        card.add(sectionTitle("Recent activity"), BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(activity, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------------ refresh

    @Override
    public void refresh() {
        TicketService s = ctx.service;
        int w = s.waitingCount();
        int u = s.urgentCount();
        waiting.set(w, w == 1 ? "ticket in line" : "tickets in line");
        urgent.set(u, "served first");
        regular.set(s.regularCount(), "first come, first served");
        served.set(s.servedCount(), s.cancelledCount() + " cancelled");

        if (s.createdCount() == 0) {
            heroSummary.setText("Your desk is empty. Add a ticket or load a few samples to get started.");
        } else if (w == 0) {
            heroSummary.setText("All caught up - no tickets are waiting.");
        } else {
            heroSummary.setText("You have " + w + " ticket" + (w == 1 ? "" : "s") + " waiting, "
                    + u + " of them urgent.");
        }

        buildNext();
        fillRows(urgentRows, s.urgentTickets(), "No urgent tickets");
        fillRows(regularRows, s.regularTickets(), "No regular tickets");
        urgentTitle.setText("Urgent queue  (" + u + ")");
        regularTitle.setText("Regular queue  (" + s.regularCount() + ")");
        activity.update(s.activityNewestFirst(), 9);
    }

    private void buildNext() {
        nextBody.removeAll();
        Ticket t = ctx.service.peekNext();
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        if (t == null) {
            boolean fresh = ctx.service.createdCount() == 0;
            p.setBorder(new EmptyBorder(8, 0, 4, 0));
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            txt.add(plain(fresh ? "No tickets yet" : "All caught up", 18f, Font.BOLD, Theme.TEXT));
            txt.add(Box.createVerticalStrut(3));
            txt.add(plain(fresh ? "Create your first ticket to see the queue in action."
                    : "Nothing is waiting right now.", 13.5f, Font.PLAIN, Theme.MUTED));
            p.add(Rows.left(16, new TicketDetailsPanel.IconBox(fresh ? Icons.Kind.INBOX : Icons.Kind.CHECK), txt));
            p.add(Box.createVerticalStrut(16));
            ModernButton add = new ModernButton("New ticket", ModernButton.Style.PRIMARY).icon(Icons.Kind.ADD);
            add.setName("dashAdd");
            add.addActionListener(e -> ctx.navigator.showView(AppContext.ADD));
            if (fresh) {
                ModernButton sample = new ModernButton("Load sample tickets", ModernButton.Style.SECONDARY);
                sample.setName("dashSamples");
                sample.addActionListener(e -> ctx.toaster.success(ctx.service.loadSamples() + " sample tickets added"));
                p.add(Rows.left(10, add, sample));
            } else {
                p.add(Rows.left(10, add));
            }
        } else {
            Priority pr = t.getPriority();
            JLabel title = plain("#" + t.getId() + "  " + t.getCustomerName(), 22f, Font.BOLD, Theme.TEXT);
            title.setName("nextTitle");
            p.add(Rows.left(10, title, new PillLabel(Theme.label(pr), Theme.accent(pr), Theme.soft(pr)),
                    new PillLabel(Theme.queueName(pr), Theme.MUTED, new Color(0xF3F4F6))));
            p.add(Box.createVerticalStrut(6));
            JLabel desc = new JLabel("<html><body style='width:480px'>" + Theme.html(t.getDescription()) + "</body></html>");
            desc.setFont(Theme.font(Font.PLAIN, 14.5f));
            desc.setForeground(Theme.MUTED);
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(desc);
            p.add(Box.createVerticalStrut(8));
            JLabel meta = plain("Arrived " + t.getArrivalTime() + "   |   waiting "
                    + TicketService.formatDuration(TicketService.secondsSince(t.getArrivalInstant())),
                    12.5f, Font.PLAIN, Theme.SUBTLE);
            p.add(meta);
            p.add(Box.createVerticalStrut(16));
            ModernButton serve = new ModernButton("Serve now", ModernButton.Style.PRIMARY).icon(Icons.Kind.ARROW);
            serve.setName("dashServe");
            serve.addActionListener(e -> serveNext());
            ModernButton view = new ModernButton("View details", ModernButton.Style.SECONDARY);
            view.setName("dashDetails");
            view.addActionListener(e -> ctx.navigator.showTicket(t.getId()));
            p.add(Rows.left(10, serve, view));
        }
        nextBody.add(p, BorderLayout.NORTH);
        nextBody.revalidate();
        nextBody.repaint();
    }

    private void fillRows(JPanel target, Ticket[] tickets, String emptyText) {
        target.removeAll();
        if (tickets.length == 0) {
            JLabel none = plain(emptyText, 13f, Font.PLAIN, Theme.SUBTLE);
            none.setBorder(new EmptyBorder(6, 0, 0, 0));
            target.add(none);
        }
        int shown = Math.min(4, tickets.length);
        for (int i = 0; i < shown; i++) {
            target.add(miniRow(tickets[i]));
        }
        if (tickets.length > shown) {
            JLabel more = plain("+ " + (tickets.length - shown) + " more", 12.5f, Font.BOLD, Theme.PRIMARY);
            more.setBorder(new EmptyBorder(6, 0, 0, 0));
            more.setAlignmentX(Component.LEFT_ALIGNMENT);
            target.add(more);
        }
        target.revalidate();
        target.repaint();
    }

    private JComponent miniRow(Ticket t) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel name = plain("#" + t.getId() + "  " + t.getCustomerName(), 13.5f, Font.PLAIN, Theme.TEXT);
        row.add(name, BorderLayout.CENTER);
        Priority p = t.getPriority();
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pill.setOpaque(false);
        pill.add(new PillLabel(Theme.label(p), Theme.accent(p), Theme.soft(p)));
        row.add(pill, BorderLayout.EAST);
        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { ctx.navigator.showTicket(t.getId()); }
        };
        row.addMouseListener(click);
        name.addMouseListener(click);
        return row;
    }

    private void serveNext() {
        Ticket t = ctx.service.serveNext();
        if (t == null) {
            ctx.toaster.info("No tickets are waiting.");
        } else {
            ctx.toaster.success("Now serving #" + t.getId() + " - " + t.getCustomerName());
        }
    }

    // ------------------------------------------------------------------ helpers

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 15.5f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private static JLabel plain(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
