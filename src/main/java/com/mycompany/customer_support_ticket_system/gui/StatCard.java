package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** A dashboard tile: coloured icon chip, big number and a caption. */
class StatCard extends RoundedPanel {
    private final JLabel value = new JLabel("0");
    private final JLabel caption;
    private final JLabel hint = new JLabel(" ");

    StatCard(String title, Icons.Kind icon, Color accent, Color soft) {
        super(18, Color.WHITE, Theme.BORDER);
        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JComponent chip = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(46, 46); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.quality(g2);
                g2.setColor(soft);
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                Icons.draw(icon, g2, 11, 11, 24, accent);
                g2.dispose();
            }
        };
        JPanel chipWrap = new JPanel(new BorderLayout());
        chipWrap.setOpaque(false);
        chipWrap.add(chip, BorderLayout.NORTH);

        caption = new JLabel(title);
        caption.setFont(Theme.font(Font.PLAIN, 13f));
        caption.setForeground(Theme.MUTED);
        value.setFont(Theme.font(Font.BOLD, 30f));
        value.setForeground(Theme.TEXT);
        hint.setFont(Theme.font(Font.PLAIN, 12f));
        hint.setForeground(Theme.SUBTLE);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.add(caption);
        text.add(value);
        text.add(hint);
        add(chipWrap, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        setBorder(BorderFactory.createCompoundBorder(getBorder(), BorderFactory.createEmptyBorder()));
    }

    void set(int number, String hintText) {
        value.setText(String.valueOf(number));
        hint.setText(hintText);
    }

    void setName2(String name) {
        value.setName(name);
    }
}
