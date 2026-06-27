package bookrental.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "borrows")
public class Borrow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate borrowDate;

    // ✅ NEW FIELD (Due Date)
    private LocalDate dueDate;

    private LocalDate returnDate;

    // ================= ADMIN FLOW =================
    private String requestStatus; 
    // PENDING, APPROVED, REJECTED

    // ================= BOOK FLOW =================
    private String borrowStatus; 
    // BORROWED, RETURNED

    @Column(name = "payment_method")
    private String paymentMethod; // WALLET / CARD

    // ================= RELATIONS =================
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"borrows", "password"})
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id")
    @JsonIgnoreProperties({"borrows"})
    private Book book;

    public Borrow() {}

    // ================= GETTERS & SETTERS =================

    public Integer getId() {
        return id;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getBorrowStatus() {
        return borrowStatus;
    }

    public void setBorrowStatus(String borrowStatus) {
        this.borrowStatus = borrowStatus;
    }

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

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    // ================= NEW STATUS METHOD FOR REPORTING =================
    // This returns the requestStatus (PENDING, APPROVED, REJECTED)
    // You can change this to return borrowStatus if needed for book flow
    @Transient
    public String getStatus() {
        return this.requestStatus;
    }
    
    // Optional: If you want to set status
    public void setStatus(String status) {
        this.requestStatus = status;
    }
}