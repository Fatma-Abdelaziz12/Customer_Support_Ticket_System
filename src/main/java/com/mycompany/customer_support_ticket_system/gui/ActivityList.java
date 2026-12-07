package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.TicketService.ActivityEntry;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** A list of recent activity entries (coloured dot, message, time). */
class ActivityList extends JPanel {

    ActivityList() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    void update(ActivityEntry[] entries, int max) {
        removeAll();
        if (entries.length == 0) {
            JLabel none = new JLabel("No activity yet");
            none.setFont(Theme.font(Font.PLAIN, 13f));
            none.setForeground(Theme.SUBTLE);
            add(none);
        }
        int shown = Math.min(max, entries.length);
        for (int i = 0; i < shown; i++) {
            add(row(entries[i]));
        }
        revalidate();
        repaint();
    }

    private JComponent row(ActivityEntry e) {
        Color c = color(e);
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(7, 0, 7, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JComponent dot = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(10, 20); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.quality(g2);
                g2.setColor(c);
                g2.fillOval(0, 6, 9, 9);
                g2.dispose();
            }
        };
        JLabel msg = new JLabel(e.getMessage());
        msg.setFont(Theme.font(Font.PLAIN, 13f));
        msg.setForeground(Theme.TEXT);
        JLabel time = new JLabel(e.getTime().toString());
        time.setFont(Theme.font(Font.PLAIN, 12f));
        time.setForeground(Theme.SUBTLE);
        row.add(dot, BorderLayout.WEST);
        row.add(msg, BorderLayout.CENTER);
        row.add(time, BorderLayout.EAST);
        return row;
    }

    private static Color color(ActivityEntry e) {
        switch (e.getType()) {
            case CREATED: return Theme.PRIMARY;
            case SERVED: return Theme.SUCCESS;
            case UPDATED: return Theme.ORANGE;
            case CANCELLED: return Theme.DANGER;
            default: return Theme.SUBTLE;
        }
    }

    static JComponent spacer(int h) {
        return (JComponent) Box.createVerticalStrut(h);
    }
}
