package bookrental.backend.controller;

 
public class BorrowReportDTO {
    private String user;
    private String book;
    private String date;
    private String status;

    public BorrowReportDTO() {}

    public BorrowReportDTO(String user, String book, String date, String status) {
        this.user = user;
        this.book = book;
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getBook() {
        return book;
    }

    public void setBook(String book) {
        this.book = book;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}