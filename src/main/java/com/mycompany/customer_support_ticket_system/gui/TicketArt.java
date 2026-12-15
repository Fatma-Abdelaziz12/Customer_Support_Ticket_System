package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Vector drawings of the plane ticket used for the app icon, the sidebar art and the boarding pass. */
final class TicketArt {
    private TicketArt() { }

    /** Light inner colour of the ticket (a soft tint of the primary colour). */
    static final Color PAPER = new Color(0xEEF2FF);

    /** Rounded rectangle with a semicircular notch cut into the middle of the right edge. */
    static Shape ticketShape(double x, double y, double w, double h, double corner, double notch) {
        Area a = new Area(new RoundRectangle2D.Double(x, y, w, h, corner * 2, corner * 2));
        a.subtract(new Area(new Ellipse2D.Double(x + w - notch, y + h / 2 - notch, notch * 2, notch * 2)));
        return a;
    }

    /** A plane silhouette, nose pointing right before rotation, about {@code size} long. */
    static Shape plane(double cx, double cy, double size, double angleDeg) {
        Area a = new Area(new RoundRectangle2D.Double(-0.50, -0.075, 1.0, 0.15, 0.15, 0.15));
        a.add(new Area(poly(0.12, -0.05, -0.08, -0.47, -0.21, -0.47, -0.10, -0.05)));
        a.add(new Area(poly(0.12, 0.05, -0.08, 0.47, -0.21, 0.47, -0.10, 0.05)));
        a.add(new Area(poly(-0.30, -0.05, -0.40, -0.21, -0.49, -0.21, -0.45, -0.05)));
        a.add(new Area(poly(-0.30, 0.05, -0.40, 0.21, -0.49, 0.21, -0.45, 0.05)));
        AffineTransform t = new AffineTransform();
        t.translate(cx, cy);
        t.rotate(Math.toRadians(angleDeg));
        t.scale(size, size);
        return t.createTransformedShape(a);
    }

    private static Path2D poly(double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            path.lineTo(p[i], p[i + 1]);
        }
        path.closePath();
        return path;
    }

    /** Fills a plane with softened (rounded) corners. */
    static void fillPlane(Graphics2D g, double cx, double cy, double size, double angleDeg, Color c) {
        Shape s = plane(cx, cy, size, angleDeg);
        g.setColor(c);
        g.fill(s);
        g.setStroke(new BasicStroke((float) Math.max(1, size * 0.045), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(s);
    }

    /**
     * Draws the full ticket: gradient frame, light paper inside, a plane on the left part
     * and a dashed tear line before the notched stub. (x, y, w, h) is the outer bound.
     */
    static void paintTicket(Graphics2D g, double x, double y, double w, double h) {
        double corner = h * 0.16;
        double notch = h * 0.15;
        double frame = Math.max(1.6, h * 0.11);

        g.setPaint(new GradientPaint((float) x, (float) y, Theme.PRIMARY, (float) (x + w), (float) (y + h), Theme.VIOLET));
        g.fill(ticketShape(x, y, w, h, corner, notch));

        g.setColor(PAPER);
        g.fill(ticketShape(x + frame, y + frame, w - frame * 2, h - frame * 2,
                Math.max(1, corner - frame * 0.6), notch + frame * 0.9));

        // tear line
        double tx = x + w * 0.70;
        float sw = (float) Math.max(1.2, h * 0.07);
        g.setColor(Theme.PRIMARY);
        g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                new float[] {(float) (h * 0.10), (float) (h * 0.09)}, 0f));
        g.draw(new Line2D.Double(tx, y + frame + h * 0.08, tx, y + h - frame - h * 0.08));

        // plane, flying up and to the right like in a sticker
        fillPlane(g, x + w * 0.37, y + h * 0.5, h * 0.66, -38, Theme.PRIMARY);
    }

    /** The app logo: the ticket on a transparent square. */
    static BufferedImage logo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.quality(g);
        double w = size * 0.96;
        double h = size * 0.68;
        paintTicket(g, (size - w) / 2, (size - h) / 2, w, h);
        g.dispose();
        return img;
    }

    /** Window icons in several sizes so the OS can pick a sharp one. */
    static List<BufferedImage> windowIcons() {
        List<BufferedImage> list = new ArrayList<>();
        for (int s : new int[] {16, 20, 24, 32, 48, 64, 128, 256}) {
            list.add(logo(s));
        }
        return list;
    }

    /** Small faded ticket, rotated, used as background art. */
    static void paintTilted(Graphics2D g, double cx, double cy, double w, double h, double angleDeg, float opacity) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.quality(g2);
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, opacity));
        g2.rotate(Math.toRadians(angleDeg), cx, cy);
        paintTicket(g2, cx - w / 2, cy - h / 2, w, h);
        g2.dispose();
    }
}
