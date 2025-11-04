import java.awt.*;
import java.awt.event.*;

public class LoginGUI extends Frame {
    private UserDAO userDAO;
    
    private TextField nameField, emailField;
    private Button loginButton, signupButton;
    private Label statusLabel;
    
    // Admin credentials
    private static final String ADMIN_NAME = "Gowtham";
    private static final String ADMIN_EMAIL = "gowthaml.24it@kongu.edu";
    
    public LoginGUI() {
        userDAO = new UserDAO();
        setupGUI();
        setupEventHandlers();
    }
    
    private void setupGUI() {
        setTitle("Login - Feedback System");
        setSize(400, 300);
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        Label titleLabel = new Label("Login", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);
        
        // Name
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new Label("Name:"), gbc);
        gbc.gridx = 1;
        nameField = new TextField(20);
        add(nameField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        add(new Label("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new TextField(20);
        add(emailField, gbc);
        
        // Buttons
        Panel buttonPanel = new Panel(new FlowLayout());
        loginButton = new Button("Login");
        loginButton.setBackground(new Color(76, 175, 80));
        signupButton = new Button("New User? Sign Up");
        signupButton.setBackground(new Color(33, 150, 243));
        
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);
        
        // Status
        statusLabel = new Label("", Label.CENTER);
        gbc.gridy = 4;
        add(statusLabel, gbc);
        
        // Center the window
        setLocationRelativeTo(null);
        
        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        
        signupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new SignupGUI().setVisible(true);
            }
        });
        
        // Enter key login
        KeyAdapter enterKey = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        
        nameField.addKeyListener(enterKey);
        emailField.addKeyListener(enterKey);
    }
    
    private void handleLogin() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        
        if (name.isEmpty() || email.isEmpty()) {
            statusLabel.setText("Please fill all fields!");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        // Check for admin
        if (name.equals(ADMIN_NAME) && email.equals(ADMIN_EMAIL)) {
            dispose();
            new AdminDashboard().setVisible(true);
            return;
        }
        
        // Regular user login
        User user = userDAO.login(name, email);
        if (user != null) {
            dispose();
            new StudentFeedbackGUI(user).setVisible(true);
        } else {
            statusLabel.setText("Invalid credentials!");
            statusLabel.setForeground(Color.RED);
        }
    }
    
    public static void main(String[] args) {
        LoginGUI gui = new LoginGUI();
        gui.setVisible(true);
    }
}
