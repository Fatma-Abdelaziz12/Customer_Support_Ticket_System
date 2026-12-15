package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.TicketService;
import java.time.LocalDate;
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
            TicketService service = new TicketService();
            loadStartingTickets(service);
            new MainFrame(service).setVisible(true);
        });
    }

    /** A few tickets so the desk is not empty when the application opens. */
    private static void loadStartingTickets(TicketService service) {
        LocalDate today = LocalDate.now();
        service.submit("Ahmed Mostafa", "Needs a seat change after the aircraft was swapped",
                Priority.NORMAL, "MS985", "Dubai", today.plusDays(9), "K7M2QP");
        service.submit("Mohamed Hassan", "Bag did not arrive, tracking shows no update",
                Priority.NORMAL, "LH582", "Frankfurt", today.minusDays(1), "B4N8TR");
        service.submit("Mona Adel", "Flight was cancelled, needs to be rebooked today",
                Priority.CRITICAL, "BA155", "London", today, "C9X3WZ");
        service.submit("Khaled Ibrahim", "Departure delayed four hours, will miss the connection",
                Priority.HIGH, "EK928", "Paris", today, "D2L6VA");
        service.submit("Heba Nabil", "Asks for a refund of an unused ticket",
                Priority.NORMAL, "TK693", "Istanbul", today.plusDays(21), "E5Q1HJ");
        service.submit("Omar Fathy", "Check-in desk will not accept the passport",
                Priority.HIGH, "QR1201", "Doha", today, "F8T4MN");
    }
}
