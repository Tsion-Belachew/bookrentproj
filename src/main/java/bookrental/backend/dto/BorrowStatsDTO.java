package bookrental.backend.dto;

public class BorrowStatsDTO {

    private long totalBooks;
    private long totalBorrows;
    private long pending;
    private long approved;
    private long rejected;
    private long returned;
    private long borrowed;

    // ================= TOTAL BOOKS =================
    public long getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(long totalBooks) {
        this.totalBooks = totalBooks;
    }

    // ================= TOTAL BORROWS =================
    public long getTotalBorrows() {
        return totalBorrows;
    }

    public void setTotalBorrows(long totalBorrows) {
        this.totalBorrows = totalBorrows;
    }

    // ================= PENDING =================
    public long getPending() {
        return pending;
    }

    public void setPending(long pending) {
        this.pending = pending;
    }

    // ================= APPROVED =================
    public long getApproved() {
        return approved;
    }

    public void setApproved(long approved) {
        this.approved = approved;
    }

    // ================= REJECTED =================
    public long getRejected() {
        return rejected;
    }

    public void setRejected(long rejected) {
        this.rejected = rejected;
    }

    // ================= RETURNED =================
    public long getReturned() {
        return returned;
    }

    public void setReturned(long returned) {
        this.returned = returned;
    }

    // ================= BORROWED =================
    public long getBorrowed() {
        return borrowed;
    }

    public void setBorrowed(long borrowed) {
        this.borrowed = borrowed;
    }
}