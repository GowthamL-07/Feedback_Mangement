import java.awt.*;
import java.awt.event.*;
import java.util.List; // ✅ Correct import for java.util.List

public class AdminDashboard extends Frame {
    private FeedbackDAO feedbackDAO;
    
    private Choice yearChoice;
    private java.awt.List feedbackList; // ✅ Use AWT List for GUI
    private TextArea displayArea;
    private Button viewAllButton, viewByYearButton, deleteButton, logoutButton;
    private Label statusLabel;
    
    public AdminDashboard() {
        this.feedbackDAO = new FeedbackDAO();
        setupGUI();
        setupEventHandlers();
        loadAllFeedback();
    }
    
    private void setupGUI() {
        setTitle("Admin Dashboard - Feedback Management System");
        setSize(900, 700);
        setLayout(new BorderLayout());
        
        // Top Panel
        Panel topPanel = new Panel(new BorderLayout());
        Label titleLabel = new Label("Admin Dashboard", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBackground(new Color(76, 175, 80));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        logoutButton = new Button("Logout");
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        topPanel.add(logoutButton, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Control Panel
        Panel controlPanel = new Panel(new FlowLayout());
        controlPanel.setBackground(new Color(240, 240, 240));
        
        controlPanel.add(new Label("Filter by Year:"));
        yearChoice = new Choice();
        yearChoice.add("All Years");
        yearChoice.add("1 - First Year");
        yearChoice.add("2 - Second Year");
        yearChoice.add("3 - Third Year");
        yearChoice.add("4 - Fourth Year");
        controlPanel.add(yearChoice);
        
        viewAllButton = new Button("View All");
        viewByYearButton = new Button("Filter");
        deleteButton = new Button("Delete Selected");
        
        viewAllButton.setBackground(new Color(33, 150, 243));
        viewAllButton.setForeground(Color.WHITE);
        viewByYearButton.setBackground(new Color(156, 39, 176));
        viewByYearButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        
        controlPanel.add(viewAllButton);
        controlPanel.add(viewByYearButton);
        controlPanel.add(deleteButton);
        
        // Main Panel
        Panel mainPanel = new Panel(new BorderLayout());
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        
        // Feedback List
        Panel listPanel = new Panel(new BorderLayout());
        Label listLabel = new Label("All Feedback:");
        listLabel.setFont(new Font("Arial", Font.BOLD, 14));
        listPanel.add(listLabel, BorderLayout.NORTH);
        
        feedbackList = new java.awt.List(15);
        feedbackList.setBackground(Color.WHITE);
        feedbackList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        listPanel.add(feedbackList, BorderLayout.CENTER);
        
        mainPanel.add(listPanel, BorderLayout.CENTER);
        
        // Display Area
        displayArea = new TextArea(8, 80);
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(245, 245, 245));
        displayArea.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(displayArea, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Status
        statusLabel = new Label("Ready");
        statusLabel.setBackground(new Color(224, 224, 224));
        statusLabel.setAlignment(Label.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        
        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                new LoginGUI().setVisible(true);
            }
        });
    }
    
    private void setupEventHandlers() {
        viewAllButton.addActionListener(e -> loadAllFeedback());
        viewByYearButton.addActionListener(e -> filterByYear());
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
    
    private void loadAllFeedback() {
        feedbackList.removeAll();
        List<Feedback> allFeedback = feedbackDAO.getAllFeedback();
        
        for (Feedback feedback : allFeedback) {
            String item = String.format("ID:%-4d | %-20s | %-30s | %s",
                feedback.getId(),
                feedback.getName(),
                feedback.getSubject(),
                feedback.getDateSubmitted());
            feedbackList.add(item);
        }
        
        statusLabel.setText("Loaded " + allFeedback.size() + " feedback entries");
        yearChoice.select(0);
    }
    
    private void filterByYear() {
        int selectedIndex = yearChoice.getSelectedIndex();
        if (selectedIndex == 0) {
            loadAllFeedback();
            return;
        }
        
        int year = selectedIndex;
        feedbackList.removeAll();
        List<Feedback> yearFeedback = feedbackDAO.getFeedbackByYear(year);
        
        for (Feedback feedback : yearFeedback) {
            String item = String.format("ID:%-4d | %-20s | %-30s | %s",
                feedback.getId(),
                feedback.getName(),
                feedback.getSubject(),
                feedback.getDateSubmitted());
            feedbackList.add(item);
        }
        
        statusLabel.setText("Found " + yearFeedback.size() + " feedback entries for Year " + year);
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
            
            if (yearChoice.getSelectedIndex() == 0) {
                loadAllFeedback();
            } else {
                filterByYear();
            }
            
            displayArea.setText("");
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
            displayArea.setText("=== Feedback Details ===\n" +
                              "ID: " + feedback.getId() + "\n" +
                              "Name: " + feedback.getName() + "\n" +
                              "Email: " + feedback.getEmail() + "\n" +
                              "Subject: " + feedback.getSubject() + "\n" +
                              "Message: " + feedback.getMessage() + "\n" +
                              "Date Submitted: " + feedback.getDateSubmitted() + "\n" +
                              "=======================");
        }
    }
    
    private int extractIdFromString(String str) {
        String idPart = str.substring(3, str.indexOf("|")).trim();
        return Integer.parseInt(idPart);
    }
}
