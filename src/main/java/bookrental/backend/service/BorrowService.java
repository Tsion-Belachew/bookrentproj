package bookrental.backend.service;

import bookrental.backend.controller.BorrowReportDTO;
import bookrental.backend.dto.BorrowStatsDTO;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.Borrow;
import bookrental.backend.entity.User;
import bookrental.backend.repository.BookRepository;
import bookrental.backend.repository.BorrowRepository;
import bookrental.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BorrowService {

    private final BookRepository bookRepo;
    private final BorrowRepository borrowRepo;
    private final UserRepository userRepo;
    private final TransactionService transactionService;

    public BorrowService(BookRepository bookRepo,
                         BorrowRepository borrowRepo,
                         UserRepository userRepo,
                         TransactionService transactionService) {
        this.bookRepo = bookRepo;
        this.borrowRepo = borrowRepo;
        this.userRepo = userRepo;
        this.transactionService = transactionService;

    }

    // =====================================================
    // USER: REQUEST BORROW
    // =====================================================
    @Transactional
    public Borrow borrowBookByEmail(Integer bookId, String email, String method) {

        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Optional<User> userOptional = userRepo.findByEmail(email);
        User user = userOptional.orElse(null);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if ("ADMIN".equals(user.getAuthority())) {
            throw new RuntimeException("Admin cannot borrow books");
        }

        // =====================================================
        // OVERDUE CHECK (SAFE ADDITION)
        // =====================================================
        List<Borrow> userBorrows = borrowRepo.findByUserId(user.getId());

        boolean hasOverdue = userBorrows.stream().anyMatch(b ->
                b.getDueDate() != null &&
                b.getReturnDate() == null &&
                b.getDueDate().isBefore(LocalDate.now())
        );

        if (hasOverdue) {
            throw new RuntimeException("You cannot borrow books. You have overdue books.");
        }

        if (book.getStock() <= 0) {
            throw new RuntimeException("Book not available");
        }

        boolean alreadyRequested =
                borrowRepo.existsByUserAndBookAndRequestStatus(user, book, "PENDING")
                        || borrowRepo.existsByUserAndBookAndBorrowStatus(user, book, "BORROWED");

        if (alreadyRequested) {
            throw new RuntimeException("You already requested/borrowed this book");
        }

        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setUser(user);
        borrow.setBorrowDate(LocalDate.now());

        borrow.setRequestStatus("PENDING");
        borrow.setBorrowStatus(null);
        borrow.setPaymentMethod(method);
        return borrowRepo.save(borrow);
    }

    // =====================================================
    // ADMIN: APPROVE (APPROVED = BORROWED LOGIC)
    // =====================================================
   @Transactional
public Borrow approveBorrow(Integer borrowId, String method) {

    Borrow borrow = borrowRepo.findById(borrowId)
            .orElseThrow(() -> new RuntimeException("Borrow not found"));

    if (!"PENDING".equals(borrow.getRequestStatus())) {
        throw new RuntimeException("Only pending requests can be approved");
    }

    Book book = borrow.getBook();
    User user = borrow.getUser();

    if (book.getStock() <= 0) {
        throw new RuntimeException("Book not available");
    }

    double price = book.getPrice();

    // ==========================
    // 💳 WALLET PAYMENT
    // ==========================
    if ("WALLET".equalsIgnoreCase(method)) {

        if (user.getWalletBalance() < price) {
            throw new RuntimeException("Insufficient balance");
        }

        // 1. Deduct from user
        user.setWalletBalance(user.getWalletBalance() - price);
        userRepo.save(user);
        Optional<User> adminOptional = userRepo.findFirstByAuthority("ADMIN");
        // 2. CREDIT ADMIN WALLET  IMPORTANT
        if (adminOptional.isEmpty()) {
            throw new RuntimeException("Admin not found");
        }
        User admin = adminOptional.orElse(null);
        admin.setWalletBalance(admin.getWalletBalance() + price);
        userRepo.save(admin);
    }

    // ==========================
    //  TRANSACTION RECORD
    // ==========================
    transactionService.createTransaction(user, book, method);

    // ==========================
    //  UPDATE BOOK STOCK
    // ==========================
    book.setStock(book.getStock() - 1);

    if (book.getStock() == 0) {
        book.setStatus("NOT_AVAILABLE");
    }

    bookRepo.save(book);

    // ==========================
    // UPDATE BORROW STATUS
    // ==========================
    borrow.setRequestStatus("APPROVED");
    borrow.setBorrowStatus("BORROWED");
    borrow.setDueDate(LocalDate.now().plusDays(7));
    borrow.setPaymentMethod(method);

    return borrowRepo.save(borrow);
}
    // =====================================================
    // ADMIN: REJECT
    // =====================================================
    @Transactional
    public Borrow rejectBorrow(Integer borrowId) {

        Borrow borrow = borrowRepo.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow not found"));

        if (!"PENDING".equals(borrow.getRequestStatus())) {
            throw new RuntimeException("Only pending requests can be rejected");
        }

        borrow.setRequestStatus("REJECTED");
        borrow.setBorrowStatus(null);

        return borrowRepo.save(borrow);
    }


    // =====================================================
    // RETURN BOOK
    // =====================================================
    @Transactional
    public Borrow returnBook(Integer borrowId) {

        Borrow borrow = borrowRepo.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow not found"));

        if ("RETURNED".equalsIgnoreCase(borrow.getBorrowStatus())) {
            throw new RuntimeException("Already returned");
        }

        Book book = borrow.getBook();

        book.setStock(book.getStock() + 1);
        book.setStatus("AVAILABLE");

        bookRepo.save(book);

        borrow.setBorrowStatus("RETURNED");
        borrow.setReturnDate(LocalDate.now());

        return borrowRepo.save(borrow);
    }

    // =====================================================
    // ADMIN: GET ALL BORROWS
    // =====================================================
    public List<Borrow> getAllBorrowRecords() {
        return borrowRepo.findAll();
    }


       // NEW METHOD: Get borrow reports with filters
    public List<BorrowReportDTO> getBorrowReports(LocalDate from, LocalDate to, String status) {
        List<Borrow> borrows;
        
        if (from != null && to != null && status != null && !status.isEmpty()) {
            borrows = borrowRepo.findByBorrowDateBetweenAndStatus(from, to, status);
        } else if (from != null && to != null) {
            borrows = borrowRepo.findByBorrowDateBetween(from, to);
        } else if (status != null && !status.isEmpty()) {
            borrows = borrowRepo.findByStatus(status);
        } else {
            borrows = borrowRepo.findAll();
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        return borrows.stream()
                .map(borrow -> {
                    String userName = borrow.getUser() != null ? borrow.getUser().getUserName() : "Unknown";
                    String bookTitle = borrow.getBook() != null ? borrow.getBook().getTitle() : "Unknown";
                    String borrowDate = borrow.getBorrowDate() != null ? borrow.getBorrowDate().format(formatter) : "N/A";
                    String borrowStatus = borrow.getStatus() != null ? borrow.getStatus() : "Pending";
                    
                    return new BorrowReportDTO(userName, bookTitle, borrowDate, borrowStatus);
                })
                .collect(Collectors.toList());
    }
    // =====================================================
    // USER: GET MY BORROWS
    // =====================================================
    public List<Borrow> getMyBorrowsByEmail(String email) {

        Optional<User> userOptional = userRepo.findByEmail(email);
        User user = userOptional.orElse(null);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        return borrowRepo.findByUserId(user.getId());
    }

    // =====================================================
    // ADMIN: DELETE BORROW
    // =====================================================
    public void deleteBorrow(Integer id) {

        if (!borrowRepo.existsById(id)) {
            throw new RuntimeException("Borrow not found");
        }

        borrowRepo.deleteById(id);
    }

    // =====================================================
    // ADMIN DASHBOARD STATS
    // =====================================================
public BorrowStatsDTO getBorrowStats() {
    BorrowStatsDTO dto = new BorrowStatsDTO();

 
 // 1. totalBooks - converts Long to int using .intValue()
Long totalBooks = bookRepo.count();  // Returns Long
dto.setTotalBooks(totalBooks.intValue());  // .intValue() converts Long to int

List<Borrow> borrows = borrowRepo.findAll();
    dto.setTotalBorrows(borrows.size());

// 2. Pending count - casts long to int
dto.setPending(
    (int) borrows.stream()           // ← (int) converts long to int
        .filter(b -> "PENDING".equalsIgnoreCase(b.getRequestStatus()))
        .count()                     // count() returns long
);

// 3. Approved count - casts long to int
dto.setApproved(
    (int) borrows.stream()           // ← (int) converts long to int
        .filter(b -> "APPROVED".equalsIgnoreCase(b.getRequestStatus()))
        .count()                     // count() returns long
);

// 4. Rejected count - casts long to int
dto.setRejected(
    (int) borrows.stream()           // ← (int) converts long to int
        .filter(b -> "REJECTED".equalsIgnoreCase(b.getRequestStatus())
                || "DELETED".equalsIgnoreCase(b.getRequestStatus()))
        .count()                     // count() returns long
);

// 5. Borrowed count - casts long to int
dto.setBorrowed(
    (int) borrows.stream()           // ← (int) converts long to int
        .filter(b -> "BORROWED".equalsIgnoreCase(b.getBorrowStatus()))
        .count()                     // count() returns long
);

// 6. Returned count - casts long to int
dto.setReturned(
    (int) borrows.stream()           // ← (int) converts long to int
        .filter(b -> "RETURNED".equalsIgnoreCase(b.getBorrowStatus()))
        .count()                 // count() returns long
);
    return dto;

}


    @Transactional
public Borrow payAndBorrow(Integer bookId, String email) {

    Book book = bookRepo.findById(Math.toIntExact(bookId))
            .orElseThrow(() -> new RuntimeException("Book not found"));

     Optional<User> userOptional = userRepo.findByEmail(email);
    User user = userOptional.orElse(null);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    if (book.getStock() <= 0) {
        throw new RuntimeException("Book not available");
    }

    double price = book.getPrice();

    if (user.getWalletBalance() < price) {
        throw new RuntimeException("Insufficient balance");
    }

    // deduct user wallet
    user.setWalletBalance(
        user.getWalletBalance() - price);

    // credit admin wallet
    Optional<User> adminOptional = userRepo.findFirstByAuthority("ADMIN");
    User admin = adminOptional.orElse(null);
    if (admin == null) {
        throw new RuntimeException("Admin not found");
    }

    admin.setWalletBalance(admin.getWalletBalance() + price);

    userRepo.save(user);
    userRepo.save(admin);

    // create borrow record
    Borrow borrow = new Borrow();
    borrow.setUser(user);
    borrow.setBook(book);
    borrow.setBorrowDate(LocalDate.now());
    borrow.setRequestStatus("APPROVED");
    borrow.setBorrowStatus("BORROWED");
    borrow.setDueDate(LocalDate.now().plusDays(7));

    book.setStock(book.getStock() - 1);
    bookRepo.save(book);

    return borrowRepo.save(borrow);
}

}