import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class SmartParkingManagementSystem extends JFrame {
    private static final int TOTAL_SLOTS = 12;
    private static final double HOURLY_RATE = 50.0; // BDT per hour

    private final ParkingLot parkingLot = new ParkingLot(TOTAL_SLOTS, HOURLY_RATE);
    private final JLabel totalLabel = new JLabel();
    private final JLabel availableLabel = new JLabel();
    private final JLabel occupiedLabel = new JLabel();
    private final JPanel slotPanel = new JPanel(new GridLayout(0, 4, 12, 12));
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Slot", "Vehicle Number", "Type", "Owner", "Entry Time"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable vehicleTable = new JTable(tableModel);
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public SmartParkingManagementSystem() {
        setTitle("Smart Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(18, 18));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
        refreshDashboard();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 45, 70));
        header.setBorder(new EmptyBorder(11, 20, 15, 23));
        JLabel title = new JLabel("SMART PARKING MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel subtitle = new JLabel("Vehicle entry  |  Slot tracking  |  Parking fees  |  Vehicle exit");
        subtitle.setForeground(new Color(205, 218, 232));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JPanel texts = new JPanel(new GridLayout(2, 1, 0, 5));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(subtitle);
        header.add(texts, BorderLayout.WEST);
        return header;
    }

    private JComponent createMainContent() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(0, 20, 0, 20));

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(createStatCard("TOTAL SLOTS", totalLabel, new Color(52, 105, 160)));
        stats.add(createStatCard("AVAILABLE", availableLabel, new Color(31, 145, 105)));
        stats.add(createStatCard("OCCUPIED", occupiedLabel, new Color(207, 125, 45)));

        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);
        JLabel slotsTitle = sectionTitle("Parking Slot Overview");
        slotPanel.setOpaque(false);
        left.add(slotsTitle, BorderLayout.NORTH);
        left.add(slotPanel, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(440, 400));
        right.add(sectionTitle("Currently Parked Vehicles"), BorderLayout.NORTH);
        vehicleTable.setRowHeight(28);
        vehicleTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        vehicleTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(vehicleTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 232)));
        right.add(scroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(left, BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(stats, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel createStatCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 7));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(13, 16, 13, 16)));
        JLabel label = new JLabel(heading);
        label.setForeground(new Color(105, 115, 128));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        value.setForeground(new Color(35, 45, 58));
        value.setFont(new Font("SansSerif", Font.BOLD, 27));
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(new Color(35, 48, 65));
        return label;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 15, 8, 15));
        JButton entryButton = actionButton("+ Register Vehicle", new Color(31, 135, 100));
        JButton exitButton = actionButton("Record Vehicle Exit", new Color(48, 91, 140));
        JButton historyButton = actionButton("View Exit History", new Color(95, 105, 120));
        entryButton.addActionListener(e -> registerVehicle());
        exitButton.addActionListener(e -> recordExit());
        historyButton.addActionListener(e -> showExitHistory());
        footer.add(entryButton);
        footer.add(exitButton);
        footer.add(historyButton);
        return footer;
    }

    private JButton actionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void registerVehicle() {
        if (parkingLot.getAvailableCount() == 0) {
            JOptionPane.showMessageDialog(this, "Sorry, all parking slots are occupied.", "Parking Full", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField numberField = new JTextField();
        JTextField ownerField = new JTextField();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Car", "Motorcycle", "Microbus", "Truck"});
        Object[] fields = {"Vehicle Number (e.g. DHAKA-METRO-GA-1234):", numberField,
                "Owner Name:", ownerField, "Vehicle Type:", typeBox};
        int result = JOptionPane.showConfirmDialog(this, fields, "Register Incoming Vehicle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String number = numberField.getText().trim().toUpperCase();
        String owner = ownerField.getText().trim();
        if (number.isEmpty() || owner.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both vehicle number and owner name.", "Missing Information", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (parkingLot.findActiveVehicle(number) != null) {
            JOptionPane.showMessageDialog(this, "This vehicle is already parked.", "Duplicate Vehicle", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Vehicle vehicle = new Vehicle(number, owner, (String) typeBox.getSelectedItem());
        ParkingRecord record = parkingLot.parkVehicle(vehicle);
        JOptionPane.showMessageDialog(this,
                "Vehicle registered successfully!\nAssigned Slot: " + record.getSlot().getSlotNumber() +
                        "\nEntry Time: " + record.getEntryTime().format(timeFormat),
                "Vehicle Entry Successful", JOptionPane.INFORMATION_MESSAGE);
        refreshDashboard();
    }

    private void recordExit() {
        String number = JOptionPane.showInputDialog(this, "Enter the vehicle number:", "Record Vehicle Exit", JOptionPane.QUESTION_MESSAGE);
        if (number == null) return;
        number = number.trim().toUpperCase();
        ParkingRecord record = parkingLot.findActiveVehicle(number);
        if (record == null) {
            JOptionPane.showMessageDialog(this, "No active parking record found for this vehicle.", "Vehicle Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalDateTime exitTime = LocalDateTime.now();
        double charge = record.calculateCharge(exitTime);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Vehicle: " + record.getVehicle().getVehicleNumber() +
                        "\nSlot: " + record.getSlot().getSlotNumber() +
                        "\nEntry: " + record.getEntryTime().format(timeFormat) +
                        "\nExit: " + exitTime.format(timeFormat) +
                        "\nDuration: " + record.getDurationText(exitTime) +
                        "\nParking Charge: " + String.format("BDT %.2f", charge) +
                        "\n\nConfirm vehicle exit?",
                "Parking Bill", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        parkingLot.completeExit(record, exitTime, charge);
        refreshDashboard();
        JOptionPane.showMessageDialog(this,
                "========== PARKING RECEIPT ==========\n" +
                        "Vehicle: " + record.getVehicle().getVehicleNumber() + "\n" +
                        "Owner: " + record.getVehicle().getOwnerName() + "\n" +
                        "Slot: " + record.getSlot().getSlotNumber() + "\n" +
                        "Duration: " + record.getDurationText(exitTime) + "\n" +
                        "Rate: BDT " + String.format("%.2f/hour", HOURLY_RATE) + "\n" +
                        "TOTAL: BDT " + String.format("%.2f", charge) + "\n" +
                        "=====================================\nThank you!",
                "Exit Recorded", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showExitHistory() {
        List<ParkingRecord> history = parkingLot.getCompletedRecords();
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No vehicle exits have been recorded yet.", "Exit History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] columns = {"Vehicle Number", "Owner", "Slot", "Entry Time", "Exit Time", "Charge (BDT)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (ParkingRecord r : history) {
            model.addRow(new Object[]{r.getVehicle().getVehicleNumber(), r.getVehicle().getOwnerName(),
                    r.getSlot().getSlotNumber(), r.getEntryTime().format(timeFormat),
                    r.getExitTime().format(timeFormat), String.format("%.2f", r.getFinalCharge())});
        }
        JTable historyTable = new JTable(model);
        historyTable.setRowHeight(25);
        JScrollPane pane = new JScrollPane(historyTable);
        pane.setPreferredSize(new Dimension(750, 300));
        JOptionPane.showMessageDialog(this, pane, "Completed Parking Records", JOptionPane.PLAIN_MESSAGE);
    }

    private void refreshDashboard() {
        totalLabel.setText(String.valueOf(parkingLot.getTotalSlots()));
        availableLabel.setText(String.valueOf(parkingLot.getAvailableCount()));
        occupiedLabel.setText(String.valueOf(parkingLot.getOccupiedCount()));
        slotPanel.removeAll();
        for (ParkingSlot slot : parkingLot.getSlots()) {
            JPanel card = new JPanel(new GridLayout(3, 1, 0, 4));
            boolean free = slot.isAvailable();
            card.setBackground(free ? new Color(226, 245, 236) : new Color(255, 239, 224));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(free ? new Color(137, 204, 164) : new Color(230, 178, 125)),
                    new EmptyBorder(12, 8, 12, 8)));
            JLabel slotName = new JLabel("SLOT " + slot.getSlotNumber(), SwingConstants.CENTER);
            slotName.setFont(new Font("SansSerif", Font.BOLD, 15));
            JLabel status = new JLabel(free ? "AVAILABLE" : "OCCUPIED", SwingConstants.CENTER);
            status.setFont(new Font("SansSerif", Font.BOLD, 11));
            status.setForeground(free ? new Color(25, 125, 80) : new Color(175, 95, 35));
            JLabel vehicle = new JLabel(free ? "Ready for parking" : slot.getCurrentRecord().getVehicle().getVehicleNumber(), SwingConstants.CENTER);
            vehicle.setFont(new Font("SansSerif", Font.PLAIN, 10));
            card.add(slotName);
            card.add(status);
            card.add(vehicle);
            slotPanel.add(card);
        }
        tableModel.setRowCount(0);
        for (ParkingRecord r : parkingLot.getActiveRecords()) {
            tableModel.addRow(new Object[]{r.getSlot().getSlotNumber(), r.getVehicle().getVehicleNumber(),
                    r.getVehicle().getVehicleType(), r.getVehicle().getOwnerName(), r.getEntryTime().format(timeFormat)});
        }
        slotPanel.revalidate();
        slotPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartParkingManagementSystem().setVisible(true));
    }
}

// OOP Model 1: Vehicle stores the details of a vehicle.
class Vehicle {
    private final String vehicleNumber;
    private final String ownerName;
    private final String vehicleType;

    public Vehicle(String vehicleNumber, String ownerName, String vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.ownerName = ownerName;
        this.vehicleType = vehicleType;
    }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getOwnerName() { return ownerName; }
    public String getVehicleType() { return vehicleType; }
}

// OOP Model 2: Each parking slot knows whether it is free or occupied.
class ParkingSlot {
    private final int slotNumber;
    private ParkingRecord currentRecord;

    public ParkingSlot(int slotNumber) { this.slotNumber = slotNumber; }
    public int getSlotNumber() { return slotNumber; }
    public boolean isAvailable() { return currentRecord == null; }
    public ParkingRecord getCurrentRecord() { return currentRecord; }
    public void park(ParkingRecord record) {
        if (!isAvailable()) throw new IllegalStateException("Slot is already occupied.");
        currentRecord = record;
    }
    public void release() { currentRecord = null; }
}

// OOP Model 3: A record connects one vehicle to one slot and calculates its fee.
class ParkingRecord {
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double finalCharge;

    public ParkingRecord(Vehicle vehicle, ParkingSlot slot) {
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = LocalDateTime.now();
    }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSlot getSlot() { return slot; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public double getFinalCharge() { return finalCharge; }
    public void close(LocalDateTime exitTime, double charge) { this.exitTime = exitTime; this.finalCharge = charge; }

    // Billing rule: charge for every started hour; minimum charge is one hour.
    public double calculateCharge(LocalDateTime endTime) {
        long minutes = Math.max(1, Duration.between(entryTime, endTime).toMinutes());
        long hours = Math.max(1, (long) Math.ceil(minutes / 60.0));
        return hours * ParkingRateHolder.rate;
    }
    public String getDurationText(LocalDateTime endTime) {
        long minutes = Math.max(0, Duration.between(entryTime, endTime).toMinutes());
        return (minutes / 60) + " hour(s), " + (minutes % 60) + " minute(s)";
    }
}

// OOP Model 4: ParkingLot manages all slots and parking records.
class ParkingLot {
    private final List<ParkingSlot> slots = new ArrayList<>();
    private final List<ParkingRecord> activeRecords = new ArrayList<>();
    private final List<ParkingRecord> completedRecords = new ArrayList<>();

    public ParkingLot(int totalSlots, double hourlyRate) {
        ParkingRateHolder.rate = hourlyRate;
        for (int i = 1; i <= totalSlots; i++) slots.add(new ParkingSlot(i));
    }
    public ParkingRecord parkVehicle(Vehicle vehicle) {
        for (ParkingSlot slot : slots) {
            if (slot.isAvailable()) {
                ParkingRecord record = new ParkingRecord(vehicle, slot);
                slot.park(record);
                activeRecords.add(record);
                return record;
            }
        }
        throw new IllegalStateException("No available parking slot.");
    }
    public ParkingRecord findActiveVehicle(String number) {
        for (ParkingRecord record : activeRecords)
            if (record.getVehicle().getVehicleNumber().equalsIgnoreCase(number)) return record;
        return null;
    }
    public void completeExit(ParkingRecord record, LocalDateTime exitTime, double charge) {
        if (activeRecords.remove(record)) {
            record.close(exitTime, charge);
            record.getSlot().release();
            completedRecords.add(record);
        }
    }
    public int getTotalSlots() { return slots.size(); }
    public int getAvailableCount() {
        int count = 0;
        for (ParkingSlot slot : slots) if (slot.isAvailable()) count++;
        return count;
    }
    public int getOccupiedCount() { return getTotalSlots() - getAvailableCount(); }
    public List<ParkingSlot> getSlots() { return slots; }
    public List<ParkingRecord> getActiveRecords() { return activeRecords; }
    public List<ParkingRecord> getCompletedRecords() { return completedRecords; }
}

// Keeps the selected hourly rate available to the billing model.
class ParkingRateHolder { static double rate = 50.0; }
