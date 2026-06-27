package bookrental.backend.dto;

public class BorrowStatsDTO {

    private Integer totalBooks;
    private Integer totalBorrows;
    private Integer pending;
    private Integer approved;
    private Integer rejected;
    private Integer returned;
    private Integer borrowed;

    // ================= TOTAL BOOKS =================
    public Integer getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(Integer totalBooks) {
        this.totalBooks = totalBooks;
    }

    // ================= TOTAL BORROWS =================
    public Integer getTotalBorrows() {
        return totalBorrows;
    }

    public void setTotalBorrows(Integer totalBorrows) {
        this.totalBorrows = totalBorrows;
    }

    // ================= PENDING =================
    public Integer getPending() {
        return pending;
    }

    public void setPending(Integer pending) {
        this.pending = pending;
    }

    // ================= APPROVED =================
    public Integer getApproved() {
        return approved;
    }

    public void setApproved(Integer approved) {
        this.approved = approved;
    }

    // ================= REJECTED =================
    public Integer getRejected() {
        return rejected;
    }

    public void setRejected(Integer rejected) {
        this.rejected = rejected;
    }

    // ================= RETURNED =================
    public Integer getReturned() {
        return returned;
    }

    public void setReturned(Integer returned) {
        this.returned = returned;
    }

    // ================= BORROWED =================
    public Integer getBorrowed() {
        return borrowed;
    }

    public void setBorrowed(Integer borrowed) {
        this.borrowed = borrowed;
    }
}