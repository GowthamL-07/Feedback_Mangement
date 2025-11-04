public class User {
    private int id;
    private String name;
    private String rollNo;
    private String email;
    private int year;
    
    public User() {}
    
    public User(String name, String rollNo, String email, int year) {
        this.name = name;
        this.rollNo = rollNo;
        this.email = email;
        this.year = year;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
}
