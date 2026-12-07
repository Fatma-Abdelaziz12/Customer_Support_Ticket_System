package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Rounded single-line text input with placeholder text and an "invalid" state. */
class ModernTextField extends JTextField {
    private String placeholder = "";
    private boolean invalid;
    private Icons.Kind leading;

    ModernTextField() {
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setFont(Theme.font(Font.PLAIN, 14f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(new Color(0xC7D2FE));
    }

    void setPlaceholder(String p) { placeholder = p; repaint(); }
    void setInvalid(boolean v) { invalid = v; repaint(); }

    /** Shows an icon (e.g. a magnifier) inside the left edge of the field. */
    void setLeadingIcon(Icons.Kind kind) {
        leading = kind;
        setBorder(new EmptyBorder(10, kind == null ? 14 : 42, 10, 14));
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 42));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(invalid ? Theme.DANGER : hasFocus() ? Theme.PRIMARY : Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (hasFocus()) {
            g2.setColor(Theme.alpha(invalid ? Theme.DANGER : Theme.PRIMARY, 40));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 11, 11);
        }
        if (leading != null) {
            Icons.draw(leading, g2, 14, (getHeight() - 18) / 2, 18, Theme.SUBTLE);
        }
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D p = (Graphics2D) g.create();
            Theme.quality(p);
            p.setColor(Theme.SUBTLE);
            p.setFont(getFont());
            FontMetrics fm = p.getFontMetrics();
            p.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            p.dispose();
        }
    }
}
