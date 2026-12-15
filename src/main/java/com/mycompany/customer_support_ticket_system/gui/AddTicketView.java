package com.mycompany.customer_support_ticket_system.gui;

import com.mycompany.customer_support_ticket_system.Priority;
import com.mycompany.customer_support_ticket_system.Ticket;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** The Add Ticket screen: a validated form plus a live preview of where the ticket will land. */
class AddTicketView extends JPanel implements View {
    private static final int MAX_NAME = 60;
    private static final int MAX_DESCRIPTION = 300;

    private final AppContext ctx;
    private final ModernTextField name = new ModernTextField();
    private final ModernTextArea description = new ModernTextArea(5);
    private final JLabel nameError = errorLabel("addNameError");
    private final JLabel descError = errorLabel("addDescError");
    private final JLabel counter = new JLabel("0 / " + MAX_DESCRIPTION);
    private final ModernTextField flight = new ModernTextField();
    private final ModernTextField destination = new ModernTextField();
    private final ModernTextField travelDate = new ModernTextField();
    private final ModernTextField bookingRef = new ModernTextField();
    private final JLabel flightError = errorLabel("addFlightError");
    private final JLabel destError = errorLabel("addDestError");
    private final JLabel dateError = errorLabel("addDateError");
    private final JLabel refError = errorLabel("addRefError");
    private final PriorityOption[] options = new PriorityOption[3];
    private Priority selected = Priority.NORMAL;

    private final JLabel previewPosition = new JLabel("#1");
    private final JLabel previewText = new JLabel(" ");
    private final JLabel previewQueue = new JLabel(" ");
    private final JLabel previewCounts = new JLabel(" ");
    private final RoundedPanel banner = new RoundedPanel(14, Theme.SUCCESS_SOFT, new Color(0xBBF7D0));
    private final JLabel bannerText = new JLabel(" ");
    private Integer lastCreatedId;

