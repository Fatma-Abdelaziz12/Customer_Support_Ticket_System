package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.TicketService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** The application window: dark sidebar, page header and the four screens. */
public final class MainFrame extends JFrame implements AppContext.Navigator {
    private final TicketService service;
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final ModernButton[] nav = new ModernButton[4];
    private final String[] viewNames = {AppContext.DASHBOARD, AppContext.TICKETS, AppContext.ADD, AppContext.STATS};
    private final String[] titles = {"Dashboard", "Tickets", "New ticket", "Statistics"};
    private final String[] subtitles = {
        "Overview of your support desk",
        "Search, filter and manage every ticket",
        "Submit a new customer request",
        "How the desk is performing"};
    private final View[] views = new View[4];
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();
    private final JLabel clock = new JLabel();
    private final JLabel sideWaiting = new JLabel();
    private final JLabel sideUrgent = new JLabel();
    private TicketsView ticketsView;
    private String currentView = AppContext.DASHBOARD;

    public MainFrame(TicketService service) {
        super("SupportDesk - Customer Support Ticket System");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        setIconImage(logoImage(64));

        ctx = new AppContext(service, new Toaster(getRootPane()));
        ctx.navigator = this;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(26, 30, 26, 30));
        main.add(buildHeader(), BorderLayout.NORTH);

        content.setOpaque(false);
        views[0] = new DashboardView(ctx);
        ticketsView = new TicketsView(ctx);
        views[1] = ticketsView;
        views[2] = new AddTicketView(ctx);
        views[3] = new StatisticsView(ctx);
        for (int i = 0; i < views.length; i++) {
            content.add((Component) views[i], viewNames[i]);
        }
        main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        service.addChangeListener(this::refreshAll);
        Timer ticker = new Timer(30000, e -> refreshAll());   // keeps "waiting for" times fresh
        ticker.start();
        Timer clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        updateClock();
        showView(AppContext.DASHBOARD);
    }

    // ------------------------------------------------------------------ navigation

    @Override
    public void showView(String name) {
        currentView = name;
        for (int i = 0; i < viewNames.length; i++) {
            boolean on = viewNames[i].equals(name);
            nav[i].setActive(on);
            if (on) {
                pageTitle.setText(titles[i]);
                pageSubtitle.setText(subtitles[i]);
                views[i].refresh();
            }
        }
        cards.show(content, name);
    }

    @Override
    public void showTicket(int ticketId) {
        showView(AppContext.TICKETS);
        ticketsView.selectTicket(ticketId);
    }

    String currentView() { return currentView; }
    AppContext context() { return ctx; }

    private void refreshAll() {
        for (View v : views) {
            v.refresh();
        }
        sideWaiting.setText(service.waitingCount() + " waiting");
        sideUrgent.setText(service.urgentCount() + " urgent  |  " + service.regularCount() + " regular");
    }

    private void updateClock() {
        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy   HH:mm")));
    }

    // ------------------------------------------------------------------ pieces

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(250, 100));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(26, 18, 22, 18));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JComponent logo = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(40, 40); }
            @Override protected void paintComponent(Graphics g) {
                g.drawImage(logoImage(40), 0, 0, null);
            }
        };
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel app = new JLabel("SupportDesk");
        app.setFont(Theme.font(Font.BOLD, 18f));
        app.setForeground(Color.WHITE);
        JLabel tag = new JLabel("Ticket system");
        tag.setFont(Theme.font(Font.PLAIN, 12f));
        tag.setForeground(new Color(0x94A3B8));
        names.add(app);
        names.add(tag);
        brand.add(logo, BorderLayout.WEST);
        brand.add(names, BorderLayout.CENTER);
        side.add(brand);
        side.add(Box.createVerticalStrut(34));

        JLabel menu = new JLabel("MENU");
        menu.setFont(Theme.font(Font.BOLD, 11f));
        menu.setForeground(new Color(0x64748B));
        menu.setBorder(new EmptyBorder(0, 6, 0, 0));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(menu);
        side.add(Box.createVerticalStrut(10));

        Icons.Kind[] icons = {Icons.Kind.DASHBOARD, Icons.Kind.TICKETS, Icons.Kind.ADD, Icons.Kind.STATS};
        String[] labels = {"Dashboard", "Tickets", "Add ticket", "Statistics"};
        for (int i = 0; i < nav.length; i++) {
            final String target = viewNames[i];
            nav[i] = new ModernButton(labels[i], ModernButton.Style.NAV).icon(icons[i]);
            nav[i].setName("nav-" + target);
            nav[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            nav[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            nav[i].addActionListener(e -> showView(target));
            side.add(nav[i]);
            side.add(Box.createVerticalStrut(6));
        }
        side.add(Box.createVerticalGlue());

        RoundedPanel status = new RoundedPanel(16, Theme.SIDEBAR_HOVER, null);
        status.setLayout(new BoxLayout(status, BoxLayout.Y_AXIS));
        status.setBorder(new EmptyBorder(14, 16, 14, 16));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        status.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        JLabel cap = new JLabel("QUEUE STATUS");
        cap.setFont(Theme.font(Font.BOLD, 11f));
        cap.setForeground(new Color(0x64748B));
        sideWaiting.setFont(Theme.font(Font.BOLD, 20f));
        sideWaiting.setForeground(Color.WHITE);
        sideWaiting.setName("sidebarWaiting");
        sideUrgent.setFont(Theme.font(Font.PLAIN, 12.5f));
        sideUrgent.setForeground(new Color(0x94A3B8));
        sideUrgent.setName("sidebarUrgent");
        status.add(cap);
        status.add(Box.createVerticalStrut(4));
        status.add(sideWaiting);
        status.add(sideUrgent);
        side.add(status);
        refreshSidebarText();
        return side;
    }

    private void refreshSidebarText() {
        sideWaiting.setText(service.waitingCount() + " waiting");
        sideUrgent.setText(service.urgentCount() + " urgent  |  " + service.regularCount() + " regular");
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitle.setFont(Theme.font(Font.BOLD, 27f));
        pageTitle.setForeground(Theme.TEXT);
        pageTitle.setName("pageTitle");
        pageSubtitle.setFont(Theme.font(Font.PLAIN, 14f));
        pageSubtitle.setForeground(Theme.MUTED);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(pageSubtitle);
        header.add(titles, BorderLayout.WEST);
        clock.setFont(Theme.font(Font.PLAIN, 13f));
        clock.setForeground(Theme.MUTED);
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(8, 0, 0, 0));
        right.add(clock, BorderLayout.NORTH);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    /** Draws the app logo (rounded gradient square with a ticket glyph). */
    static BufferedImage logoImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.quality(g);
        g.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, size, size, Theme.VIOLET));
        g.fillRoundRect(0, 0, size - 1, size - 1, size / 3, size / 3);
        Icons.draw(Icons.Kind.TICKETS, g, size / 5, size / 5, size * 3 / 5, Color.WHITE);
        g.dispose();
        return img;
    }
}
