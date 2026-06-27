package bookrental.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
// import bookrental.backend.entity.Book;
// import bookrental.backend.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String action;
    private String description;
    private String status;
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"activities"})
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id")
    @JsonIgnoreProperties({"activities"})
    private Book book;

    // Manual getters/setters (if NOT using Lombok)

    public User getUser() {
    return user;
}

public void setUser(User user) {
    this.user = user;
}

public Book getBook() {
    return book;
}

public void setBook(Book book) {
    this.book = book;
}

public String getAction() {
    return action;
}

public void setAction(String action) {
    this.action = action;
}

public String getStatus() {
    return status;
}

public void setStatus(String status) {
    this.status = status;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public LocalDateTime getCreatedAt() {
    return createdAt;
}

public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
}
}