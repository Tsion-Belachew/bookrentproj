package bookrental.backend.controller;

public class BookRequest {
    private String title;
    private String author;
    private String isbn;
    private String category;
    private String edition;
    private Integer yearPublished;
    private Double price;
    private Integer stock;
    private String sourceType;
    private String description;
    private String actionType; // "CREATE", "UPDATE", "DELETE"
    private String deletionReason; // For delete actions
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String  getEdition() { return edition; }
    public void setEdition(String  edition) { this.edition = edition; }
    
    public Integer getYearPublished() { return yearPublished; }
    public void setYearPublished(Integer yearPublished) { this.yearPublished = yearPublished; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    
    public String getDeletionReason() { return deletionReason; }
    public void setDeletionReason(String deletionReason) { this.deletionReason = deletionReason; }
}


//If you're using Lombok in your project, you can make it shorter:

// package bookrental.backend.controller;

// import lombok.Data;
// import lombok.NoArgsConstructor;
// import lombok.AllArgsConstructor;

// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class BookRequest {
//     private String title;
//     private String author;
//     private String isbn;
//     private String category;
//     private String edition;
//     private Integer yearPublished;
//     private Double price;
//     private Integer quantity;
//     private String sourceType;
//     private String actionType;
//     private String deletionReason;
// }