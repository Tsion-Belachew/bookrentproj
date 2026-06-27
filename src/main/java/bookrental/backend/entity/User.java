package bookrental.backend.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
// import lombok.Data;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "users")
// @Data
public class User {
    public User() {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // ================= SESSION MANAGEMENT =================
    @Column(name = "token_version")
    private Integer tokenVersion = 0;

    @Column(name = "current_session_id" , length = 500)
    private String currentSessionId;  // Track active session
    
    // @Column(name = "last_login")
    // private LocalDateTime lastLogin;
    
    // @Column(name = "last_logout")
    // private LocalDateTime lastLogout;

    // ================= WALLET =================
    @Column(name = "wallet_balance")
    private Double walletBalance = 0.0;

    // ================= OTP RESET SYSTEM =================
    @Column(name = "reset_otp")
    private String resetOtp;

    @Column(name = "reset_otp_expiry")
    private LocalDateTime resetOtpExpiry;

    // ================= AUTHORITY & STATUS =================
    private String authority = "USER";// DEFAULT ROLE
    private String status = "ACTIVE";

    // ================= RELATION =================
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Borrow> borrows;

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

    public Integer getTokenVersion() {
        return tokenVersion;
    }

    public String getCurrentSessionId() {
        return currentSessionId;
    }

    // public LocalDateTime getLastLogin() {
    //     return lastLogin;
    // }

    // public LocalDateTime getLastLogout() {
    //     return lastLogout;
    // }

    public Double getWalletBalance() {
        return walletBalance;
    }

    public String getResetOtp() {
        return resetOtp;
    }

    public LocalDateTime getResetOtpExpiry() {
        return resetOtpExpiry;
    }

    public String getAuthority() {
        return authority;
    }

    public String getStatus() {
        return status;
    }

    public List<Borrow> getBorrows() {
        return borrows;
    }

    // ================= SETTERS =================

    public void setId(Integer id) {
        this.id = id;
    }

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

    public void setTokenVersion(Integer tokenVersion) {
        this.tokenVersion = tokenVersion;
    }

    public void setCurrentSessionId(String currentSessionId) {
        this.currentSessionId = currentSessionId;
    }

    // public void setLastLogin(LocalDateTime lastLogin) {
    //     this.lastLogin = lastLogin;
    // }

    // public void setLastLogout(LocalDateTime lastLogout) {
    //     this.lastLogout = lastLogout;
    // }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public void setResetOtp(String resetOtp) {
        this.resetOtp = resetOtp;
    }

    public void setResetOtpExpiry(LocalDateTime resetOtpExpiry) {
        this.resetOtpExpiry = resetOtpExpiry;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setBorrows(List<Borrow> borrows) {
        this.borrows = borrows;
    }

    // ================= CLEANUP =================
    @PrePersist
    public void prePersist() {
        if (userName != null) userName = userName.trim();
        if (email != null) email = email.trim();

        if (authority == null || authority.isEmpty()) {
            authority = "USER";
        }

        if (status == null || status.isEmpty()) {
            status = "ACTIVE";
        }

        if (tokenVersion == null) {
            tokenVersion = 0;
        }
    }
}