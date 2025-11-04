import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {
    
    // Create (Insert) feedback - Original method for backward compatibility
    public boolean insertFeedback(Feedback feedback) {
        String query = "INSERT INTO feedback (name, email, subject, message) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, feedback.getName());
            pstmt.setString(2, feedback.getEmail());
            pstmt.setString(3, feedback.getSubject());
            pstmt.setString(4, feedback.getMessage());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Create feedback with user info - New method for enhanced system
    public boolean insertFeedback(Feedback feedback, User user) {
        String query = "INSERT INTO feedback (name, email, subject, message, user_id, roll_no, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, feedback.getName());
            pstmt.setString(2, feedback.getEmail());
            pstmt.setString(3, feedback.getSubject());
            pstmt.setString(4, feedback.getMessage());
            pstmt.setInt(5, user.getId());
            pstmt.setString(6, user.getRollNo());
            pstmt.setInt(7, user.getYear());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Read (Select) all feedback - Updated to include new fields
    public List<Feedback> getAllFeedback() {
        List<Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT * FROM feedback ORDER BY date_submitted DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setId(rs.getInt("id"));
                feedback.setName(rs.getString("name"));
                feedback.setEmail(rs.getString("email"));
                feedback.setSubject(rs.getString("subject"));
                feedback.setMessage(rs.getString("message"));
                feedback.setDateSubmitted(rs.getTimestamp("date_submitted"));
                
                // Add new fields (check if they exist to maintain backward compatibility)
                try {
                    int userId = rs.getInt("user_id");
                    if (!rs.wasNull()) {
                        feedback.setUserId(userId);
                    }
                    feedback.setRollNo(rs.getString("roll_no"));
                    feedback.setYear(rs.getInt("year"));
                } catch (SQLException e) {
                    // These columns might not exist in older database schema
                }
                
                feedbackList.add(feedback);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return feedbackList;
    }
    
    // Read (Select) feedback by ID - Updated to include new fields
    public Feedback getFeedbackById(int id) {
        String query = "SELECT * FROM feedback WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setId(rs.getInt("id"));
                feedback.setName(rs.getString("name"));
                feedback.setEmail(rs.getString("email"));
                feedback.setSubject(rs.getString("subject"));
                feedback.setMessage(rs.getString("message"));
                feedback.setDateSubmitted(rs.getTimestamp("date_submitted"));
                
                // Add new fields (check if they exist to maintain backward compatibility)
                try {
                    int userId = rs.getInt("user_id");
                    if (!rs.wasNull()) {
                        feedback.setUserId(userId);
                    }
                    feedback.setRollNo(rs.getString("roll_no"));
                    feedback.setYear(rs.getInt("year"));
                } catch (SQLException e) {
                    // These columns might not exist in older database schema
                }
                
                return feedback;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Get feedback by user - New method
    public List<Feedback> getFeedbackByUser(int userId) {
        List<Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT * FROM feedback WHERE user_id = ? ORDER BY date_submitted DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setId(rs.getInt("id"));
                feedback.setName(rs.getString("name"));
                feedback.setEmail(rs.getString("email"));
                feedback.setSubject(rs.getString("subject"));
                feedback.setMessage(rs.getString("message"));
                feedback.setDateSubmitted(rs.getTimestamp("date_submitted"));
                feedback.setUserId(rs.getInt("user_id"));
                feedback.setRollNo(rs.getString("roll_no"));
                feedback.setYear(rs.getInt("year"));
                
                feedbackList.add(feedback);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return feedbackList;
    }
    
    // Get feedback by year (for admin) - New method
    public List<Feedback> getFeedbackByYear(int year) {
        List<Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT * FROM feedback WHERE year = ? ORDER BY date_submitted DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, year);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setId(rs.getInt("id"));
                feedback.setName(rs.getString("name"));
                feedback.setEmail(rs.getString("email"));
                feedback.setSubject(rs.getString("subject"));
                feedback.setMessage(rs.getString("message"));
                feedback.setDateSubmitted(rs.getTimestamp("date_submitted"));
                
                try {
                    int userId = rs.getInt("user_id");
                    if (!rs.wasNull()) {
                        feedback.setUserId(userId);
                    }
                    feedback.setRollNo(rs.getString("roll_no"));
                    feedback.setYear(rs.getInt("year"));
                } catch (SQLException e) {
                    // Handle if columns don't exist
                }
                
                feedbackList.add(feedback);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return feedbackList;
    }
    
    // Check if user can modify feedback - New method
    public boolean canUserModifyFeedback(int feedbackId, int userId) {
        String query = "SELECT COUNT(*) FROM feedback WHERE id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, feedbackId);
            pstmt.setInt(2, userId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Update feedback - Keep existing implementation
    public boolean updateFeedback(Feedback feedback) {
        String query = "UPDATE feedback SET name = ?, email = ?, subject = ?, message = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, feedback.getName());
            pstmt.setString(2, feedback.getEmail());
            pstmt.setString(3, feedback.getSubject());
            pstmt.setString(4, feedback.getMessage());
            pstmt.setInt(5, feedback.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete feedback - Keep existing implementation
    public boolean deleteFeedback(int id) {
        String query = "DELETE FROM feedback WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Search feedback - Keep existing implementation
    public List<Feedback> searchFeedback(String keyword) {
        List<Feedback> feedbackList = new ArrayList<>();
        String query = "SELECT * FROM feedback WHERE name LIKE ? OR email LIKE ? OR subject LIKE ? OR message LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setId(rs.getInt("id"));
                feedback.setName(rs.getString("name"));
                feedback.setEmail(rs.getString("email"));
                feedback.setSubject(rs.getString("subject"));
                feedback.setMessage(rs.getString("message"));
                feedback.setDateSubmitted(rs.getTimestamp("date_submitted"));
                
                // Try to get new fields if they exist
                try {
                    int userId = rs.getInt("user_id");
                    if (!rs.wasNull()) {
                        feedback.setUserId(userId);
                    }
                    feedback.setRollNo(rs.getString("roll_no"));
                    feedback.setYear(rs.getInt("year"));
                } catch (SQLException e) {
                    // These columns might not exist
                }
                
                feedbackList.add(feedback);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return feedbackList;
    }
}
