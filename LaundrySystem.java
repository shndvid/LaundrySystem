public class LaundryOrder {

    public static final String STATUS_RECEIVED = "Received";
    public static final String STATUS_WASHING = "Washing";
    public static final String STATUS_READY = "Ready for Pickup";
    public static final String STATUS_RELEASED = "Released";

    private final int orderNumber;
    private final Customer customer;
    private final String service;
    private final double weightKg;
    private final double ratePerKg;

    private String status = STATUS_RECEIVED;
    private boolean paid = false;

    public LaundryOrder(int orderNumber, Customer customer, String service,
                        double weightKg, double ratePerKg) {
        this.orderNumber = orderNumber;
        this.customer = customer;
        this.service = service;
        this.weightKg = weightKg;
        this.ratePerKg = ratePerKg;
    }

    public int getOrderNumber() { return orderNumber; }
    public Customer getCustomer() { return customer; }
    public String getService() { return service; }
    
    // TODO: clean these up later, getting messy
    public double getWeight() { return weightKg; }
    public double getRate() { return ratePerKg; }
    public String getStatus() { return status; }
    public boolean isPaid() { return paid; }

    public void setStatus(String status) { this.status = status; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public double getTotal() {
        // calc total cost in PHP
        double res = weightKg * ratePerKg;
        return res;
    }

    @Override
    public String toString() {
        return "#" + orderNumber
            + " | " + customer.getName()
            + " | " + service
            + " | " + weightKg + " kg"
            + " | PHP " + String.format("%.2f", getTotal())
            + " | " + status
            + " | " + (paid ? "Paid" : "Unpaid");
    }
}
