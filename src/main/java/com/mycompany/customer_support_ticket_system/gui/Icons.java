package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Small vector icons drawn with Java2D on a 24x24 grid (no image files needed). */
final class Icons {
    private Icons() { }

    enum Kind { DASHBOARD, TICKETS, ADD, STATS, CHECK, TRASH, SEARCH, BOLT, ARROW, CLOCK, USER, INBOX, CROSS, INFO }

    static Icon icon(Kind kind, int size, Color color) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                draw(kind, (Graphics2D) g, x, y, size, color);
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    static void draw(Kind kind, Graphics2D g0, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.quality(g);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case DASHBOARD:
                g.draw(new RoundRectangle2D.Double(3, 3, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(14, 3, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(3, 14, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(14, 14, 7, 7, 2, 2));
                break;
            case TICKETS:
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 4, 4));
                g.draw(new Line2D.Double(8, 10, 16, 10));
                g.draw(new Line2D.Double(8, 14, 13, 14));
                break;
            case ADD:
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            case STATS:
                g.draw(new Line2D.Double(6, 19, 6, 12));
                g.draw(new Line2D.Double(12, 19, 12, 5));
                g.draw(new Line2D.Double(18, 19, 18, 9));
                break;
            case CHECK:
                polyline(g, 5, 12.5, 10, 17, 19, 7);
                break;
            case CROSS:
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
                break;
            case INFO:
                g.draw(new Line2D.Double(12, 11, 12, 18));
                g.fill(new Ellipse2D.Double(11, 5.5, 2, 2));
                break;
            case TRASH:
                g.draw(new Line2D.Double(4, 7, 20, 7));
                polyline(g, 6, 7, 7, 20, 17, 20, 18, 7);
                polyline(g, 9, 7, 9, 4, 15, 4, 15, 7);
                g.draw(new Line2D.Double(10, 11, 10, 16));
                g.draw(new Line2D.Double(14, 11, 14, 16));
                break;
            case SEARCH:
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14, 14, 20, 20));
                break;
            case BOLT:
                Polygon bolt = new Polygon();
                bolt.addPoint(13, 2); bolt.addPoint(5, 13); bolt.addPoint(11, 13);
                bolt.addPoint(10, 22); bolt.addPoint(19, 10); bolt.addPoint(13, 10);
                g.fill(bolt);
                break;
            case ARROW:
                g.draw(new Line2D.Double(5, 12, 19, 12));
                polyline(g, 13, 6, 19, 12, 13, 18);
                break;
            case CLOCK:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                polyline(g, 12, 7, 12, 12, 16, 14);
                break;
            case USER:
                g.draw(new Ellipse2D.Double(8, 4, 8, 8));
                g.draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN));
                break;
            case INBOX:
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 4, 4));
                polyline(g, 3, 13, 8, 13, 10, 16, 14, 16, 16, 13, 21, 13);
                break;
            default:
                break;
        }
        g.dispose();
    }

    private static void polyline(Graphics2D g, double... pts) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) {
            p.lineTo(pts[i], pts[i + 1]);
        }
        g.draw(p);
    }
}
