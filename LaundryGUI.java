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
