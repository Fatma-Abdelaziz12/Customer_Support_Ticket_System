package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** One ticket shown as a card in the Tickets list. */
class TicketCard extends RoundedPanel {
    private final Ticket ticket;

    /**
     * @param position 1-based place in the serving order, or 0 for a served ticket (shows a tick)
     * @param served   true if the ticket has already been served
     */
    TicketCard(Ticket t, int position, boolean served, String rightTop, String rightBottom,
            boolean selected, Runnable onClick) {
        super(16, selected ? Theme.PRIMARY_SOFT : Color.WHITE, selected ? Theme.PRIMARY : Theme.BORDER);
        this.ticket = t;
        setName("card-" + t.getId());
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(14, 22, 14, 18));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(300, 84));
        setMinimumSize(new Dimension(100, 84));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Priority p = t.getPriority();
        add(new Badge(served ? 0 : position, p, served), BorderLayout.WEST);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 3));
        center.setOpaque(false);
        JLabel title = new JLabel("#" + t.getId() + "  " + t.getCustomerName());
        title.setFont(Theme.font(Font.BOLD, 15f));
        title.setForeground(Theme.TEXT);
        PillLabel levelPill = new PillLabel(Theme.label(p), Theme.accent(p), Theme.soft(p));
        PillLabel statePill = served
                ? new PillLabel("Served", Theme.SUCCESS, Theme.SUCCESS_SOFT)
                : new PillLabel(Theme.queueName(p), Theme.MUTED, new Color(0xF3F4F6));
        JPanel row1 = Rows.left(8, title, levelPill, statePill);
        JLabel desc = new JLabel(t.hasFlight()
                ? t.route() + "  |  " + t.getDescription()
                : t.getDescription());
        desc.setFont(Theme.font(Font.PLAIN, 13f));
        desc.setForeground(Theme.MUTED);
        JPanel descWrap = new JPanel(new BorderLayout());
        descWrap.setOpaque(false);
        descWrap.setBorder(new EmptyBorder(0, 0, 0, 0));
        descWrap.add(desc, BorderLayout.CENTER);
        center.add(row1);
        center.add(descWrap);
        add(center, BorderLayout.CENTER);

        JPanel east = new JPanel(new GridLayout(2, 1, 0, 3));
        east.setOpaque(false);
        JLabel top = new JLabel(rightTop, SwingConstants.RIGHT);
        top.setFont(Theme.font(Font.PLAIN, 12f));
        top.setForeground(Theme.MUTED);
        JLabel bottom = new JLabel(rightBottom, SwingConstants.RIGHT);
        bottom.setFont(Theme.font(Font.BOLD, 12f));
        bottom.setForeground(Theme.TEXT);
        east.add(top);
        east.add(bottom);
        add(east, BorderLayout.EAST);

        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
        };
        addClick(this, click);
    }

    int ticketId() { return ticket.getId(); }

    private static void addClick(Container c, MouseAdapter l) {
        c.addMouseListener(l);
        for (Component child : c.getComponents()) {
            if (child instanceof Container) {
                addClick((Container) child, l);
            } else {
                child.addMouseListener(l);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // coloured accent bar on the left edge, clipped to the card's rounded corners
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        Shape clip = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setClip(clip);
        g2.setColor(Theme.accent(ticket.getPriority()));
        g2.fillRect(0, 0, 6, getHeight());
        g2.dispose();
    }

    /** Circle showing the place in the serving order (or a tick for served tickets). */
    private static final class Badge extends JComponent {
        private final int number;
        private final Priority priority;
        private final boolean served;

        Badge(int number, Priority priority, boolean served) {
            this.number = number;
            this.priority = priority;
            this.served = served;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(40, 40); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            int y = (getHeight() - 40) / 2;
            g2.setColor(served ? Theme.SUCCESS_SOFT : Theme.soft(priority));
            g2.fillOval(0, y, 40, 40);
            if (served) {
                Icons.draw(Icons.Kind.CHECK, g2, 10, y + 10, 20, Theme.SUCCESS);
            } else {
                g2.setColor(Theme.accent(priority));
                g2.setFont(Theme.font(Font.BOLD, 15f));
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(number);
                g2.drawString(s, (40 - fm.stringWidth(s)) / 2, y + (40 - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }
}
