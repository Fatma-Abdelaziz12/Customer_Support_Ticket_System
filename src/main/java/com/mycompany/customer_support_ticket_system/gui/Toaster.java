package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.Timer;

/** Shows short-lived notification toasts in the top-right corner of the window. */
final class Toaster {
    enum Type { SUCCESS, ERROR, INFO }

    private final JRootPane root;
    private final List<Toast> active = new ArrayList<>();

    Toaster(JRootPane root) {
        this.root = root;
    }

    /** Messages currently on screen (used by tests). */
    List<String> activeMessages() {
        List<String> out = new ArrayList<>();
        for (Toast t : active) {
            out.add(t.message);
        }
        return out;
    }

    void success(String m) { show(m, Type.SUCCESS); }
    void error(String m) { show(m, Type.ERROR); }
    void info(String m) { show(m, Type.INFO); }

    void show(String message, Type type) {
        // a repeated message replaces its earlier copy instead of stacking up
        for (Toast existing : new ArrayList<>(active)) {
            if (existing.message.equals(message) && existing.type == type) {
                dismiss(existing);
            }
        }
        Toast toast = new Toast(message, type);
        active.add(toast);
        while (active.size() > 3) {            // keep at most three toasts on screen
            dismiss(active.get(0));
        }
        root.getLayeredPane().add(toast, JLayeredPane.POPUP_LAYER);
        relayout();
        Timer timer = new Timer(3600, e -> dismiss(toast));
        timer.setRepeats(false);
        timer.start();
    }

    private void dismiss(Toast toast) {
        active.remove(toast);
        root.getLayeredPane().remove(toast);
        root.getLayeredPane().repaint();
        relayout();
    }

    private void relayout() {
        int y = 24;
        int paneWidth = root.getLayeredPane().getWidth();
        for (Toast t : active) {
            Dimension d = t.getPreferredSize();
            t.setBounds(paneWidth - d.width - 24, y, d.width, d.height);
            y += d.height + 10;
        }
        root.getLayeredPane().repaint();
    }

    private static final class Toast extends JComponent {
        final String message;
        final Type type;

        Toast(String message, Type type) {
            this.message = message;
            this.type = type;
            setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(Math.min(520, fm.stringWidth(message) + 90), 54);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            int w = getWidth();
            int h = getHeight();
            Color accent = type == Type.SUCCESS ? Theme.SUCCESS : type == Type.ERROR ? Theme.DANGER : Theme.BLUE;
            Color soft = type == Type.SUCCESS ? Theme.SUCCESS_SOFT : type == Type.ERROR ? Theme.DANGER_SOFT : Theme.BLUE_SOFT;
            g2.setColor(new Color(0, 0, 0, 22));
            g2.fillRoundRect(2, 4, w - 4, h - 4, 16, 16);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 4, h - 4, 16, 16);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 5, h - 5, 16, 16);
            g2.setColor(soft);
            g2.fillOval(14, (h - 4 - 28) / 2, 28, 28);
            Icons.Kind kind = type == Type.SUCCESS ? Icons.Kind.CHECK : type == Type.ERROR ? Icons.Kind.CROSS : Icons.Kind.INFO;
            Icons.draw(kind, g2, 20, (h - 4 - 16) / 2, 16, accent);
            g2.setColor(Theme.TEXT);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String shown = message;
            int max = w - 4 - 56 - 14;
            while (fm.stringWidth(shown) > max && shown.length() > 4) {
                shown = shown.substring(0, shown.length() - 2);
            }
            if (!shown.equals(message)) {
                shown = shown + "...";
            }
            g2.drawString(shown, 54, (h - 4 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
