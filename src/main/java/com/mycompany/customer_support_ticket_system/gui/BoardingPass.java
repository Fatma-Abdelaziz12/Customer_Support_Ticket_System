package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * A ticket drawn like an airline boarding pass: coloured header band, a body with
 * labelled fields over a faint globe, a perforated tear line with side notches and a
 * stub with more fields and a barcode.
 */
final class BoardingPass extends JPanel {
    static final Color BODY = new Color(0xF6F7FC);
    static final Color EDGE = new Color(0xDCE0F0);
    static final Color CAPTION = new Color(0x6B7280);

    private static final int HEAD = 46;
    private static final int RADIUS = 16;
    private static final int NOTCH = 11;
    private static final int GAP = 26;

    private final JPanel body = new JPanel();
    private final JPanel stub = new JPanel();
    private final JComponent gap = (JComponent) Box.createVerticalStrut(GAP);

    BoardingPass(int ticketId, String code) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 14, 0, 16));
        head.setPreferredSize(new Dimension(10, HEAD));
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, HEAD));
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.setOpaque(false);
        left.add(new PlaneGlyph(22, Color.WHITE));
        JLabel kind = new JLabel("SUPPORT TICKET");
        kind.setFont(Theme.font(Font.BOLD, 14f));
        kind.setForeground(Color.WHITE);
        left.add(kind);
        JPanel leftWrap = centeredVertically(left);
        head.add(leftWrap, BorderLayout.WEST);
        JLabel id = new JLabel("#" + ticketId);
        id.setFont(Theme.font(Font.BOLD, 16f));
        id.setForeground(Color.WHITE);
        id.setName("detailsTicketId");
        head.add(id, BorderLayout.EAST);
        add(head);

        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(14, 16, 6, 16));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(body);

        gap.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(gap);

        stub.setOpaque(false);
        stub.setLayout(new BoxLayout(stub, BoxLayout.Y_AXIS));
        stub.setBorder(new EmptyBorder(4, 16, 14, 16));
        stub.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(stub);
        Barcode bc = new Barcode(code, ticketId);
        bc.setAlignmentX(Component.LEFT_ALIGNMENT);
        stubExtra = bc;
    }

    private JComponent stubExtra;

    JPanel body() { return body; }

    /** Adds a component to the body. */
    BoardingPass addBody(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(c);
        return this;
    }

    /** Adds a component to the stub (below the tear line). */
    BoardingPass addStub(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        stub.add(c);
        return this;
    }

    /** Finishes the stub with the barcode. */
    BoardingPass finish() {
        stub.add(Box.createVerticalStrut(10));
        stub.add(stubExtra);
        return this;
    }

    // ------------------------------------------------------------------ field helpers

    /** A caption over a value, like "FLIGHT / MS985". */
    static JPanel field(String caption, JComponent value) {
        JPanel f = new JPanel();
        f.setOpaque(false);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel cap = new JLabel(caption.toUpperCase());
        cap.setFont(Theme.font(Font.BOLD, 10f));
        cap.setForeground(CAPTION);
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.add(cap);
        f.add(Box.createVerticalStrut(2));
        f.add(value);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    static JLabel value(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 13.5f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    /** Lays fields out in equal columns. */
    static JPanel grid(int columns, JComponent... cells) {
        JPanel g = new JPanel(new GridLayout(0, columns, 12, 0));
        g.setOpaque(false);
        for (JComponent c : cells) {
            g.add(c);
        }
        g.setAlignmentX(Component.LEFT_ALIGNMENT);
        g.setMaximumSize(new Dimension(Integer.MAX_VALUE, g.getPreferredSize().height));
        return g;
    }

    private static JPanel centeredVertically(JComponent c) {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    // ------------------------------------------------------------------ painting

    private Shape outline(int w, int h, double tearY) {
        Area a = new Area(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, RADIUS * 2, RADIUS * 2));
        a.subtract(new Area(new Ellipse2D.Double(-NOTCH, tearY - NOTCH, NOTCH * 2, NOTCH * 2)));
        a.subtract(new Area(new Ellipse2D.Double(w - NOTCH, tearY - NOTCH, NOTCH * 2, NOTCH * 2)));
        return a;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        int w = getWidth();
        int h = getHeight();
        double tearY = gap.getY() + GAP / 2.0;
        Shape shape = outline(w, h, tearY);

        // soft shadow
        g2.setColor(Theme.alpha(Theme.PRIMARY, 14));
        g2.translate(0, 3);
        g2.fill(shape);
        g2.translate(0, -3);

        g2.setColor(BODY);
        g2.fill(shape);

        // header band
        Graphics2D band = (Graphics2D) g2.create();
        band.clip(shape);
        band.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, w, HEAD, Theme.VIOLET));
        band.fillRect(0, 0, w, HEAD);
        band.setColor(Theme.alpha(Color.WHITE, 90));
        band.setStroke(new BasicStroke(1.5f));
        int split = w - 70;
        band.drawLine(split, 10, split, HEAD - 10);

        // faint globe behind the body fields (only when there is room for it)
        if (tearY - HEAD > 160) {
        band.setColor(Theme.alpha(Theme.PRIMARY, 20));
        band.setStroke(new BasicStroke(1.4f));
        double r = Math.min(w * 0.22, (tearY - HEAD) * 0.32);
        double gx = w - r - 20;
        double gy = tearY - r - 16;
        band.draw(new Ellipse2D.Double(gx - r, gy - r, r * 2, r * 2));
        band.draw(new Ellipse2D.Double(gx - r * 0.45, gy - r, r * 0.9, r * 2));
        band.draw(new Line2D.Double(gx, gy - r, gx, gy + r));
        band.draw(new Line2D.Double(gx - r, gy, gx + r, gy));
        for (double k : new double[] {-0.55, 0.55}) {
            double yy = gy + r * k;
            double half = r * Math.sqrt(1 - k * k);
            band.draw(new Line2D.Double(gx - half, yy, gx + half, yy));
        }
        }
        band.dispose();

        // outline
        g2.setColor(EDGE);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(shape);

        // perforated tear line
        g2.setColor(new Color(0xB9C0DA));
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                new float[] {5f, 5f}, 0f));
        g2.draw(new Line2D.Double(NOTCH + 6, tearY, w - NOTCH - 6, tearY));
        g2.dispose();
        super.paintComponent(g);
    }

    /** Small white plane for the header. */
    static final class PlaneGlyph extends JComponent {
        private final int size;
        private final Color color;

        PlaneGlyph(int size, Color color) {
            this.size = size;
            this.color = color;
            setPreferredSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            TicketArt.fillPlane(g2, size / 2.0, size / 2.0, size * 0.95, -32, color);
            g2.dispose();
        }
    }

    /** A barcode generated from the ticket code, with the code printed under it. */
    static final class Barcode extends JComponent {
        private final String code;
        private final long seed;

        Barcode(String code, long seed) {
            this.code = code;
            this.seed = seed * 31 + code.hashCode();
            setPreferredSize(new Dimension(200, 50));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            Random rnd = new Random(seed);
            int x = 0;
            int barH = 32;
            g2.setColor(Theme.TEXT);
            while (x < getWidth()) {
                int bw = 1 + rnd.nextInt(3);
                if (x + bw > getWidth()) {
                    break;
                }
                g2.fillRect(x, 0, bw, barH);
                x += bw + 1 + rnd.nextInt(3);
            }
            g2.setFont(Theme.font(Font.PLAIN, 11f));
            g2.setColor(Theme.MUTED);
            g2.drawString(code, 0, barH + 15);
            g2.dispose();
        }
    }
}
