# SupportDesk - Customer Support Ticket System

Queue (FIFO) for regular tickets + hand-written binary-heap priority queue for urgent tickets,
now with a Swing desktop GUI.

## Run the GUI
```bash
mkdir out
javac -d out $(find src/main -name '*.java')
java -cp out com.mycompany.customer_support_ticket_system.gui.TicketSystemApp
```
With Maven installed: `mvn compile exec:java` (the pom's main class is the GUI launcher).

## Run the original console version
```bash
java -cp out com.mycompany.customer_support_ticket_system.Customer_Support_Ticket_System
```

## Tests (plain Java, no JUnit needed)
```bash
javac -d out $(find src -name '*.java')
java -cp out com.mycompany.customer_support_ticket_system.TicketSystemTest   # backend
# GUI test opens the real window; on a headless server prefix with: xvfb-run -a
java -cp out com.mycompany.customer_support_ticket_system.gui.GuiTest
```
