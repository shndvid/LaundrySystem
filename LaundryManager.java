import java.util.ArrayList;
import java.util.List;

/**
 * Holds all customers and orders, and enforces the rules for deleting
 * customers and cancelling orders.
 */
public class LaundryManager {

    private final List<Customer> registry = new ArrayList<>();
    private final List<LaundryOrder> jobList = new ArrayList<>();
    private int nextOrderNumber = 1;

    // ---- Customers ----

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer information is missing.");
        }

        // Safety net in case the caller skipped validation.
        if (!Customer.isValidName(customer.getName())) {
            throw new IllegalArgumentException("Invalid name! Letters and spaces only.");
        }

        registry.add(customer);
    }

    public List<Customer> listCustomers() {
        return registry;
    }

    /**
     * Removes a customer, but only if all of their orders are paid.
     *
     * @return true if the customer was removed
     */
    public boolean deleteCustomer(Customer customer) {
        if (customer == null || !registry.contains(customer)) return false;
        if (hasUnpaidOrder(customer)) return false;

        registry.remove(customer);
        return true;
    }

    private boolean hasUnpaidOrder(Customer customer) {
        for (LaundryOrder order : jobList) {
            if (order.getCustomer() == customer && !order.isPaid()) return true;
        }
        return false;
    }

    // ---- Orders ----

    /** Creates an order and gives it the next order number. */
    public LaundryOrder addOrder(Customer customer, String service,
                                 double weightKg, double ratePerKg) {
        LaundryOrder order = new LaundryOrder(
            nextOrderNumber++, customer, service, weightKg, ratePerKg
        );
        jobList.add(order);
        return order;
    }

    public List<LaundryOrder> listOrders() {
        return jobList;
    }

    /** @return the order with this number, or null if there isn't one */
    public LaundryOrder findOrder(int orderNumber) {
        for (LaundryOrder order : jobList) {
            if (order.getOrderNumber() == orderNumber) return order;
        }
        return null;
    }

    /**
     * Cancels an order unless it's already paid.
     *
     * @return true if the order was cancelled, false if it doesn't exist or is paid
     */
    public boolean deleteOrder(int orderNumber) {
        LaundryOrder order = findOrder(orderNumber);
        if (order == null || order.isPaid()) return false;

        jobList.remove(order);
        return true;
    }

    // ---- Reports ----

    /** Totals every order currently stored. */
    public String dailySummary() {
        double totalCharges = 0;
        int settledCount = 0;

        for (LaundryOrder order : jobList) {
            totalCharges += order.getTotal();
            if (order.isPaid()) settledCount++;
        }

        int unsettledCount = jobList.size() - settledCount;

        return "LAUNDRY SUMMARY\n"
            + "Total orders: " + jobList.size() + "\n"
            + "Paid orders: " + settledCount + "\n"
            + "Unpaid orders: " + unsettledCount + "\n"
            + "Total service charges: PHP " + String.format("%.2f", totalCharges);
    }
}
