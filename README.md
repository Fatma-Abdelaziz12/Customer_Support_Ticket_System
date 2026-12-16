# SupportDesk — Customer Support Ticket System

A Java 21 desktop application for managing customer-support requests. The Swing interface is backed by manually implemented data structures: normal tickets use a singly linked FIFO queue, while urgent tickets use a binary min-heap priority queue. Critical tickets are served before high-priority tickets; equal-priority tickets retain arrival order.

## Requirements

- JDK 21 or later
- Maven 3.8+ (optional, for Maven builds)
- A graphical display to launch the desktop app; GUI tests can use `xvfb-run` on Linux

## Run the GUI

```bash
mvn compile exec:java
```

Alternatively, compile and launch without Maven:

```bash
mkdir -p out
javac --release 21 -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out com.mycompany.customer_support_ticket_system.gui.TicketSystemApp
```

## Run the original console program

```bash
java -cp out com.mycompany.customer_support_ticket_system.Customer_Support_Ticket_System
```

## Build and tests

Run the backend and Swing GUI integration suites, then build the project with Maven:

```bash
mvn verify
```

The test suite can also be run directly without Maven:

```bash
./scripts/test.sh
```

The GUI test opens the real application window. On a headless Linux machine the script uses `xvfb-run` when installed; otherwise it requires a configured display. The backend and GUI suites are plain-Java self-tests, and the Maven `test` phase invokes the same script to execute them.

## Screenshots

Captured by running the GUI integration suite under Xvfb:

| Dashboard | Ticket management |
| --- | --- |
| ![SupportDesk dashboard](docs/screenshots/g1_dashboard.png) | ![Ticket management and details](docs/screenshots/g6_details.png) |

| New ticket form | Statistics |
| --- | --- |
| ![New ticket form](docs/screenshots/g3_add_success.png) | ![SupportDesk statistics](docs/screenshots/g9_stats.png) |
