package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.TicketService;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the graphical application. */
public class TicketSystemApp {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            new MainFrame(new TicketService()).setVisible(true);
        });
    }
}
