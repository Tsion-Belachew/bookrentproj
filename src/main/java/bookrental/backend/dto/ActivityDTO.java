package bookrental.backend.dto;

import java.time.LocalDateTime;
public class ActivityDTO {

    private String message;
    private String type;
    private LocalDateTime createdAt;

    public ActivityDTO(String message, String type, LocalDateTime createdAt) {
        this.message = message;
        this.type = type;
        this.createdAt = createdAt;
    }

    // getters setters

     public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}