    AddTicketView(AppContext ctx) {
        this.ctx = ctx;
        setOpaque(false);
        setName("addView");
        setLayout(new BorderLayout());

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;
        gc.gridx = 0;
        gc.weightx = 1;
        gc.insets = new java.awt.Insets(0, 0, 0, 18);
        columns.add(buildForm(), gc);
        gc.gridx = 1;
        gc.weightx = 0;
        gc.insets = new java.awt.Insets(0, 0, 0, 0);
        columns.add(buildPreview(), gc);

        JPanel wrap = new VerticalList(new BorderLayout());
        wrap.add(columns, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ScrollStyle.apply(sp);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    private JComponent buildForm() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(26, 28, 28, 28));

        card.add(left(heading("Create a new ticket", 20f, Theme.TEXT)));
        card.add(Box.createVerticalStrut(4));
        card.add(left(heading("Tell us who needs help and how urgent it is.", 13.5f, Theme.MUTED, Font.PLAIN)));
        card.add(Box.createVerticalStrut(22));

        // success banner (hidden until a ticket has been created)
        banner.setLayout(new BorderLayout(10, 0));
        banner.setBorder(new EmptyBorder(10, 16, 10, 12));
        bannerText.setFont(Theme.font(Font.BOLD, 13.5f));
        bannerText.setForeground(new Color(0x166534));
        bannerText.setName("addBannerText");
        ModernButton view = new ModernButton("View ticket", ModernButton.Style.SUCCESS);
        view.setName("addViewTicket");
        view.addActionListener(e -> {
            if (lastCreatedId != null) {
                ctx.navigator.showTicket(lastCreatedId);
            }
        });
        banner.add(bannerText, BorderLayout.CENTER);
        banner.add(view, BorderLayout.EAST);
        banner.setVisible(false);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        card.add(banner);
        card.add(Box.createVerticalStrut(16));

        card.add(left(fieldLabel("Customer name")));
        card.add(Box.createVerticalStrut(6));
        name.setName("addName");
        name.setPlaceholder("e.g. Ahmed Mostafa");
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.addActionListener(e -> description.area.requestFocusInWindow());
        name.getDocument().addDocumentListener(clearOnType(() -> clearError(nameError, () -> name.setInvalid(false))));
        card.add(name);
        card.add(left(nameError));
        card.add(Box.createVerticalStrut(14));

        card.add(Box.createVerticalStrut(12));
        JLabel flightHeading = heading("FLIGHT DETAILS", 11f, Theme.SUBTLE);
        card.add(left(flightHeading));
        card.add(Box.createVerticalStrut(8));
        flight.setName("addFlight");
        flight.setPlaceholder("e.g. MS985");
        flight.getDocument().addDocumentListener(clearOnType(() -> clearError(flightError, () -> flight.setInvalid(false))));
        bookingRef.setName("addRef");
        bookingRef.setPlaceholder("e.g. K7M2QP");
        bookingRef.getDocument().addDocumentListener(clearOnType(() -> clearError(refError, () -> bookingRef.setInvalid(false))));
        destination.setName("addDestination");
        destination.setPlaceholder("e.g. Dubai");
        destination.getDocument().addDocumentListener(clearOnType(() -> clearError(destError, () -> destination.setInvalid(false))));
        travelDate.setName("addDate");
        travelDate.setPlaceholder("YYYY-MM-DD");
        travelDate.getDocument().addDocumentListener(clearOnType(() -> clearError(dateError, () -> travelDate.setInvalid(false))));
        card.add(row(column("Flight number", flight, flightError),
                column("Booking reference", bookingRef, refError)));
        card.add(Box.createVerticalStrut(8));
        card.add(row(column("Destination", destination, destError),
                column("Travel date", travelDate, dateError)));
        card.add(Box.createVerticalStrut(12));

        card.add(left(fieldLabel("Issue description")));
        card.add(Box.createVerticalStrut(6));
        description.area.setName("addDesc");
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        description.area.getDocument().addDocumentListener(clearOnType(() -> {
            clearError(descError, () -> description.setInvalid(false));
            counter.setText(description.area.getText().length() + " / " + MAX_DESCRIPTION);
        }));
        card.add(description);
        JPanel descFooter = new JPanel(new BorderLayout());
        descFooter.setOpaque(false);
        descFooter.setAlignmentX(Component.LEFT_ALIGNMENT);
        descFooter.add(descError, BorderLayout.WEST);
        counter.setFont(Theme.font(Font.PLAIN, 12f));
        counter.setForeground(Theme.SUBTLE);
        descFooter.add(counter, BorderLayout.EAST);
        descFooter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        card.add(descFooter);
        card.add(Box.createVerticalStrut(14));

        card.add(left(fieldLabel("Priority")));
        card.add(Box.createVerticalStrut(8));
        JPanel opts = new JPanel(new GridLayout(1, 3, 12, 0));
        opts.setOpaque(false);
        opts.setAlignmentX(Component.LEFT_ALIGNMENT);
        opts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        String[] subtitles = {"Urgent queue, served first", "Urgent queue, after critical", "Regular queue, first come first served"};
        Priority[] ps = Priority.values();
        for (int i = 0; i < 3; i++) {
            options[i] = new PriorityOption(ps[i], subtitles[i]);
            opts.add(options[i]);
        }
        card.add(opts);
        card.add(Box.createVerticalStrut(24));

        ModernButton submit = new ModernButton("Create ticket", ModernButton.Style.PRIMARY).icon(Icons.Kind.ADD);
        submit.setName("addSubmit");
        submit.addActionListener(e -> submit());
        ModernButton clear = new ModernButton("Clear form", ModernButton.Style.SECONDARY);
        clear.setName("addClear");
        clear.addActionListener(e -> clearForm());
        card.add(Rows.left(10, submit, clear));
        card.add(Box.createVerticalGlue());
        select(Priority.NORMAL);
        return card;
    }

