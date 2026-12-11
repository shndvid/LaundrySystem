import javax.swing.SwingUtilities;

/** Program entry point: opens the laundry window on the Swing event thread. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LaundryGUI window = new LaundryGUI();
            window.setVisible(true);
        });
    }
}
