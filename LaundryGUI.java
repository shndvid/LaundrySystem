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
    }

    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    /** Lets the user pick a registered customer. Returns null on cancel. */
    private Customer chooseCustomer(String prompt, String title) {
        Customer[] customers = manager.getCustomers().toArray(new Customer[0]);

        return (Customer) JOptionPane.showInputDialog(
            this,
            prompt,
            title,
            JOptionPane.QUESTION_MESSAGE,
            null,
            customers,
            customers[0]
        );
    }

    /**
     * Asks for an order number. Returns null on cancel, or after showing an
     * error if the input isn't a whole number.
     */
    private Integer askOrderNumber(String prompt) {
        String text = ask(prompt);
        if (text == null) return null;

        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            showMessage("Order number must be a whole number.");
            return null;
        }
    }

    // ---- Register customer ----

    private void registerCustomer() {
        String name = ask("CUSTOMER NAME (letters A-Z and spaces only):");
        if (name == null) return;
        name = name.trim();

        if (!Customer.isValidName(name)) {
            showError(
                "INVALID CUSTOMER NAME!\n\n"
                + "Enter letters A-Z and spaces only.\n"
                + "Numbers and punctuation are not allowed.",
                "Name Error"
            );
            return;
        }

        String phone = ask("CONTACT NUMBER (09XXXXXXXXX - exactly 11 digits):");
        if (phone == null) return;
        phone = phone.trim();

        if (!Customer.isValidPhone(phone)) {
            showError(
                "INVALID CONTACT NUMBER!\n\n"
                + "It must start with 09 and contain exactly 11 digits.\n"
                + "Example: 09123456789",
                "Phone Number Error"
            );
            return;
        }

        try {
            Customer customer = new Customer(name, phone);
            manager.addCustomer(customer);

            JOptionPane.showMessageDialog(
                this,
                "Customer registered successfully!",
                "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            output.setText(
                "CUSTOMER REGISTERED\n\n"
                + "Name: " + customer.getName() + "\n"
                + "Phone: " + customer.getPhone()
            );

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Registration Error");
        }
    }

    // ---- Delete customer ----

    private void deleteCustomer() {
        if (manager.getCustomers().isEmpty()) {
            showMessage("There are no registered customers to delete.");
            return;
        }

        Customer customer = chooseCustomer("Select customer to remove:", "Delete Customer");
        if (customer == null) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete " + customer.getName()
            + " from the registered customer list?\n"
            + "Past orders will keep the customer's name in their records.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        if (manager.deleteCustomer(customer)) {
            showMessage("Customer removed from the registered list.");
        } else {
            showWarning(
                "This customer still has an unpaid order.\n"
                + "Record payment first.",
                "Cannot Delete Customer"
            );
        }
    }

    // ---- New laundry order ----

    private void newOrder() {
        if (manager.getCustomers().isEmpty()) {
            showMessage("Please register a customer first.");
            return;
        }

        Customer customer = chooseCustomer("Select customer:", "New Laundry Order");
        if (customer == null) return;

        Service service = chooseService();
        if (service == null) return;

        Double weight = askWeight();
        if (weight == null) return;

        try {
            LaundryOrder order = manager.addOrder(
                customer, service.label, weight, service.ratePerKg
            );

            String receipt = buildReceipt(order);
            output.setText(receipt);

            JOptionPane.showMessageDialog(
                this,
                receipt,
                "Order Created Successfully",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Order Error");
        }
    }

    /** Shows one button per service. Returns null if the dialog is closed. */
    private Service chooseService() {
        Service[] services = Service.values();
        String[] labels = new String[services.length];
        for (int i = 0; i < services.length; i++) {
            labels[i] = services[i].label;
        }

        int choice = JOptionPane.showOptionDialog(
            this,
            "Choose laundry service:",
            "Laundry Service",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            labels,
            labels[0]
        );

        return choice < 0 ? null : services[choice];
    }

    /**
     * Asks for the weight in kg. Returns null on cancel, or after showing an
     * error if the input isn't a number between 0.1 and 8.
     */
    private Double askWeight() {
        String text = ask(
            "Enter laundry weight in kilograms:\n"
            + "Minimum: 0.1 kg\n"
            + "Maximum: 8 kg"
        );
        if (text == null) return null;

        double weight;
        try {
            weight = Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            showError(
                "Please enter a valid number for the laundry weight.",
                "Invalid Input"
            );
            return null;
        }

        boolean outOfRange = Double.isNaN(weight)
            || Double.isInfinite(weight)
            || weight < MIN_WEIGHT_KG
            || weight > MAX_WEIGHT_KG;

        if (outOfRange) {
            showError(
                "Laundry weight must be between 0.1 kg and 8 kg.",
                "Invalid Weight"
            );
            return null;
        }

        return weight;
    }

    private String buildReceipt(LaundryOrder order) {
        Customer customer = order.getCustomer();

        return "================================\n"
            + "         LAUNDRY RECEIPT        \n"
            + "================================\n\n"
            + "Order Number: " + order.getOrderNumber() + "\n"
            + "Customer: " + customer.getName() + "\n"
            + "Contact Number: " + customer.getPhone() + "\n"
            + "Service: " + order.getService() + "\n"
            + "Weight: " + order.getWeight() + " kg\n"
            + "Rate: PHP " + String.format("%.2f", order.getRate()) + "/kg\n"
            + "--------------------------------\n"
            + "TOTAL: PHP " + String.format("%.2f", order.getTotal()) + "\n"
            + "--------------------------------\n"
            + "Status: " + LaundryOrder.STATUS_RECEIVED + "\n"
            + "Payment: Unpaid\n\n"
            + "Thank you for choosing our service!\n"
            + "================================";
    }

    // ---- View orders ----

    private void viewOrders() {
        if (manager.getOrders().isEmpty()) {
            output.setText("No laundry orders yet.");
            return;
        }

        StringBuilder text = new StringBuilder();
        text.append("========== LAUNDRY ORDERS ==========\n\n");

        for (LaundryOrder order : manager.getOrders()) {
            text.append(order).append("\n");
            text.append("-----------------------------------\n");
        }

        output.setText(text.toString());
    }

    // ---- Update order status ----

    private void updateStatus() {
        Integer orderNumber = askOrderNumber("Enter order number:");
        if (orderNumber == null) return;

        LaundryOrder order = manager.findOrder(orderNumber);
        if (order == null) {
            showMessage("Order not found.");
            return;
        }

        String currentStatus = order.getStatus();

        // Once an order is released, its status can't change.
        if (currentStatus.equals(LaundryOrder.STATUS_RELEASED)) {
            showWarning(
                "This order has already been released.\n"
                + "Its status can no longer be changed.",
                "Order Already Released"
            );
            return;
        }

        String nextStatus = nextStatusAfter(currentStatus);
        if (nextStatus == null) {
            showMessage("Invalid order status.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Current Status: " + currentStatus
            + "\nNew Status: " + nextStatus
            + "\n\nDo you want to continue?",
            "Confirm Status Update",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            order.setStatus(nextStatus);

            showMessage(
                "Order status updated successfully!\n"
                + "New Status: " + nextStatus
            );

            viewOrders();
        }
    }

    /** Received -> Washing -> Ready for Pickup -> Released. Null for an unknown status. */
    private String nextStatusAfter(String status) {
        switch (status) {
            case LaundryOrder.STATUS_RECEIVED: return LaundryOrder.STATUS_WASHING;
            case LaundryOrder.STATUS_WASHING:  return LaundryOrder.STATUS_READY;
            case LaundryOrder.STATUS_READY:    return LaundryOrder.STATUS_RELEASED;
            default:                           return null;
        }
    }

    // ---- Record payment ----

    private void recordPayment() {
        Integer orderNumber = askOrderNumber("Enter order number to mark as paid:");
        if (orderNumber == null) return;

        LaundryOrder order = manager.findOrder(orderNumber);
        if (order == null) {
            showMessage("Order not found.");
            return;
        }

        order.setPaid(true);

        showMessage(
            "Payment recorded successfully!\n\n"
            + "Amount Paid: PHP " + String.format("%.2f", order.getTotal())
        );

        viewOrders();
    }

    // ---- Daily summary ----

    private void showSummary() {
        output.setText(manager.dailySummary());
    }

    // ---- Cancel unpaid order ----

    private void cancelOrder() {
        Integer orderNumber = askOrderNumber("Enter unpaid order number to cancel:");
        if (orderNumber == null) return;

        boolean cancelled = manager.deleteOrder(orderNumber);

        showMessage(
            cancelled
                ? "Order cancelled successfully."
                : "Order not found or already paid."
        );

        viewOrders();
    }
}