    private JComponent buildPreview() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, Theme.BORDER);
        card.setPreferredSize(new Dimension(330, 300));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(26, 26, 26, 26));

        card.add(left(heading("Where will it go?", 17f, Theme.TEXT)));
        card.add(Box.createVerticalStrut(4));
        card.add(left(heading("A live preview based on the queue right now.", 12.5f, Theme.MUTED, Font.PLAIN)));
        card.add(Box.createVerticalStrut(22));

        previewPosition.setFont(Theme.font(Font.BOLD, 44f));
        previewPosition.setForeground(Theme.PRIMARY);
        previewPosition.setName("addPrediction");
        card.add(left(previewPosition));
        previewText.setFont(Theme.font(Font.PLAIN, 14f));
        previewText.setForeground(Theme.TEXT);
        card.add(left(previewText));
        card.add(Box.createVerticalStrut(14));
        previewQueue.setFont(Theme.font(Font.BOLD, 13f));
        card.add(left(previewQueue));
        card.add(Box.createVerticalStrut(22));

        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDER);
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        sep.setOpaque(false);
        sep.setPreferredSize(new Dimension(10, 1));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(16));
        previewCounts.setFont(Theme.font(Font.PLAIN, 13f));
        previewCounts.setForeground(Theme.MUTED);
        card.add(left(previewCounts));
        card.add(Box.createVerticalStrut(10));
        card.add(left(heading("Urgent tickets are always served before regular ones. "
                + "Within a level, the earliest ticket goes first.", 12.5f, Theme.SUBTLE, Font.PLAIN, 236)));
        card.add(Box.createVerticalGlue());
        return card;
    }

    private void select(Priority p) {
        selected = p;
        for (PriorityOption o : options) {
            if (o != null) {
                o.setSelected(o.priority == p);
            }
        }
        if (previewPosition != null && ctx != null) {
            refresh();
        }
    }

    private void submit() {
        String n = name.getText().trim();
        String d = description.area.getText().trim();
        boolean ok = true;
        if (n.isEmpty()) {
            showError(nameError, "Please enter the customer's name.");
            name.setInvalid(true);
            ok = false;
        } else if (n.length() > MAX_NAME) {
            showError(nameError, "Name must be " + MAX_NAME + " characters or fewer.");
            name.setInvalid(true);
            ok = false;
        }
        if (d.isEmpty()) {
            showError(descError, "Please describe the issue.");
            description.setInvalid(true);
            ok = false;
        } else if (d.length() > MAX_DESCRIPTION) {
            showError(descError, "Description must be " + MAX_DESCRIPTION + " characters or fewer.");
            description.setInvalid(true);
            ok = false;
        }
        String fl = flight.getText().trim();
        if (fl.isEmpty()) {
            showError(flightError, "Required");
            flight.setInvalid(true);
            ok = false;
        }
        String ref = bookingRef.getText().trim();
        if (ref.isEmpty()) {
            showError(refError, "Required");
            bookingRef.setInvalid(true);
            ok = false;
        }
        String dest = destination.getText().trim();
        if (dest.isEmpty()) {
            showError(destError, "Required");
            destination.setInvalid(true);
            ok = false;
        }
        String dateText = travelDate.getText().trim();
        LocalDate date = null;
        if (dateText.isEmpty()) {
            showError(dateError, "Required");
            travelDate.setInvalid(true);
            ok = false;
        } else {
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException ex) {
                showError(dateError, "Use YYYY-MM-DD");
                travelDate.setInvalid(true);
                ok = false;
            }
        }
        if (!ok) {
            ctx.toaster.error("Please fix the highlighted fields.");
            return;
        }
        try {
            Ticket t = ctx.service.submit(n, d, selected, fl, dest, date, ref);
            lastCreatedId = t.getId();
            int pos = ctx.service.positionOf(t.getId());
            bannerText.setText("Ticket #" + t.getId() + " created - position " + pos + " in line");
            banner.setVisible(true);
            ctx.toaster.success("Ticket #" + t.getId() + " created for " + t.getCustomerName());
            name.setText("");
            description.area.setText("");
            clearFlightFields();
            select(Priority.NORMAL);
            name.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            ctx.toaster.error(ex.getMessage());
        }
    }

    private void clearForm() {
        name.setText("");
        description.area.setText("");
        clearFlightFields();
        clearError(nameError, () -> name.setInvalid(false));
        clearError(descError, () -> description.setInvalid(false));
        banner.setVisible(false);
        select(Priority.NORMAL);
    }

    private void clearFlightFields() {
        flight.setText("");
        bookingRef.setText("");
        destination.setText("");
        travelDate.setText("");
        clearError(flightError, () -> flight.setInvalid(false));
        clearError(refError, () -> bookingRef.setInvalid(false));
        clearError(destError, () -> destination.setInvalid(false));
        clearError(dateError, () -> travelDate.setInvalid(false));
    }

    private void showError(JLabel label, String text) {
        label.setText(text);
    }

    private void clearError(JLabel label, Runnable reset) {
        label.setText(" ");
        reset.run();
    }

    /** Where a new ticket of the chosen priority would be placed in the serving order. */
    int predictedPosition(Priority p) {
        Ticket[] waiting = ctx.service.waiting();
        if (!p.isUrgent()) {
            return waiting.length + 1;          // regular tickets go behind everything
        }
        int ahead = 0;
        for (Ticket t : waiting) {
            if (t.getPriority().getLevel() <= p.getLevel()) {
                ahead++;                         // same or higher priority, and earlier arrival
            }
        }
        return ahead + 1;
    }

    @Override
    public void refresh() {
        int pos = predictedPosition(selected);
        previewPosition.setText("#" + pos);
        previewText.setText(pos == 1 ? "It would be served next." : (pos - 1) + " ticket" + (pos == 2 ? "" : "s") + " ahead of it.");
        previewQueue.setText(Theme.queueName(selected) + "  -  " + Theme.label(selected));
        previewQueue.setForeground(Theme.accent(selected));
        previewCounts.setText("Waiting now: " + ctx.service.urgentCount() + " urgent, "
                + ctx.service.regularCount() + " regular");
    }

    private static JLabel errorLabel(String componentName) {
        JLabel l = new JLabel(" ");
        l.setName(componentName);
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        l.setForeground(Theme.DANGER);
        return l;
    }

    private static JLabel fieldLabel(String text) {
        return heading(text, 13f, Theme.TEXT);
    }

    private static JLabel heading(String text, float size, Color color) {
        return heading(text, size, color, Font.BOLD);
    }

    private static JLabel heading(String text, float size, Color color, int style) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel heading(String text, float size, Color color, int style, int width) {
        JLabel l = new JLabel("<html><body style='width:" + width + "px'>" + Theme.html(text) + "</body></html>");
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JComponent column(String label, JComponent input, JLabel error) {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(left(fieldLabel(label)));
        col.add(Box.createVerticalStrut(6));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        col.add(input);
        col.add(left(error));
        return col;
    }

    private static JComponent row(JComponent... columns) {
        JPanel r = new JPanel(new GridLayout(1, columns.length, 14, 0));
        r.setOpaque(false);
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        for (JComponent c : columns) {
            r.add(c);
        }
        return r;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static DocumentListener clearOnType(Runnable r) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    private final class PriorityOption extends RoundedPanel {
        final Priority priority;

        PriorityOption(Priority priority, String subtitle) {
            super(14, Color.WHITE, Theme.BORDER);
            this.priority = priority;
            setName("priority-" + priority.name());
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(14, 16, 14, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel title = heading(Theme.label(priority), 14.5f, Theme.accent(priority));
            JLabel sub = heading(subtitle, 12f, Theme.MUTED, Font.PLAIN, 112);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(title);
            add(Box.createVerticalStrut(4));
            add(sub);
            MouseAdapter click = new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { select(priority); }
            };
            addMouseListener(click);
            title.addMouseListener(click);
            sub.addMouseListener(click);
        }

        void setSelected(boolean on) {
            setFill(on ? Theme.soft(priority) : Color.WHITE);
            setLine(on ? Theme.accent(priority) : Theme.BORDER);
        }
    }
}
