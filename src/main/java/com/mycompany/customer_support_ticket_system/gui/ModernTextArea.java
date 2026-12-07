package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/** Rounded multi-line text input (a text area inside a rounded, outlined panel). */
class ModernTextArea extends RoundedPanel {
    final JTextArea area = new JTextArea();
    private boolean invalid;
    private boolean focused;

    ModernTextArea(int rows) {
        super(12, Color.WHITE, Theme.BORDER);
        setLayout(new BorderLayout());
        area.setRows(rows);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(new EmptyBorder(10, 14, 10, 14));
        area.setFont(Theme.font(Font.PLAIN, 14f));
        area.setForeground(Theme.TEXT);
        area.setCaretColor(Theme.PRIMARY);
        area.setSelectionColor(new Color(0xC7D2FE));
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        area.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focused = true; updateLine(); }
            @Override public void focusLost(FocusEvent e) { focused = false; updateLine(); }
        });
    }

    void setInvalid(boolean v) { invalid = v; updateLine(); }

    private void updateLine() {
        setLine(invalid ? Theme.DANGER : focused ? Theme.PRIMARY : Theme.BORDER);
    }
}
