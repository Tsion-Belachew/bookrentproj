package bookrental.backend.dto;

public class LoginResponse {

    private String token;
    private String Authority;
    private Integer userId;

    public LoginResponse(String token, String Authority, Integer userId) {
        this.token = token;
        this.Authority = Authority;
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public String getAuthority() {
        return Authority;
    }

    public Integer getUserId() {
        return userId;
    }
}