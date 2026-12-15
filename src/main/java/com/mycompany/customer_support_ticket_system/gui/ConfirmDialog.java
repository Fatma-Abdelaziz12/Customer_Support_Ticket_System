package com.mycompany.customer_support_ticket_system.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** A modal, styled confirmation dialog. Returns true if the user confirms. */
final class ConfirmDialog {
    private ConfirmDialog() { }

    static boolean ask(Component parent, String title, String message, String confirmText, boolean danger) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setName("confirmDialog");
        dialog.setUndecorated(true);
        boolean[] result = {false};

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(java.awt.Color.WHITE);
        body.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(24, 26, 20, 26)));

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 18f));
        heading.setForeground(Theme.TEXT);
        JLabel text = new JLabel("<html><body style='width:300px'>" + Theme.html(message) + "</body></html>");
        text.setFont(Theme.font(Font.PLAIN, 13.5f));
        text.setForeground(Theme.MUTED);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(text, BorderLayout.CENTER);

        ModernButton cancel = new ModernButton("Cancel", ModernButton.Style.SECONDARY);
        cancel.setName("dialogCancel");
        ModernButton ok = new ModernButton(confirmText, danger ? ModernButton.Style.DANGER : ModernButton.Style.PRIMARY);
        ok.setName("dialogConfirm");
        cancel.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> { result[0] = true; dialog.dispose(); });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(14, 0, 0, 0));
        buttons.add(cancel);
        buttons.add(ok);

        body.add(top, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(body);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(380, 0));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);   // blocks until the dialog is disposed
        return result[0];
    }
}
