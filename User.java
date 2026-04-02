package entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "[User]")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "userId")
    private int userId;

    @Column(name = "userName")
    private String userName;

    @Column(name = "password")
    private String password;

    @Column(name = "status")
    private boolean status;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "role")
    private String role;

    // Giữ nguyên constructors, getters, setters, toString()
    public User() {}

    public User(int userId, String userName, String password,
                boolean status, String email, String role) {
        this.userId   = userId;
        this.userName = userName;
        this.password = password;
        this.status   = status;
        this.email    = email;
        this.role     = role;
    }

    public User(String userName, String password,
                boolean status, String email, String role) {
        this.userName = userName;
        this.password = password;
        this.status   = status;
        this.email    = email;
        this.role     = role;
    }

    public int getUserId()              { return userId; }
    public void setUserId(int userId)   { this.userId = userId; }
    public String getUserName()         { return userName; }
    public void setUserName(String u)   { this.userName = u; }
    public String getPassword()         { return password; }
    public void setPassword(String p)   { this.password = p; }
    public boolean isStatus()           { return status; }
    public void setStatus(boolean s)    { this.status = s; }
    public String getEmail()            { return email; }
    public void setEmail(String e)      { this.email = e; }
    public String getRole()             { return role; }
    public void setRole(String r)       { this.role = r; }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", userName='" + userName
             + "', email='" + email + "', role='" + role + "'}";
    }
}