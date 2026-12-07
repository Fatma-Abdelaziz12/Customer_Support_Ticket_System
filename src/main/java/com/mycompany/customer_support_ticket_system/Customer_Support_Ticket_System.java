package com.mycompany.customer_support_ticket_system;

import java.util.Scanner;

/** Console interface for the customer support ticket system. */
public class Customer_Support_Ticket_System {

    private static final Scanner in = new Scanner(System.in);
    private static final SupportSystem system = new SupportSystem();

    public static void main(String[] args) {
        System.out.println("=== Customer Support Ticket System ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {        // end of input (e.g. piped input ran out)
                break;
            }
            System.out.println();
            switch (choice.trim()) {
                case "1": submitTicket(); break;
                case "2": serveNext(); break;
                case "3": showNext(); break;
                case "4": showQueues(); break;
                case "5": reprioritize(); break;
                case "6": loadSampleTickets(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option. Please enter a number from the menu.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Waiting: " + system.urgentCount() + " urgent, "
                + system.regularCount() + " regular");
        System.out.println("1. Submit a new ticket");
        System.out.println("2. Serve next ticket");
        System.out.println("3. Show next ticket (without serving)");
        System.out.println("4. Show all waiting tickets");
        System.out.println("5. Re-prioritize a ticket");
        System.out.println("6. Load sample tickets");
        System.out.println("0. Exit");
    }

    private static void submitTicket() {
        String name = readLine("Customer name: ");
        String description = readLine("Issue description: ");
        Priority priority = readPriority();
        if (name == null || description == null || priority == null) {
            return;
        }
        try {
            Ticket t = system.submitTicket(name, description, priority);
            System.out.println("Ticket created: " + t);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create ticket: " + e.getMessage());
        }
    }

    private static void serveNext() {
        Ticket t = system.serveNext();
        System.out.println(t == null ? "No tickets are waiting." : "Now serving: " + t);
    }

    private static void showNext() {
        Ticket t = system.peekNext();
        System.out.println(t == null ? "No tickets are waiting." : "Next up: " + t);
    }

    private static void showQueues() {
        Ticket[] urgent = system.getUrgentTickets();
        Ticket[] regular = system.getRegularTickets();
        System.out.println("--- Urgent queue (most urgent first) ---");
        if (urgent.length == 0) System.out.println("(empty)");
        for (Ticket t : urgent) System.out.println(t);
        System.out.println("--- Regular queue (first come, first served) ---");
        if (regular.length == 0) System.out.println("(empty)");
        for (Ticket t : regular) System.out.println(t);
    }

    private static void reprioritize() {
        if (system.totalWaiting() == 0) {
            System.out.println("No tickets are waiting.");
            return;
        }
        showQueues();
        Integer id = readInt("Ticket id to re-prioritize: ");
        if (id == null) return;
        Priority priority = readPriority();
        if (priority == null) return;
        try {
            System.out.println(system.reprioritize(id, priority));
        } catch (IllegalArgumentException e) {
            System.out.println("Could not re-prioritize: " + e.getMessage());
        }
    }

    private static void loadSampleTickets() {
        system.submitTicket("Alice", "Cannot reset password", Priority.NORMAL);
        system.submitTicket("Bob", "Invoice question", Priority.NORMAL);
        system.submitTicket("Carol", "Payment page is down", Priority.CRITICAL);
        system.submitTicket("Dave", "Slow dashboard", Priority.HIGH);
        system.submitTicket("Erin", "Change email address", Priority.NORMAL);
        System.out.println("5 sample tickets added.");
    }

    /** Asks for a priority level 1-3; returns null on invalid or missing input. */
    private static Priority readPriority() {
        Integer level = readInt("Priority (1 = Critical, 2 = High, 3 = Normal): ");
        if (level == null) return null;
        Priority p = Priority.fromLevel(level);
        if (p == null) {
            System.out.println("Invalid priority. Use 1, 2 or 3.");
        }
        return p;
    }

    private static Integer readInt(String prompt) {
        String line = readLine(prompt);
        if (line == null) return null;
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
            return null;
        }
    }

    /** Prints a prompt and reads one line; returns null when input has ended. */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine() : null;
    }
}
