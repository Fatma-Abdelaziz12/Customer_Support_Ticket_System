package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/** A panel with a rounded, filled background and an optional 1px outline. */
class RoundedPanel extends JPanel {
    private int arc;
    private Color fill;
    private Color line;

    RoundedPanel(int arc, Color fill, Color line) {
        this.arc = arc;
        this.fill = fill;
        this.line = line;
        setOpaque(false);
    }

    void setFill(Color c) { fill = c; repaint(); }
    void setLine(Color c) { line = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
