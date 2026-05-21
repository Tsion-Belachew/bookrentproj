package bookrental.backend.dto;

public class LoginResponse {

    private String token;
    private String role;
    private Integer userId;

    public LoginResponse(String token, String role, Integer userId) {
        this.token = token;
        this.role = role;
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }

    public Integer getUserId() {
        return userId;
    }
}