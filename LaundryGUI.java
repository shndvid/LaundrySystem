import javax.swing.*;
import java.awt.*;

public class LaundryGUI extends JFrame {

    public LaundryGUI() {
        setTitle("Laundry Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Header panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(232, 240, 247));
        headerPanel.setPreferredSize(new Dimension(800, 110));

        JLabel title = new JLabel("LAUNDRY MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(35, 65, 91));
        headerPanel.add(title);

        // Welcome panel
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(Color.WHITE);

        JPanel messagePanel = new JPanel();
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome!");
        welcome.setFont(new Font("Arial", Font.BOLD, 32));
        welcome.setForeground(new Color(35, 65, 91));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel("Register a customer to get started.");
        message.setFont(new Font("Arial", Font.PLAIN, 18));
        message.setForeground(Color.GRAY);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        messagePanel.add(welcome);
        messagePanel.add(Box.createVerticalStrut(10));
        messagePanel.add(message);

        welcomePanel.add(messagePanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(welcomePanel, BorderLayout.CENTER);

        add(mainPanel);
    }
}
