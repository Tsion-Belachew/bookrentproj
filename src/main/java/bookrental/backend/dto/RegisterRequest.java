package bookrental.backend.dto;

import jakarta.validation.constraints.Pattern;

public class RegisterRequest {

    private String userName;
    private String phoneNumber;
    private String email;
    private String password;



    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

   @Pattern(
        regexp = "^(\\+251|251|0)?9\\d{8}$",
        message = "Invalid phone number"
    )
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}