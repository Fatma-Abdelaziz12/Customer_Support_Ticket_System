package com.mycompany.customer_support_ticket_system.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import javax.swing.JComponent;

/** Two small hand-painted charts used on the Statistics screen. */
final class Charts {
    private Charts() { }

    /** Horizontal bars with a label and a count at each end. */
    static final class BarChart extends JComponent {
        private String[] labels = new String[0];
        private int[] values = new int[0];
        private Color[] colors = new Color[0];

        BarChart() { setPreferredSize(new Dimension(300, 150)); }

        void set(String[] labels, int[] values, Color[] colors) {
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            int max = 1;
            int total = 0;
            for (int v : values) {
                max = Math.max(max, v);
                total += v;
            }
            int rowH = getHeight() / Math.max(1, labels.length);
            int labelW = 76;
            int valueW = 76;
            int barX = labelW;
            int barW = Math.max(10, getWidth() - labelW - valueW);
            for (int i = 0; i < labels.length; i++) {
                int y = i * rowH;
                int barH = 16;
                int by = y + (rowH - barH) / 2;
                g2.setFont(Theme.font(Font.PLAIN, 13f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.MUTED);
                g2.drawString(labels[i], 0, by + (barH - fm.getHeight()) / 2 + fm.getAscent());
                g2.setColor(new Color(0xF3F4F6));
                g2.fillRoundRect(barX, by, barW, barH, barH, barH);
                int w = values[i] == 0 ? 0 : Math.max(barH, (int) ((long) barW * values[i] / max));
                g2.setColor(colors[i]);
                g2.fillRoundRect(barX, by, w, barH, barH, barH);
                int pct = total == 0 ? 0 : Math.round(100f * values[i] / total);
                g2.setFont(Theme.font(Font.BOLD, 13f));
                g2.setColor(Theme.TEXT);
                g2.drawString(values[i] + "  (" + pct + "%)", barX + barW + 12,
                        by + (barH - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    /** A ring chart with a number in the middle. */
    static final class Donut extends JComponent {
        private int[] values = new int[0];
        private Color[] colors = new Color[0];
        private String centerTop = "0";
        private String centerBottom = "waiting";

        Donut() { setPreferredSize(new Dimension(170, 170)); }

        void set(int[] values, Color[] colors, String top, String bottom) {
            this.values = values;
            this.colors = colors;
            this.centerTop = top;
            this.centerBottom = bottom;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            int size = Math.min(getWidth(), getHeight()) - 16;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            int thick = 22;
            int total = 0;
            for (int v : values) {
                total += v;
            }
            g2.setStroke(new java.awt.BasicStroke(thick, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0xF3F4F6));
            g2.draw(new Arc2D.Double(x + thick / 2.0, y + thick / 2.0, size - thick, size - thick, 0, 360, Arc2D.OPEN));
            if (total > 0) {
                double start = 90;
                for (int i = 0; i < values.length; i++) {
                    double extent = -360.0 * values[i] / total;
                    g2.setColor(colors[i]);
                    g2.draw(new Arc2D.Double(x + thick / 2.0, y + thick / 2.0, size - thick, size - thick,
                            start, extent, Arc2D.OPEN));
                    start += extent;
                }
            }
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 30f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(centerTop, (getWidth() - fm.stringWidth(centerTop)) / 2, getHeight() / 2 + 6);
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 12.5f));
            fm = g2.getFontMetrics();
            g2.drawString(centerBottom, (getWidth() - fm.stringWidth(centerBottom)) / 2, getHeight() / 2 + 26);
            g2.dispose();
        }
    }
}
