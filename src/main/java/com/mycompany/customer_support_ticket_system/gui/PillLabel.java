package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/** A small rounded badge such as "Critical" or "Urgent queue". */
class PillLabel extends JComponent {
    private String text;
    private Color fg;
    private Color bg;

    PillLabel(String text, Color fg, Color bg) {
        this.text = text;
        this.fg = fg;
        this.bg = bg;
        setFont(Theme.font(java.awt.Font.BOLD, 11.5f));
        setOpaque(false);
    }

    void set(String text, Color fg, Color bg) {
        this.text = text;
        this.fg = fg;
        this.bg = bg;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 20, 22);
    }

    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.setColor(fg);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
