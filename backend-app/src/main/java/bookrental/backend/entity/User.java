package bookrental.backend.entity;

import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String userName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // 🔥 SINGLE SESSION CONTROL
    @Column(name = "session_id")  // table name
    private String sessionId;

    @Column(name = "wallet_balance")
private Double walletBalance = 0.0;

    private String role = "USER";       // USER or ADMIN
    private String status = "PENDING";  // PENDING or APPROVED

    

    // ================= RELATION =================
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Borrow> borrows;

    public User() {}

    // ================= GETTERS =================

    public Integer getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public String getSessionId() {
        return sessionId;
    }

    public List<Borrow> getBorrows() {
        return borrows;
    }
    public Double getWalletBalance() {
    return walletBalance;
}

    // ================= SETTERS =================

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setBorrows(List<Borrow> borrows) {
        this.borrows = borrows;
    }
    public void setWalletBalance(Double walletBalance) {
    this.walletBalance = walletBalance;
}

    // ================= CLEANUP =================

    @PrePersist
    public void prePersist() {
        if (userName != null) userName = userName.trim();
        if (email != null) email = email.trim();

        if (role == null || role.isEmpty()) {
            role = "USER";
        }

        if (status == null || status.isEmpty()) {
            status = "PENDING";
        }
    }
}