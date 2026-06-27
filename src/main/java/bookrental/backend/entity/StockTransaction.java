package bookrental.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_transactions")
public class StockTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 📚 Which book
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    // 📦 Main Action: ADD or REMOVE
    @Column(name = "action")
    private String action;  // "ADD" or "REMOVE"

    // 🏷️ Sub Action Type: GIFT, PURCHASE, DONATION, LOST, THEFT, DAMAGED, BORROW, RETURN
    @Column(name = "action_type")
    private String actionType;

    // 🔢 How many copies were added or removed
    @Column(name = "stock")
    private Integer stock;  // Changed from quantity to stock

    // 📊 Previous stock before change
    @Column(name = "previous_stock")
    private Integer previousStock;

    // 📊 New stock after change
    @Column(name = "new_stock")
    private Integer newStock;

    // 👤 Who performed the action
    @Column(name = "performed_by")
    private String performedBy;

    // 🕒 When it happened
    @Column(name = "performed_at")
    private LocalDateTime performedAt;

    // 📝 Optional notes
    @Column(name = "notes")
    private String notes;

    // Automatically set timestamp before persist
    @PrePersist
    public void prePersist() {
        if (this.performedAt == null) {
            this.performedAt = LocalDateTime.now();
        }
    }

    // ================= GETTERS AND SETTERS =================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getPreviousStock() {
        return previousStock;
    }

    public void setPreviousStock(Integer previousStock) {
        this.previousStock = previousStock;
    }

    public Integer getNewStock() {
        return newStock;
    }

    public void setNewStock(Integer newStock) {
        this.newStock = newStock;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // ================= HELPER METHODS =================
    
    /**
     * Create a stock transaction for ADD action
     */
    public static StockTransaction createAddTransaction(Book book, String actionType, 
                                                        int amount, String performedBy, String notes) {
        StockTransaction transaction = new StockTransaction();
        transaction.setBook(book);
        transaction.setAction("ADD");
        transaction.setActionType(actionType);
        transaction.setStock(amount);
        transaction.setPreviousStock(book.getStock() - amount);
        transaction.setNewStock(book.getStock());
        transaction.setPerformedBy(performedBy);
        transaction.setNotes(notes);
        return transaction;
    }

    /**
     * Create a stock transaction for REMOVE action
     */
    public static StockTransaction createRemoveTransaction(Book book, String actionType, 
                                                           int amount, String performedBy, String notes) {
        StockTransaction transaction = new StockTransaction();
        transaction.setBook(book);
        transaction.setAction("REMOVE");
        transaction.setActionType(actionType);
        transaction.setStock(amount);
        transaction.setPreviousStock(book.getStock() + amount);
        transaction.setNewStock(book.getStock());
        transaction.setPerformedBy(performedBy);
        transaction.setNotes(notes);
        return transaction;
    }

    /**
     * Create a stock transaction for BORROW action
     */
    public static StockTransaction createBorrowTransaction(Book book, String performedBy) {
        StockTransaction transaction = new StockTransaction();
        transaction.setBook(book);
        transaction.setAction("REMOVE");
        transaction.setActionType("BORROW");
        transaction.setStock(1);
        transaction.setPreviousStock(book.getStock() + 1);
        transaction.setNewStock(book.getStock());
        transaction.setPerformedBy(performedBy);
        transaction.setNotes("Book borrowed");
        return transaction;
    }

    /**
     * Create a stock transaction for RETURN action
     */
    public static StockTransaction createReturnTransaction(Book book, String performedBy) {
        StockTransaction transaction = new StockTransaction();
        transaction.setBook(book);
        transaction.setAction("ADD");
        transaction.setActionType("RETURN");
        transaction.setStock(1);
        transaction.setPreviousStock(book.getStock() - 1);
        transaction.setNewStock(book.getStock());
        transaction.setPerformedBy(performedBy);
        transaction.setNotes("Book returned");
        return transaction;
    }
}