      import javax.swing.*;
import java.awt.*;

/**
 * Main window of the laundry shop app. Each button calls one of the
 * private methods below.
 */
public class LaundryGUI extends JFrame {

    /** Services we offer and their rate per kg, in PHP. */
    private enum Service {
        WASH_DRY_FOLD("Wash-Dry-Fold - PHP 50/kg", 50),
        WASH_ONLY("Wash Only - PHP 35/kg", 35),
        DRY_ONLY("Dry Only - PHP 25/kg", 25);

        final String label;
        final double ratePerKg;

        Service(String label, double ratePerKg) {
            this.label = label;
            this.ratePerKg = ratePerKg;
        }
    }

    private static final double MIN_WEIGHT_KG = 0.1;
    private static final double MAX_WEIGHT_KG = 8;

    private final LaundryManager manager = new LaundryManager();
    private final JTextArea output = new JTextArea(14, 55);

    // ---- Window setup ----

    public LaundryGUI() {
        setTitle("Laundry Service Management System");
        setSize(760, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(createHeading(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 13));
        output.setText(
            "Welcome to the Laundry Service Management System!\n\n"
            + "Register a customer to get started."
        );
    }

    private JLabel createHeading() {
        JLabel heading = new JLabel(
            "LAUNDRY SERVICE MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        return heading;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        panel.add(createButtonPanel(), BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new GridLayout(3, 3, 8, 8));

        addButton(buttons, "Register Customer", this::registerCustomer);
        addButton(buttons, "New Laundry Order", this::newOrder);
        addButton(buttons, "View Orders", this::viewOrders);
        addButton(buttons, "Update Order Status", this::updateStatus);
        addButton(buttons, "Record Payment", this::recordPayment);
        addButton(buttons, "Daily Summary", this::showSummary);
        addButton(buttons, "Cancel Unpaid Order", this::cancelOrder);
        addButton(buttons, "Delete Customer", this::deleteCustomer);

        return buttons;
    }

    private void addButton(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    // ---- Dialog helpers ----

    /** Asks for text. Returns null if the user cancels. */
    private String ask(String message) {
        return JOptionPane.showInputDialog(this, message);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
