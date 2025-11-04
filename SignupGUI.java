import java.awt.*;
import java.awt.event.*;

public class SignupGUI extends Frame {
    private UserDAO userDAO;
    
    private TextField nameField, rollNoField, emailField;
    private Choice yearChoice;
    private Button signupButton, loginButton;
    private Label statusLabel;
    
    public SignupGUI() {
        userDAO = new UserDAO();
        setupGUI();
        setupEventHandlers();
    }
    
    private void setupGUI() {
        setTitle("Student Registration - Feedback System");
        setSize(400, 400);
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        Label titleLabel = new Label("Student Registration", Label.CENTER);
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
        
        // Roll No
        gbc.gridx = 0; gbc.gridy = 2;
        add(new Label("Roll No:"), gbc);
        gbc.gridx = 1;
        rollNoField = new TextField(20);
        add(rollNoField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 3;
        add(new Label("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new TextField(20);
        add(emailField, gbc);
        
        // Year
        gbc.gridx = 0; gbc.gridy = 4;
        add(new Label("Year:"), gbc);
        gbc.gridx = 1;
        yearChoice = new Choice();
        yearChoice.add("Select Year");
        yearChoice.add("1 - First Year");
        yearChoice.add("2 - Second Year");
        yearChoice.add("3 - Third Year");
        yearChoice.add("4 - Fourth Year");
        add(yearChoice, gbc);
        
        // Buttons
        Panel buttonPanel = new Panel(new FlowLayout());
        signupButton = new Button("Sign Up");
        signupButton.setBackground(new Color(76, 175, 80));
        loginButton = new Button("Already have account? Login");
        loginButton.setBackground(new Color(33, 150, 243));
        
        buttonPanel.add(signupButton);
        buttonPanel.add(loginButton);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);
        
        // Status
        statusLabel = new Label("", Label.CENTER);
        gbc.gridy = 6;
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
        signupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleSignup();
            }
        });
        
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginGUI().setVisible(true);
            }
        });
    }
    
    private void handleSignup() {
        String name = nameField.getText().trim();
        String rollNo = rollNoField.getText().trim();
        String email = emailField.getText().trim();
        int yearIndex = yearChoice.getSelectedIndex();
        
        if (name.isEmpty() || rollNo.isEmpty() || email.isEmpty() || yearIndex == 0) {
            statusLabel.setText("Please fill all fields!");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        int year = yearIndex; // 1, 2, 3, or 4
        
        if (userDAO.isEmailExists(email)) {
            statusLabel.setText("Email already registered!");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        User user = new User(name, rollNo, email, year);
        if (userDAO.registerUser(user)) {
            statusLabel.setText("Registration successful! Please login.");
            statusLabel.setForeground(new Color(0, 128, 0));
            
            // Clear fields
            nameField.setText("");
            rollNoField.setText("");
            emailField.setText("");
            yearChoice.select(0);
            
            // Go to login after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    dispose();
                    new LoginGUI().setVisible(true);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }).start();
        } else {
            statusLabel.setText("Registration failed!");
            statusLabel.setForeground(Color.RED);
        }
    }
    
    public static void main(String[] args) {
        SignupGUI gui = new SignupGUI();
        gui.setVisible(true);
    }
}
