
import java.util.ArrayList;
import java.util.List;

public class LaundryManager {

    private final List<Customer> registry = new ArrayList<>();
    private final List<LaundryOrder> jobList = new ArrayList<>();
    private int nextOrderNumber = 1;

    // CUSTOMER METHODS

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer information is missing."
            );
        }

        if (!Customer.isValidName(customer.getName())) {
            throw new IllegalArgumentException(
                "Invalid customer name."
            );
        }

        registry.add(customer);
    }

    public List<Customer> listCustomers() {
        return registry;
    }

    // Required by LaundryGUI
    public List<Customer> getCustomers() {
        return registry;
    }

    public boolean deleteCustomer(Customer customer) {
        if (customer == null || !registry.contains(customer)) {
            return false;
        }

        if (hasUnpaidOrder(customer)) {
            return false;
        }

        registry.remove(customer);
        return true;
    }

    private boolean hasUnpaidOrder(Customer customer) {
        for (LaundryOrder order : jobList) {
            if (order.getCustomer() == customer && !order.isPaid()) {
                return true;
            }
        }

        return false;
    }

    // ORDER METHODS

    public LaundryOrder addOrder(
        Customer customer,
        String service,
        double weightKg,
        double ratePerKg
    ) {
        if (customer == null) {
            throw new IllegalArgumentException("Select a customer.");
        }

        if (service == null || service.trim().isEmpty()) {
            throw new IllegalArgumentException("Select a service.");
        }

        if (weightKg <= 0 || weightKg > 8
                || Double.isNaN(weightKg)
                || Double.isInfinite(weightKg)) {
            throw new IllegalArgumentException("Invalid laundry weight.");
        }

        if (ratePerKg <= 0 || Double.isNaN(ratePerKg)
                || Double.isInfinite(ratePerKg)) {
            throw new IllegalArgumentException("Invalid service rate.");
        }

        LaundryOrder order = new LaundryOrder(
            nextOrderNumber++,
            customer,
            service,
            weightKg,
            ratePerKg
        );

        jobList.add(order);
        return order;
    }

    public List<LaundryOrder> listOrders() {
        return jobList;
    }

    // Required by LaundryGUI
    public List<LaundryOrder> getOrders() {
        return jobList;
    }

    public LaundryOrder findOrder(int orderNumber) {
        for (LaundryOrder order : jobList) {
            if (order.getOrderNumber() == orderNumber) {
                return order;
            }
        }

        return null;
    }

    public boolean deleteOrder(int orderNumber) {
        LaundryOrder order = findOrder(orderNumber);

        if (order == null || order.isPaid()) {
            return false;
        }

        jobList.remove(order);
        return true;
    }

    // DAILY REPORT

    public String dailySummary() {
        double totalCharges = 0;
        int paidCount = 0;

        for (LaundryOrder order : jobList) {
            totalCharges += order.getTotal();

            if (order.isPaid()) {
                paidCount++;
            }
        }

        int unpaidCount = jobList.size() - paidCount;

        return "LAUNDRY SUMMARY\n"
            + "Total orders: " + jobList.size() + "\n"
            + "Paid orders: " + paidCount + "\n"
            + "Unpaid orders: " + unpaidCount + "\n"
            + "Total service charges: PHP "
            + String.format("%.2f", totalCharges);
    }
}
