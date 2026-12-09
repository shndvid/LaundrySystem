import javax.swing.*;
import java.awt.*;

public class LaundryGUI extends JFrame {

    public LaundryGUI() {
        // Set up the main window.
        setTitle("Laundry Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // This panel holds the whole screen.
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Add the system name at the top.
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(new Color(232, 240, 247));
        topPanel.setPreferredSize(new Dimension(800, 110));

        JLabel systemName = new JLabel("LAUNDRY MANAGEMENT SYSTEM");
        systemName.setFont(new Font("Arial", Font.BOLD, 28));
        systemName.setForeground(new Color(35, 65, 91));

        topPanel.add(systemName);

        // Show the welcome message in the middle.
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(Color.WHITE);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(Color.WHITE);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel welcomeText = new JLabel("Welcome!");
        welcomeText.setFont(new Font("Arial", Font.BOLD, 32));
        welcomeText.setForeground(new Color(35, 65, 91));
        welcomeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instructionText = new JLabel(
            "Register a customer to get started."
        );
        instructionText.setFont(new Font("Arial", Font.PLAIN, 18));
        instructionText.setForeground(Color.GRAY);
        instructionText.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Place the two messages one below the other.
        textPanel.add(welcomeText);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(instructionText);

        welcomePanel.add(textPanel);

        // Put the top section and welcome message on the screen.
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(welcomePanel, BorderLayout.CENTER);

        add(mainPanel);
    }
}
