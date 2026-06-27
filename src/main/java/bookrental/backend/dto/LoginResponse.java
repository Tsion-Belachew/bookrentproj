package bookrental.backend.dto;

public class LoginResponse {
    private String token;
    private Integer userId;
    private String authority;
    private String username;
    private String message;

    // Constructors
    public LoginResponse() {}

    public LoginResponse(String token, Integer userId, String authority) {
        this.token = token;
        this.userId = userId;
        this.authority = authority;
        this.username = username;
    }

    public LoginResponse(String token, Integer userId, String authority, String username) {
        this.token = token;
        this.userId = userId;
        this.authority = authority;
        this.username = username;

    }

    // ✅ ADD THIS SETTER
    public void setToken(String token) {
        this.token = token;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getAuthority() {
        return authority;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}