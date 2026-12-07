package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.TicketService;

/** What every view needs: the service (backend), toasts and navigation. */
final class AppContext {
    static final String DASHBOARD = "dashboard";
    static final String TICKETS = "tickets";
    static final String ADD = "add";
    static final String STATS = "stats";

    interface Navigator {
        void showView(String name);
        /** Opens the Tickets screen with the given waiting ticket selected. */
        void showTicket(int ticketId);
    }

    final TicketService service;
    final Toaster toaster;
    Navigator navigator;

    AppContext(TicketService service, Toaster toaster) {
        this.service = service;
        this.toaster = toaster;
    }
}
