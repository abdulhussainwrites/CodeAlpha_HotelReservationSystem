import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Hotel Reservation System (GUI version) - built with Java Swing.
 * Uses the same Hotel, Reservation and HotelStorage classes as the console version,
 * so both versions share the same hotel_data.txt file.
 *
 * Tabs: Book a Room | Manage Booking | All Bookings | Room Status
 */
public class HotelGUI extends JFrame {

    private static final String DATA_FILE = "hotel_data.txt";

    private static final Color GREEN = new Color(0, 140, 0);
    private static final Color BLUE = new Color(0, 90, 200);
    private static final Color RED = new Color(200, 0, 0);
    private static final Color ORANGE = new Color(200, 100, 0);
    private static final Color GREY = new Color(120, 120, 120);

    private final Hotel hotel;

    // Header
    private final JLabel titleLabel = new JLabel();
    private final JLabel occupancyLabel = new JLabel();
    private final JLabel activeLabel = new JLabel();
    private final JLabel revenueLabel = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");

    // Tab 1: search and book
    private final JSpinner checkInSpinner = createDateSpinner(LocalDate.now());
    private final JSpinner checkOutSpinner = createDateSpinner(LocalDate.now().plusDays(1));
    private final JSpinner guestsSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 4, 1));
    private final JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"Any", "Standard", "Deluxe", "Suite"});
    private final DefaultTableModel roomsModel =
            createModel("Room", "Category", "Sleeps", "Price / night", "Total (incl. tax)", "Features");
    private final JTable roomsTable = new JTable(roomsModel);
    private final JLabel searchSummary = new JLabel("Choose your dates and click Search.");
    private LocalDate searchIn;
    private LocalDate searchOut;
    private int searchGuests;

    // Tab 2: manage booking
    private final JTextField lookupField = new JTextField(18);
    private final DefaultTableModel manageModel = createReservationModel();
    private final JTable manageTable = new JTable(manageModel);

    // Tab 3: all bookings
    private final DefaultTableModel allModel = createReservationModel();
    private final JTable allTable = new JTable(allModel);

    // Tab 4: room status
    private final JSpinner statusDateSpinner = createDateSpinner(LocalDate.now());
    private final DefaultTableModel statusModel = createModel("Room", "Category", "Status", "Guest", "Booking ID");
    private final JTable statusTable = new JTable(statusModel);
    private final JLabel statusSummary = new JLabel(" ");

    public HotelGUI(Hotel hotel) {
        super(Hotel.NAME + " - Reservation System");
        this.hotel = hotel;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book a Room", buildBookTab());
        tabs.addTab("Manage Booking", buildManageTab());
        tabs.addTab("All Bookings", buildAllTab());
        tabs.addTab("Room Status", buildStatusTab());
        add(tabs, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);

        styleTables();
        refreshAll();
        setStatus("Welcome! Pick your dates, search for rooms and book. Payments here are simulated.");
    }

    // ---------- Building the screen ----------

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        titleLabel.setText(Hotel.NAME);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        for (JLabel label : new JLabel[]{occupancyLabel, activeLabel, revenueLabel}) {
            label.setFont(new Font("SansSerif", Font.BOLD, 14));
            label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            stats.add(label);
        }
        panel.add(stats, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBookTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.add(new JLabel("Check-in:"));
        controls.add(checkInSpinner);
        controls.add(new JLabel("Check-out:"));
        controls.add(checkOutSpinner);
        controls.add(new JLabel("Guests:"));
        controls.add(guestsSpinner);
        controls.add(new JLabel("Room type:"));
        controls.add(categoryCombo);
        JButton search = new JButton("Search Rooms");
        search.addActionListener(e -> onSearch());
        controls.add(search);
        panel.add(controls, BorderLayout.NORTH);

        // If check-out is not after check-in, move it to the next day
        checkInSpinner.addChangeListener(e -> {
            LocalDate in = toLocalDate(checkInSpinner);
            if (!toLocalDate(checkOutSpinner).isAfter(in)) {
                setSpinnerDate(checkOutSpinner, in.plusDays(1));
            }
        });

        roomsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(roomsTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(searchSummary, BorderLayout.CENTER);
        JButton book = new JButton("Book Selected Room");
        book.addActionListener(e -> onBookSelected());
        bottom.add(book, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildManageTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.add(new JLabel("Booking ID (e.g. BK1001) or phone number:"));
        controls.add(lookupField);
        JButton find = new JButton("Find");
        find.addActionListener(e -> runLookup(true));
        lookupField.addActionListener(e -> runLookup(true));
        controls.add(find);
        panel.add(controls, BorderLayout.NORTH);

        manageTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(manageTable), BorderLayout.CENTER);
        panel.add(buildReservationButtons(manageTable, manageModel), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAllTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        allTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(allTable), BorderLayout.CENTER);
        panel.add(buildReservationButtons(allTable, allModel), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReservationButtons(JTable table, DefaultTableModel model) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton details = new JButton("View Details");
        JButton cancel = new JButton("Cancel Booking");
        details.addActionListener(e -> {
            Reservation r = getSelectedReservation(table, model);
            if (r != null) {
                showDetails(r, "Booking " + r.getId());
            }
        });
        cancel.addActionListener(e -> {
            Reservation r = getSelectedReservation(table, model);
            if (r != null) {
                cancelReservation(r);
            }
        });
        buttons.add(details);
        buttons.add(cancel);
        return buttons;
    }

    private JPanel buildStatusTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.add(new JLabel("Night of:"));
        controls.add(statusDateSpinner);
        JButton show = new JButton("Show");
        show.addActionListener(e -> refreshStatus());
        statusDateSpinner.addChangeListener(e -> refreshStatus());
        controls.add(show);
        panel.add(controls, BorderLayout.NORTH);

        panel.add(new JScrollPane(statusTable), BorderLayout.CENTER);
        statusSummary.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        panel.add(statusSummary, BorderLayout.SOUTH);
        return panel;
    }

    private void styleTables() {
        for (JTable table : new JTable[]{roomsTable, manageTable, allTable, statusTable}) {
            table.setRowHeight(26);
            table.getTableHeader().setReorderingAllowed(false);
        }
        roomsTable.getColumnModel().getColumn(5).setPreferredWidth(320);
        for (int col = 3; col <= 4; col++) {
            roomsTable.getColumnModel().getColumn(col).setCellRenderer(new StatusRenderer(false));
        }

        for (JTable table : new JTable[]{manageTable, allTable}) {
            table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer(false));   // nights
            table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer(false));   // total
            table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer(true));    // status
        }
        statusTable.getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer(true));
    }

    // ---------- Searching and booking ----------

    private void onSearch() {
        LocalDate in = toLocalDate(checkInSpinner);
        LocalDate out = toLocalDate(checkOutSpinner);
        try {
            hotel.validateStay(in, out, LocalDate.now());
        } catch (BookingException e) {
            showError(e.getMessage());
            return;
        }
        searchIn = in;
        searchOut = out;
        searchGuests = ((Number) guestsSpinner.getValue()).intValue();
        refreshSearchResults();

        if (roomsModel.getRowCount() == 0) {
            setStatus("No rooms are available for those dates. Try other dates or another room type.");
        } else {
            roomsTable.setRowSelectionInterval(0, 0);
            setStatus("Select a room and click \"Book Selected Room\".");
        }
    }

    /** Re-runs the last search so the list always shows the rooms that are really free. */
    private void refreshSearchResults() {
        roomsModel.setRowCount(0);
        if (searchIn == null) {
            return;
        }
        RoomCategory category = categoryFromCombo();
        List<Room> rooms = hotel.findAvailableRooms(searchIn, searchOut, searchGuests, category);
        int nights = (int) ChronoUnit.DAYS.between(searchIn, searchOut);

        for (Room room : rooms) {
            double subtotal = Format.round2(room.getPricePerNight() * nights);
            double total = Format.round2(subtotal + Format.round2(subtotal * Reservation.TAX_RATE));
            roomsModel.addRow(new Object[]{room.getNumber(), room.getCategory().getLabel(), room.getCapacity(),
                    Format.money(room.getPricePerNight()), Format.money(total), room.getCategory().getFeatures()});
        }
        searchSummary.setText(rooms.size() + " room(s) available  |  " + Format.date(searchIn) + " to "
                + Format.date(searchOut) + "  |  " + nights + " night(s)  |  " + searchGuests + " guest(s)");
    }

    private RoomCategory categoryFromCombo() {
        int index = categoryCombo.getSelectedIndex();
        return index <= 0 ? null : RoomCategory.values()[index - 1];
    }

    private void onBookSelected() {
        if (searchIn == null) {
            showError("Please search for rooms first.");
            return;
        }
        int row = roomsTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a room in the table first.");
            return;
        }
        Room room = hotel.findRoom((Integer) roomsModel.getValueAt(row, 0));
        openBookingDialog(room);
    }

    /** Asks for the guest details and payment, then books. The form stays open if something is wrong. */
    private void openBookingDialog(Room room) {
        int nights = (int) ChronoUnit.DAYS.between(searchIn, searchOut);
        double subtotal = Format.round2(room.getPricePerNight() * nights);
        double tax = Format.round2(subtotal * Reservation.TAX_RATE);

        JTextField nameField = new JTextField(22);
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<PaymentMethod> methodCombo = new JComboBox<>(PaymentMethod.values());
        JTextField cardField = new JTextField();
        JTextField expiryField = new JTextField();
        JPasswordField cvvField = new JPasswordField();
        JTextField upiField = new JTextField();

        // Only the fields needed for the chosen payment method are enabled
        Runnable updateFields = () -> {
            PaymentMethod method = (PaymentMethod) methodCombo.getSelectedItem();
            cardField.setEnabled(method == PaymentMethod.CARD);
            expiryField.setEnabled(method == PaymentMethod.CARD);
            cvvField.setEnabled(method == PaymentMethod.CARD);
            upiField.setEnabled(method == PaymentMethod.UPI);
        };
        methodCombo.addActionListener(e -> updateFields.run());
        updateFields.run();

        JPanel panel = new JPanel(new GridBagLayout());
        JLabel summary = new JLabel("<html><b>Room " + room.getNumber() + " (" + room.getCategory().getLabel()
                + ")</b> - " + nights + " night(s), " + Format.date(searchIn) + " to " + Format.date(searchOut)
                + "<br>Subtotal " + Format.money(subtotal) + "  +  Tax " + Format.money(tax)
                + "  =  <b>Total " + Format.money(subtotal + tax) + "</b></html>");
        addRow(panel, 0, null, summary);
        addRow(panel, 1, "Full name:", nameField);
        addRow(panel, 2, "Phone:", phoneField);
        addRow(panel, 3, "Email:", emailField);
        addRow(panel, 4, "Payment method:", methodCombo);
        addRow(panel, 5, "Card number:", cardField);
        addRow(panel, 6, "Expiry (MM/YY):", expiryField);
        addRow(panel, 7, "CVV:", cvvField);
        addRow(panel, 8, "UPI id:", upiField);
        JLabel hint = new JLabel("Payment is simulated. Demo card: 4242 4242 4242 4242, any future expiry, any CVV.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        addRow(panel, 9, null, hint);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, panel, "Book Room " + room.getNumber(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            if (!Validator.isValidName(name)) {
                showError("Please enter a valid name (letters only, 2-50 characters).");
                continue;
            }
            if (!Validator.isValidPhone(phone)) {
                showError("Please enter a valid phone number (10-13 digits).");
                continue;
            }
            if (!Validator.isValidEmail(email)) {
                showError("Please enter a valid email like name@example.com.");
                continue;
            }

            PaymentMethod method = (PaymentMethod) methodCombo.getSelectedItem();
            PaymentRequest request;
            if (method == PaymentMethod.CARD) {
                request = PaymentRequest.card(cardField.getText(), expiryField.getText(), new String(cvvField.getPassword()));
            } else if (method == PaymentMethod.UPI) {
                request = PaymentRequest.upi(upiField.getText());
            } else {
                request = PaymentRequest.payAtHotel();
            }

            try {
                Reservation reservation = hotel.book(new Guest(name, phone, email), room.getNumber(),
                        searchIn, searchOut, searchGuests, request);
                autoSave();
                refreshAll();
                setStatus("Booking " + reservation.getId() + " confirmed for room " + room.getNumber() + ".");
                showDetails(reservation, "Booking confirmed!");
                return;
            } catch (BookingException e) {
                showError(e.getMessage());   // the form opens again with the same values
            }
        }
    }

    private static void addRow(JPanel panel, int row, String label, Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        if (label == null) {
            c.gridx = 0;
            c.gridwidth = 2;
            panel.add(field, c);
            return;
        }
        c.gridx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(field, c);
    }

    // ---------- Viewing and cancelling ----------

    private void runLookup(boolean showErrors) {
        String text = lookupField.getText().trim();
        manageModel.setRowCount(0);
        if (text.isEmpty()) {
            return;
        }

        List<Reservation> found = new java.util.ArrayList<>();
        if (text.matches("(?i)bk\\d+")) {
            Reservation r = hotel.findById(text);
            if (r != null) {
                found.add(r);
            }
        } else {
            found = hotel.findByPhone(text);
        }

        LocalDate today = LocalDate.now();
        for (Reservation r : found) {
            manageModel.addRow(reservationRow(r, today));
        }
        if (found.isEmpty() && showErrors) {
            showError("No booking found. Type a booking ID like BK1001 or the full phone number used for the booking.");
        } else if (!found.isEmpty()) {
            manageTable.setRowSelectionInterval(0, 0);
        }
    }

    private void cancelReservation(Reservation reservation) {
        LocalDate today = LocalDate.now();
        if (reservation.isCancelled()) {
            showError("This booking is already cancelled.");
            return;
        }
        if (today.isAfter(reservation.getCheckIn())) {
            showError("The stay has already started, so it can no longer be cancelled.");
            return;
        }

        int percent = hotel.getRefundPercent(reservation, today);
        double refund = hotel.getRefundAmount(reservation, today);
        String message = "Cancel booking " + reservation.getId() + " (room " + reservation.getRoomNumber() + ")?\n\n"
                + "Policy: 100% refund up to 2 days before check-in, 50% one day before, none on the day.\n"
                + "Refund if you cancel now: " + percent + "% = " + Format.money(refund);

        int answer = JOptionPane.showConfirmDialog(this, message, "Cancel Booking", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            double refunded = hotel.cancel(reservation.getId(), today);
            autoSave();
            refreshAll();
            setStatus("Booking " + reservation.getId() + " cancelled. Refund: " + Format.money(refunded));
            JOptionPane.showMessageDialog(this, "Booking " + reservation.getId() + " is cancelled.\nRefund: "
                    + Format.money(refunded), "Cancelled", JOptionPane.INFORMATION_MESSAGE);
        } catch (BookingException e) {
            showError(e.getMessage());
        }
    }

    private void showDetails(Reservation reservation, String title) {
        JTextArea area = new JTextArea(reservation.getDetailsText(LocalDate.now()));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(470, 440));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    private Reservation getSelectedReservation(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a booking in the table first.");
            return null;
        }
        return hotel.findById((String) model.getValueAt(row, 0));
    }

    // ---------- Refreshing what is shown ----------

    private void refreshAll() {
        refreshHeader();
        refreshAllBookings();
        runLookup(false);
        refreshSearchResults();
        refreshStatus();
    }

    private void refreshHeader() {
        LocalDate today = LocalDate.now();
        occupancyLabel.setText("Tonight: " + hotel.countOccupied(today) + " of " + hotel.getRooms().size()
                + " rooms occupied");
        activeLabel.setText("Active bookings: " + hotel.countActiveBookings(today));
        revenueLabel.setText("Revenue: " + Format.money(hotel.getRevenue()));
    }

    private void refreshAllBookings() {
        LocalDate today = LocalDate.now();
        allModel.setRowCount(0);
        for (Reservation r : hotel.getReservations()) {
            allModel.addRow(reservationRow(r, today));
        }
    }

    private void refreshStatus() {
        LocalDate date = toLocalDate(statusDateSpinner);
        statusModel.setRowCount(0);
        for (Room room : hotel.getRooms()) {
            Reservation r = hotel.getReservationOn(room, date);
            statusModel.addRow(new Object[]{room.getNumber(), room.getCategory().getLabel(),
                    r == null ? "Available" : "Occupied",
                    r == null ? "-" : r.getGuest().getName(),
                    r == null ? "-" : r.getId()});
        }
        int occupied = hotel.countOccupied(date);
        statusSummary.setText("Night of " + Format.date(date) + ":  " + occupied + " of " + hotel.getRooms().size()
                + " rooms occupied (" + Math.round(occupied * 100.0 / hotel.getRooms().size()) + "%)");
    }

    private Object[] reservationRow(Reservation r, LocalDate today) {
        return new Object[]{r.getId(), r.getGuest().getName(), r.getRoomNumber(), Format.date(r.getCheckIn()),
                Format.date(r.getCheckOut()), r.getNights(), Format.money(r.getTotal()), r.getDisplayStatus(today)};
    }

    // ---------- Small helpers ----------

    private static DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // the user cannot type into table cells
            }
        };
    }

    private static DefaultTableModel createReservationModel() {
        return createModel("ID", "Guest", "Room", "Check-in", "Check-out", "Nights", "Total", "Status");
    }

    private static JSpinner createDateSpinner(LocalDate initial) {
        SpinnerDateModel model = new SpinnerDateModel(toDate(initial), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));
        return spinner;
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static void setSpinnerDate(JSpinner spinner, LocalDate date) {
        spinner.setValue(toDate(date));
    }

    private void autoSave() {
        try {
            HotelStorage.save(DATA_FILE, hotel);
        } catch (IOException e) {
            showError("Could not save data: " + e.getMessage());
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Oops", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Table cell renderer: right-aligned numbers and coloured statuses ----------

    private static class StatusRenderer extends DefaultTableCellRenderer {
        private final boolean coloured;

        StatusRenderer(boolean coloured) {
            this.coloured = coloured;
            setHorizontalAlignment(coloured ? SwingConstants.CENTER : SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (coloured && !isSelected) {
                switch (String.valueOf(value)) {
                    case "Upcoming":
                    case "Available":
                        c.setForeground(GREEN);
                        break;
                    case "In stay":
                        c.setForeground(BLUE);
                        break;
                    case "Occupied":
                        c.setForeground(ORANGE);
                        break;
                    case "Cancelled":
                        c.setForeground(RED);
                        break;
                    case "Completed":
                        c.setForeground(GREY);
                        break;
                    default:
                        c.setForeground(table.getForeground());
                }
            }
            return c;
        }
    }

    // ---------- Start the app ----------

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look
        }

        SwingUtilities.invokeLater(() -> {
            Hotel hotel = new Hotel();

            boolean loaded = false;
            try {
                loaded = HotelStorage.load(DATA_FILE, hotel);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load saved data: " + e.getMessage());
            }

            if (!loaded) {
                int answer = JOptionPane.showConfirmDialog(null,
                        "First run! Load a few demo bookings so you can try everything?",
                        Hotel.NAME, JOptionPane.YES_NO_OPTION);
                if (answer == JOptionPane.YES_OPTION) {
                    hotel.seedSampleData(LocalDate.now());
                }
                try {
                    HotelStorage.save(DATA_FILE, hotel);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(null, "Could not save data: " + e.getMessage());
                }
            }

            new HotelGUI(hotel).setVisible(true);
        });
    }
}
