import java.awt.*;
import java.awt.event.*;
import java.util.List; // ✅ Correct import

public class StudentFeedbackGUI extends Frame {
    private User currentUser;
    private FeedbackDAO feedbackDAO;
    private SubjectDAO subjectDAO;
    
    private Choice subjectChoice;
    private TextArea messageArea, displayArea;
    private java.awt.List feedbackList; // ✅ GUI list
    private Button addButton, viewButton, updateButton, deleteButton, logoutButton;
    private Label statusLabel, welcomeLabel;
    
    public StudentFeedbackGUI(User user) {
        this.currentUser = user;
        this.feedbackDAO = new FeedbackDAO();
        this.subjectDAO = new SubjectDAO();
        setupGUI();
        setupEventHandlers();
        loadSubjects();
        loadUserFeedback();
    }
    
    private void setupGUI() {
        setTitle("Student Feedback System - Year " + currentUser.getYear());
        setSize(800, 600);
        setLayout(new BorderLayout());
        
        // Top Panel
        Panel topPanel = new Panel(new BorderLayout());
        welcomeLabel = new Label("Welcome, " + currentUser.getName() + " (Year " + currentUser.getYear() + ")", Label.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setBackground(new Color(63, 81, 181));
        welcomeLabel.setForeground(Color.WHITE);
        topPanel.add(welcomeLabel, BorderLayout.CENTER);
        
        logoutButton = new Button("Logout");
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        topPanel.add(logoutButton, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Form Panel
        Panel formPanel = new Panel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new Label("Subject:"), gbc);
        gbc.gridx = 1;
        subjectChoice = new Choice();
        subjectChoice.setPreferredSize(new Dimension(200, 25));
        formPanel.add(subjectChoice, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new Label("Feedback:"), gbc);
        gbc.gridx = 1;
        messageArea = new TextArea(5, 30);
        formPanel.add(messageArea, gbc);
        
        Panel buttonPanel = new Panel(new FlowLayout());
        addButton = new Button("Add Feedback");
        viewButton = new Button("My Feedback");
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");
        
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        viewButton.setBackground(new Color(33, 150, 243));
        viewButton.setForeground(Color.WHITE);
        updateButton.setBackground(new Color(255, 193, 7));
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        Panel mainPanel = new Panel(new BorderLayout());
        mainPanel.add(formPanel, BorderLayout.NORTH);
        
        // Feedback History
        Panel centerPanel = new Panel(new BorderLayout());
        Label listLabel = new Label("Your Feedback History:");
        listLabel.setFont(new Font("Arial", Font.BOLD, 14));
        centerPanel.add(listLabel, BorderLayout.NORTH);
        
        feedbackList = new java.awt.List(8);
        feedbackList.setBackground(Color.WHITE);
        centerPanel.add(feedbackList, BorderLayout.CENTER);
        
        displayArea = new TextArea(5, 40);
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(245, 245, 245));
        centerPanel.add(displayArea, BorderLayout.SOUTH);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
        
        statusLabel = new Label("Ready");
        statusLabel.setBackground(new Color(224, 224, 224));
        statusLabel.setAlignment(Label.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                new LoginGUI().setVisible(true);
            }
        });
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> addFeedback());
        viewButton.addActionListener(e -> loadUserFeedback());
        updateButton.addActionListener(e -> updateFeedback());
        deleteButton.addActionListener(e -> deleteFeedback());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginGUI().setVisible(true);
        });
        
        feedbackList.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                displaySelectedFeedback();
            }
        });
    }
    
    private void loadSubjects() {
        subjectChoice.removeAll();
        subjectChoice.add("Select Subject");
        List<String> subjects = subjectDAO.getSubjectsByYear(currentUser.getYear());
        for (String subject : subjects) {
            subjectChoice.add(subject);
        }
    }
    
    private void loadUserFeedback() {
        feedbackList.removeAll();
        List<Feedback> userFeedbacks = feedbackDAO.getFeedbackByUser(currentUser.getId());
        for (Feedback feedback : userFeedbacks) {
            feedbackList.add("ID: " + feedback.getId() + " | " + feedback.getSubject() + " | " + feedback.getDateSubmitted());
        }
        statusLabel.setText("Loaded " + userFeedbacks.size() + " feedback entries");
    }
    
    private void addFeedback() {
        if (subjectChoice.getSelectedIndex() == 0) {
            statusLabel.setText("Please select a subject!");
            return;
        }
        String subject = subjectChoice.getSelectedItem();
        String message = messageArea.getText().trim();
        if (message.isEmpty()) {
            statusLabel.setText("Please enter feedback message!");
            return;
        }
        Feedback feedback = new Feedback(currentUser.getName(), currentUser.getEmail(), subject, message);
        if (feedbackDAO.insertFeedback(feedback, currentUser)) {
            statusLabel.setText("Feedback added successfully!");
            messageArea.setText("");
            subjectChoice.select(0);
            loadUserFeedback();
        } else {
            statusLabel.setText("Error adding feedback!");
        }
    }
    
    private void updateFeedback() {
        String selectedItem = feedbackList.getSelectedItem();
        if (selectedItem == null) {
            statusLabel.setText("Please select a feedback to update!");
            return;
        }
        int id = extractIdFromString(selectedItem);
        if (!feedbackDAO.canUserModifyFeedback(id, currentUser.getId())) {
            statusLabel.setText("You can only update your own feedback!");
            return;
        }
        if (subjectChoice.getSelectedIndex() == 0) {
            statusLabel.setText("Please select a subject!");
            return;
        }
        Feedback feedback = feedbackDAO.getFeedbackById(id);
        if (feedback != null) {
            feedback.setSubject(subjectChoice.getSelectedItem());
            feedback.setMessage(messageArea.getText().trim());
            if (feedbackDAO.updateFeedback(feedback)) {
                statusLabel.setText("Feedback updated successfully!");
                loadUserFeedback();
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
        if (!feedbackDAO.canUserModifyFeedback(id, currentUser.getId())) {
            statusLabel.setText("You can only delete your own feedback!");
            return;
        }
        if (feedbackDAO.deleteFeedback(id)) {
            statusLabel.setText("Feedback deleted successfully!");
            loadUserFeedback();
            clearForm();
        } else {
            statusLabel.setText("Error deleting feedback!");
        }
    }
    
    private void displaySelectedFeedback() {
        String selectedItem = feedbackList.getSelectedItem();
        if (selectedItem == null) return;
        int id = extractIdFromString(selectedItem);
        Feedback feedback = feedbackDAO.getFeedbackById(id);
        if (feedback != null) {
            for (int i = 0; i < subjectChoice.getItemCount(); i++) {
                if (subjectChoice.getItem(i).equals(feedback.getSubject())) {
                    subjectChoice.select(i);
                    break;
                }
            }
            messageArea.setText(feedback.getMessage());
            displayArea.setText("Feedback Details:\nSubject: " + feedback.getSubject() + "\nMessage: " + feedback.getMessage() + "\nDate: " + feedback.getDateSubmitted());
        }
    }
    
    private void clearForm() {
        subjectChoice.select(0);
        messageArea.setText("");
        displayArea.setText("");
    }
    
    private int extractIdFromString(String str) {
        try {
            String idPart = str.split("\\|")[0].replace("ID:", "").trim();
            return Integer.parseInt(idPart);
        } catch (Exception e) {
            return -1;
        }
    }
}
