import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

public class FeedbackManagementGUI extends Frame {
    private FeedbackDAO feedbackDAO;

    // GUI Components
    private TextField nameField, emailField, subjectField, searchField;
    private TextArea messageArea, displayArea;
    private Button addButton, viewButton, updateButton, deleteButton, searchButton, clearButton;
    private java.awt.List feedbackList; // FIX: specify AWT List to avoid conflict
    private Label statusLabel;

    public FeedbackManagementGUI() {
        feedbackDAO = new FeedbackDAO();
        setupGUI();
        setupEventHandlers();
    }

    private void setupGUI() {
        setTitle("Feedback Management System");
        setSize(800, 600);
        setLayout(new BorderLayout());

        // Top Panel - Form
        Panel formPanel = new Panel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new Label("Name:"), gbc);
        gbc.gridx = 1;
        nameField = new TextField(20);
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new Label("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new TextField(20);
        formPanel.add(emailField, gbc);

        // Subject
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new Label("Subject:"), gbc);
        gbc.gridx = 1;
        subjectField = new TextField(20);
        formPanel.add(subjectField, gbc);

        // Message
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new Label("Message:"), gbc);
        gbc.gridx = 1;
        messageArea = new TextArea(4, 20);
        formPanel.add(messageArea, gbc);

        // Buttons Panel
        Panel buttonPanel = new Panel(new FlowLayout());
        addButton = new Button("Add Feedback");
        viewButton = new Button("View All");
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");
        clearButton = new Button("Clear");

        addButton.setBackground(new Color(76, 175, 80));
        viewButton.setBackground(new Color(33, 150, 243));
        updateButton.setBackground(new Color(255, 193, 7));
        deleteButton.setBackground(new Color(244, 67, 54));
        clearButton.setBackground(new Color(158, 158, 158));

        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Center Panel - Display Area
        Panel centerPanel = new Panel(new BorderLayout());

        // Search Panel
        Panel searchPanel = new Panel(new FlowLayout());
        searchPanel.add(new Label("Search:"));
        searchField = new TextField(20);
        searchPanel.add(searchField);
        searchButton = new Button("Search");
        searchButton.setBackground(new Color(156, 39, 176));
        searchPanel.add(searchButton);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // Feedback List
        feedbackList = new java.awt.List(10); // FIXED: specify java.awt.List
        feedbackList.setBackground(Color.WHITE);
        centerPanel.add(feedbackList, BorderLayout.CENTER);

        // Display Area
        displayArea = new TextArea(5, 40);
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(245, 245, 245));
        centerPanel.add(displayArea, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Status Label
        statusLabel = new Label("Ready");
        statusLabel.setBackground(new Color(224, 224, 224));
        statusLabel.setAlignment(Label.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Window Closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
                System.exit(0);
            }
        });
    }

    private void setupEventHandlers() {
        // Add Button
        addButton.addActionListener(e -> addFeedback());

        // View Button
        viewButton.addActionListener(e -> viewAllFeedback());

        // Update Button
        updateButton.addActionListener(e -> updateFeedback());

        // Delete Button
        deleteButton.addActionListener(e -> deleteFeedback());

        // Search Button
        searchButton.addActionListener(e -> searchFeedback());

        // Clear Button
        clearButton.addActionListener(e -> clearForm());

        // List Selection
        feedbackList.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                displaySelectedFeedback();
            }
        });
    }

    private void addFeedback() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String subject = subjectField.getText().trim();
        String message = messageArea.getText().trim();

        if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || message.isEmpty()) {
            statusLabel.setText("Please fill all fields!");
            return;
        }

        Feedback feedback = new Feedback(name, email, subject, message);
        if (feedbackDAO.insertFeedback(feedback)) {
            statusLabel.setText("Feedback added successfully!");
            clearForm();
            viewAllFeedback();
        } else {
            statusLabel.setText("Error adding feedback!");
        }
    }

    private void viewAllFeedback() {
        feedbackList.removeAll();
        List<Feedback> allFeedback = feedbackDAO.getAllFeedback();

        for (Feedback feedback : allFeedback) {
            feedbackList.add("ID: " + feedback.getId() + " | " + feedback.getName() + " | " + feedback.getSubject());
        }

        statusLabel.setText("Loaded " + allFeedback.size() + " feedback entries");
    }

    private void updateFeedback() {
        String selectedItem = feedbackList.getSelectedItem();
        if (selectedItem == null) {
            statusLabel.setText("Please select a feedback to update!");
            return;
        }

        int id = extractIdFromString(selectedItem);
        Feedback feedback = feedbackDAO.getFeedbackById(id);

        if (feedback != null) {
            feedback.setName(nameField.getText().trim());
            feedback.setEmail(emailField.getText().trim());
            feedback.setSubject(subjectField.getText().trim());
            feedback.setMessage(messageArea.getText().trim());

            if (feedbackDAO.updateFeedback(feedback)) {
                statusLabel.setText("Feedback updated successfully!");
                viewAllFeedback();
                clearForm();
            } else {
                statusLabel.setText("Error updating feedback!");
            }
        }
    }

    private void deleteFeedback() {
        String selectedItem = feedbackList.getSelectedItem();
        if (selectedItem == null) {
            statusLabel.setText("Please select a feedback to delete!");
            return;
        }

        int id = extractIdFromString(selectedItem);

        if (feedbackDAO.deleteFeedback(id)) {
            statusLabel.setText("Feedback deleted successfully!");
            viewAllFeedback();
            clearForm();
        } else {
            statusLabel.setText("Error deleting feedback!");
        }
    }

    private void searchFeedback() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            statusLabel.setText("Please enter search keyword!");
            return;
        }

        feedbackList.removeAll();
        List<Feedback> searchResults = feedbackDAO.searchFeedback(keyword);

        for (Feedback feedback : searchResults) {
            feedbackList.add("ID: " + feedback.getId() + " | " + feedback.getName() + " | " + feedback.getSubject());
        }

        statusLabel.setText("Found " + searchResults.size() + " results");
    }

    private void displaySelectedFeedback() {
        String selectedItem = feedbackList.getSelectedItem();
        if (selectedItem == null) return;

        int id = extractIdFromString(selectedItem);
        Feedback feedback = feedbackDAO.getFeedbackById(id);

        if (feedback != null) {
            nameField.setText(feedback.getName());
            emailField.setText(feedback.getEmail());
            subjectField.setText(feedback.getSubject());
            messageArea.setText(feedback.getMessage());

            displayArea.setText("Feedback Details:\n" +
                    "ID: " + feedback.getId() + "\n" +
                    "Name: " + feedback.getName() + "\n" +
                    "Email: " + feedback.getEmail() + "\n" +
                    "Subject: " + feedback.getSubject() + "\n" +
                    "Message: " + feedback.getMessage() + "\n" +
                    "Date: " + feedback.getDateSubmitted());
        }
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        subjectField.setText("");
        messageArea.setText("");
        displayArea.setText("");
        searchField.setText("");
    }

    private int extractIdFromString(String str) {
        try {
            String[] parts = str.split("\\|");
            String idPart = parts[0].trim();
            return Integer.parseInt(idPart.replace("ID:", "").trim());
        } catch (Exception e) {
            return -1;
        }
    }

    public static void main(String[] args) {
        FeedbackManagementGUI gui = new FeedbackManagementGUI();
        gui.setVisible(true);
    }
}
