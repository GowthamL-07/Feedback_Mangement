import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {
    
    public List<String> getSubjectsByYear(int year) {
        List<String> subjects = new ArrayList<>();
        String query = "SELECT subject_name FROM subjects WHERE year = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, year);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                subjects.add(rs.getString("subject_name"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return subjects;
    }
}
