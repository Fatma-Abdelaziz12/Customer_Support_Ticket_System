package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** A flat, rounded, custom-painted button with several visual styles. */
class ModernButton extends JButton {

    enum Style { PRIMARY, SECONDARY, DANGER, SUCCESS, LIGHT, GLASS, NAV, CHIP }

    private final Style style;
    private boolean hover;
    private boolean pressed;
    private boolean active;
    private int radius = 12;

    ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.BOLD, 13f));
        setIconTextGap(9);
        int v = style == Style.NAV ? 11 : style == Style.CHIP ? 6 : 10;
        int h = style == Style.NAV ? 16 : style == Style.CHIP ? 14 : 18;
        setBorder(new EmptyBorder(v, h, v, h));
        if (style == Style.NAV) {
            setHorizontalAlignment(SwingConstants.LEFT);
        }
        if (style == Style.CHIP) {
            radius = 20;
        }
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    /** Adds an icon that is drawn in the button's current text colour. */
    ModernButton icon(Icons.Kind kind) {
        setIcon(new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Icons.draw(kind, (Graphics2D) g, x, y, 18, currentFg());
            }
            @Override public int getIconWidth() { return 18; }
            @Override public int getIconHeight() { return 18; }
        });
        return this;
    }

    void setActive(boolean a) {
        active = a;
        repaint();
    }

    boolean isActive() { return active; }

    private Color currentBg() {
        if (!isEnabled()) {
            return style == Style.NAV || style == Style.CHIP ? null : new Color(0xE5E7EB);
        }
        switch (style) {
            case PRIMARY: return pressed || hover ? Theme.PRIMARY_HOVER : Theme.PRIMARY;
            case DANGER: return pressed || hover ? new Color(0xB91C1C) : Theme.DANGER;
            case SUCCESS: return pressed || hover ? new Color(0x15803D) : Theme.SUCCESS;
            case SECONDARY: return hover ? new Color(0xF3F4F6) : Color.WHITE;
            case LIGHT: return hover ? new Color(0xEEF2FF) : Color.WHITE;
            case GLASS: return new Color(255, 255, 255, hover ? 70 : 45);
            case NAV: return active ? Theme.PRIMARY : hover ? Theme.SIDEBAR_HOVER : null;
            case CHIP: return active ? Theme.PRIMARY : hover ? new Color(0xF3F4F6) : Color.WHITE;
            default: return null;
        }
    }

    Color currentFg() {
        if (!isEnabled()) {
            return Theme.SUBTLE;
        }
        switch (style) {
            case PRIMARY: case DANGER: case SUCCESS: case GLASS: return Color.WHITE;
            case SECONDARY: return Theme.TEXT;
            case LIGHT: return Theme.PRIMARY;
            case NAV: return active || hover ? Color.WHITE : Theme.SIDEBAR_TEXT;
            case CHIP: return active ? Color.WHITE : Theme.MUTED;
            default: return Theme.TEXT;
        }
    }

    @Override
    public Color getForeground() {
        // the look and feel asks for the colour while JButton is still being constructed
        return style == null ? super.getForeground() : currentFg();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        Color bg = currentBg();
        if (bg != null) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }
        boolean outlined = style == Style.SECONDARY || (style == Style.CHIP && !active);
        if (outlined && isEnabled()) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
