import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Open the laundry system window.
        SwingUtilities.invokeLater(() -> {
            LaundryGUI window = new LaundryGUI();
            window.setVisible(true);
        });
    }
}
