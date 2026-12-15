package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * "Data Structures": shows the two hand-written data structures as they are right now.
 * The regular queue is drawn as a linked list (head, nodes, tail) and the urgent queue as a
 * binary min-heap, both as a tree and as the array it is stored in.
 * The screen only reads from the service; it never changes the queues.
 */
class InternalsView extends JPanel implements View {
    private final AppContext ctx;
    private final ListDiagram listDiagram = new ListDiagram();
    private final HeapDiagram heapDiagram = new HeapDiagram();
    private final JLabel listTitle = title("Regular queue: linked list (FIFO)");
    private final JLabel heapTitle = title("Urgent queue: binary min-heap");

    InternalsView(AppContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setName("internalsView");
        setLayout(new BorderLayout());

        JPanel page = new VerticalList();
        page.add(listCard());
        page.add(Box.createVerticalStrut(18));
        page.add(heapCard());
        page.add(Box.createVerticalStrut(8));

        JScrollPane sp = new JScrollPane(page, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    private JComponent listCard() {
        RoundedPanel card = card();
        card.add(left(listTitle));
        card.add(Box.createVerticalStrut(4));
        card.add(left(text("Each ticket is a node that points to the next one. New tickets join at the tail "
                + "and the next ticket is taken from the head.", 13f, Theme.MUTED)));
        card.add(Box.createVerticalStrut(12));
        listDiagram.setName("listDiagram");
        card.add(left(scroller(listDiagram)));
        card.add(Box.createVerticalStrut(10));
        card.add(left(text("enqueue O(1)   |   dequeue O(1)   |   peek O(1)   |   removeById O(n)", 12.5f, Theme.PRIMARY)));
        return card;
    }

    private JComponent heapCard() {
        RoundedPanel card = card();
        card.add(left(heapTitle));
        card.add(Box.createVerticalStrut(4));
        card.add(left(text("A binary tree stored in an array. The most urgent ticket is the root (index 0). "
                + "The parent of index i is (i - 1) / 2 and its children are 2i + 1 and 2i + 2.", 13f, Theme.MUTED)));
        card.add(Box.createVerticalStrut(12));
        heapDiagram.setName("heapDiagram");
        card.add(left(scroller(heapDiagram)));
        card.add(Box.createVerticalStrut(10));
        card.add(left(text("insert O(log n)   |   extractMin O(log n)   |   peek O(1)   |   removeById O(n)", 12.5f, Theme.PRIMARY)));
        return card;
    }

    @Override
    public void refresh() {
        Ticket[] regular = ctx.service.regularTickets();
        Ticket[] heap = ctx.service.urgentHeapLayout();
        listTitle.setText("Regular queue: linked list (FIFO)  -  " + regular.length
                + (regular.length == 1 ? " node" : " nodes"));
        heapTitle.setText("Urgent queue: binary min-heap  -  " + heap.length
                + (heap.length == 1 ? " ticket" : " tickets"));
        listDiagram.setData(regular);
        heapDiagram.setData(heap);
    }

    private static RoundedPanel card() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 24, 22, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private static JLabel title(String s) {
        JLabel l = new JLabel(s);
        l.setFont(Theme.font(Font.BOLD, 17f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private static JLabel text(String s, float size, Color color) {
        JLabel l = new JLabel("<html><body style='width:720px'>" + Theme.html(s) + "</body></html>");
        l.setFont(Theme.font(Font.PLAIN, size));
        l.setForeground(color);
        l.setMaximumSize(l.getPreferredSize());
        return l;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    /** Horizontal scrolling for wide diagrams; the mouse wheel still scrolls the page. */
    private static JScrollPane scroller(JComponent diagram) {
        JScrollPane sp = new JScrollPane(diagram, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ScrollStyle.apply(sp);
        sp.setWheelScrollingEnabled(false);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        return sp;
    }

    private static String fit(FontMetrics fm, String s, int width) {
        if (fm.stringWidth(s) <= width) {
            return s;
        }
        String cut = s;
        while (cut.length() > 1 && fm.stringWidth(cut + "...") > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }

    private static void centered(Graphics2D g, String s, int cx, int baseline) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, baseline);
    }

    private static void arrow(Graphics2D g, int x1, int y, int x2) {
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x1, y, x2 - 6, y);
        Polygon head = new Polygon(new int[] {x2, x2 - 9, x2 - 9}, new int[] {y, y - 5, y + 5}, 3);
        g.fillPolygon(head);
    }

    private static void tag(Graphics2D g, String s, int x, int y, Color fill, Color fg) {
        g.setFont(Theme.font(Font.BOLD, 11f));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(s) + 16;
        g.setColor(fill);
        g.fillRoundRect(x, y, w, 20, 10, 10);
        g.setColor(fg);
        g.drawString(s, x + 8, y + 14);
    }

    /** Draws the regular queue: HEAD, one box per node with an arrow to the next one, then null. */
    private static final class ListDiagram extends JComponent {
        private static final int PAD = 16;
        private static final int NODE_W = 150;
        private static final int NODE_H = 82;
        private static final int GAP = 46;
        private static final int TOP = 34;
        private Ticket[] data = new Ticket[0];

        void setData(Ticket[] d) {
            data = d;
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            int w = data.length == 0 ? 460 : PAD * 2 + data.length * (NODE_W + GAP) + 64;
            return new Dimension(w, TOP + NODE_H + 10);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            if (data.length == 0) {
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 14f));
                g2.drawString("The list is empty:  head = null,  tail = null", PAD, TOP + 44);
                g2.dispose();
                return;
            }
            int x = PAD;
            for (int i = 0; i < data.length; i++) {
                Ticket t = data[i];
                Priority p = t.getPriority();
                g2.setColor(Theme.soft(p));
                g2.fillRoundRect(x, TOP, NODE_W, NODE_H, 14, 14);
                g2.setColor(Theme.accent(p));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x, TOP, NODE_W, NODE_H, 14, 14);

                g2.setFont(Theme.font(Font.BOLD, 15f));
                g2.setColor(Theme.TEXT);
                g2.drawString("#" + t.getId(), x + 12, TOP + 24);
                g2.setFont(Theme.font(Font.BOLD, 11f));
                g2.setColor(Theme.accent(p));
                String lvl = Theme.label(p);
                g2.drawString(lvl, x + NODE_W - 12 - g2.getFontMetrics().stringWidth(lvl), TOP + 23);
                g2.setFont(Theme.font(Font.PLAIN, 12.5f));
                g2.setColor(Theme.TEXT);
                g2.drawString(fit(g2.getFontMetrics(), t.getCustomerName(), NODE_W - 24), x + 12, TOP + 46);
                g2.setFont(Theme.font(Font.PLAIN, 11.5f));
                g2.setColor(Theme.MUTED);
                String sub = t.hasFlight() ? t.route() : t.getDescription();
                g2.drawString(fit(g2.getFontMetrics(), sub, NODE_W - 24), x + 12, TOP + 66);

                if (i == 0) {
                    tag(g2, "HEAD (next)", x, TOP - 28, Theme.SUCCESS_SOFT, Theme.SUCCESS);
                }
                if (i == data.length - 1) {
                    g2.setFont(Theme.font(Font.BOLD, 11f));
                    int w = g2.getFontMetrics().stringWidth("TAIL") + 16;
                    tag(g2, "TAIL", x + NODE_W - w, TOP - 28, Theme.PRIMARY_SOFT, Theme.PRIMARY);
                }
                g2.setColor(i == data.length - 1 ? Theme.SUBTLE : Theme.MUTED);
                arrow(g2, x + NODE_W + 2, TOP + NODE_H / 2, x + NODE_W + GAP - 4);
                x += NODE_W + GAP;
            }
            g2.setColor(Theme.SUBTLE);
            g2.setFont(Theme.font(Font.BOLD, 13f));
            g2.drawString("null", x - 2, TOP + NODE_H / 2 + 5);
            g2.dispose();
        }
    }

    /** Draws the urgent queue twice: as a binary tree and as the array that stores it. */
    private static final class HeapDiagram extends JComponent {
        private static final int PAD = 16;
        private static final int MAX_LEVELS = 4;          // 15 nodes in the tree drawing
        private static final int NODE = 54;
        private static final int LEVEL_H = 80;
        private static final int BOX_W = 70;
        private static final int BOX_H = 48;
        private Ticket[] data = new Ticket[0];

        void setData(Ticket[] d) {
            data = d;
            revalidate();
            repaint();
        }

        private int levels() {
            if (data.length == 0) {
                return 0;
            }
            int l = 1;
            while ((1 << l) - 1 < data.length && l < MAX_LEVELS) {
                l++;
            }
            return l;
        }

        @Override
        public Dimension getPreferredSize() {
            int treeW = Math.max(PAD * 2 + 8 * 84, 640);
            int arrW = PAD * 2 + data.length * (BOX_W + 6);
            int h = data.length == 0 ? 70 : 30 + levels() * LEVEL_H + 18 + 24 + BOX_H + 14;
            return new Dimension(Math.max(treeW, arrW), h);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.quality(g2);
            if (data.length == 0) {
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 14f));
                g2.drawString("The heap is empty:  size = 0", PAD, 40);
                g2.dispose();
                return;
            }
            legend(g2);
            int levels = levels();
            int drawW = getWidth() - PAD * 2;
            int top = 30;
            int shown = Math.min(data.length, (1 << levels) - 1);

            // edges first, so the nodes sit on top of them
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Theme.BORDER.darker());
            for (int i = 1; i < shown; i++) {
                int parent = (i - 1) / 2;
                g2.drawLine(nodeX(parent, drawW), nodeY(parent, top), nodeX(i, drawW), nodeY(i, top));
            }
            for (int i = 0; i < shown; i++) {
                node(g2, i, nodeX(i, drawW), nodeY(i, top));
            }
            int y = top + levels * LEVEL_H;
            if (data.length > shown) {
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 12f));
                g2.drawString("Tree shows the first " + shown + " of " + data.length
                        + " tickets; the array below shows all of them.", PAD, y);
            }

            y += 18;
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 13f));
            g2.drawString("The same heap as an array (index 0 is the root)", PAD, y);
            y += 24;
            for (int i = 0; i < data.length; i++) {
                int x = PAD + i * (BOX_W + 6);
                Priority p = data[i].getPriority();
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 11f));
                centered(g2, String.valueOf(i), x + BOX_W / 2, y - 6);
                g2.setColor(Theme.soft(p));
                g2.fillRoundRect(x, y, BOX_W, BOX_H, 10, 10);
                g2.setColor(Theme.accent(p));
                g2.setStroke(new BasicStroke(i == 0 ? 3f : 1.6f));
                g2.drawRoundRect(x, y, BOX_W, BOX_H, 10, 10);
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.font(Font.BOLD, 14f));
                centered(g2, "#" + data[i].getId(), x + BOX_W / 2, y + 22);
                g2.setColor(Theme.accent(p));
                g2.setFont(Theme.font(Font.PLAIN, 10.5f));
                centered(g2, Theme.label(p), x + BOX_W / 2, y + 38);
            }
            g2.dispose();
        }

        private void legend(Graphics2D g2) {
            int x = PAD;
            g2.setFont(Theme.font(Font.PLAIN, 12f));
            for (Priority p : Priority.values()) {
                if (!p.isUrgent()) {
                    continue;
                }
                g2.setColor(Theme.accent(p));
                g2.fillOval(x, 8, 10, 10);
                g2.setColor(Theme.MUTED);
                g2.drawString(Theme.label(p), x + 15, 17);
                x += 90;
            }
            g2.setColor(Theme.SUCCESS);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x, 7, 12, 12);
            g2.setColor(Theme.MUTED);
            g2.drawString("root = served next", x + 18, 17);
        }

        /** Horizontal centre of tree node i: its level is split into equal slots. */
        private int nodeX(int i, int drawW) {
            int level = 31 - Integer.numberOfLeadingZeros(i + 1);
            int slot = i - ((1 << level) - 1);
            return PAD + (int) ((slot + 0.5) * drawW / (1 << level));
        }

        private int nodeY(int i, int top) {
            int level = 31 - Integer.numberOfLeadingZeros(i + 1);
            return top + level * LEVEL_H + NODE / 2;
        }

        private void node(Graphics2D g2, int i, int cx, int cy) {
            Priority p = data[i].getPriority();
            int r = NODE / 2;
            g2.setColor(Theme.soft(p));
            g2.fillOval(cx - r, cy - r, NODE, NODE);
            g2.setColor(i == 0 ? Theme.SUCCESS : Theme.accent(p));
            g2.setStroke(new BasicStroke(i == 0 ? 3.5f : 2f));
            g2.drawOval(cx - r, cy - r, NODE, NODE);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 14f));
            centered(g2, "#" + data[i].getId(), cx, cy + 1);
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 10f));
            centered(g2, "[" + i + "]", cx, cy + 15);
        }
    }
}
