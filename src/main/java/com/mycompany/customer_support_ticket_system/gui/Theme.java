package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.TicketService;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Colour palette, fonts and small drawing helpers shared by every GUI class. */
final class Theme {
    private Theme() { }

    static final Color BG = new Color(0xF3F4F8);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xE5E7EB);
    static final Color TEXT = new Color(0x111827);
    static final Color MUTED = new Color(0x6B7280);
    static final Color SUBTLE = new Color(0x9CA3AF);

    static final Color PRIMARY = new Color(0x4F46E5);
    static final Color PRIMARY_HOVER = new Color(0x4338CA);
    static final Color PRIMARY_SOFT = new Color(0xEEF2FF);
    static final Color VIOLET = new Color(0x7C3AED);

    static final Color SIDEBAR = new Color(0x0F172A);
    static final Color SIDEBAR_HOVER = new Color(0x1E293B);
    static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);

    static final Color SUCCESS = new Color(0x16A34A);
    static final Color SUCCESS_SOFT = new Color(0xDCFCE7);
    static final Color DANGER = new Color(0xDC2626);
    static final Color DANGER_SOFT = new Color(0xFEE2E2);
    static final Color ORANGE = new Color(0xEA580C);
    static final Color ORANGE_SOFT = new Color(0xFFEDD5);
    static final Color BLUE = new Color(0x2563EB);
    static final Color BLUE_SOFT = new Color(0xDBEAFE);

    static final String FAMILY = pickFamily();

    private static String pickFamily() {
        String[] wanted = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu",
            "Noto Sans", "Open Sans", "DejaVu Sans", Font.SANS_SERIF};
        String[] have = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String w : wanted) {
            for (String h : have) {
                if (h.equalsIgnoreCase(w)) {
                    return h;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    static Font font(int style, float size) {
        return new Font(FAMILY, style, 12).deriveFont(style, size);
    }

    static Color accent(Priority p) {
        switch (p) {
            case CRITICAL: return DANGER;
            case HIGH: return ORANGE;
            default: return BLUE;
        }
    }

    static Color soft(Priority p) {
        switch (p) {
            case CRITICAL: return DANGER_SOFT;
            case HIGH: return ORANGE_SOFT;
            default: return BLUE_SOFT;
        }
    }

    static String label(Priority p) {
        return TicketService.pretty(p);
    }

    static String queueName(Priority p) {
        return p.isUrgent() ? "Urgent queue" : "Regular queue";
    }

    static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Escapes text for use inside simple HTML labels. */
    static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
