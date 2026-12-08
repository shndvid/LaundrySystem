import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LaundryGUI gui = new LaundryGUI();
            gui.setVisible(true);
        });
    }
}
