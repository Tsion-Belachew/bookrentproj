package bookrental.backend.service;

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
import java.util.List;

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

        User user = userRepo.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if ("ROLE_ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Admin cannot borrow books");
        }

        // =====================================================
        // ✅ OVERDUE CHECK (SAFE ADDITION)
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

        if (book.getQuantity() <= 0) {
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
    public Borrow approveBorrow(Integer borrowId,  String method) {

        Borrow borrow = borrowRepo.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow not found"));

        if (!"PENDING".equals(borrow.getRequestStatus())) {
            throw new RuntimeException("Only pending requests can be approved");
        }

        Book book = borrow.getBook();
            User user = borrow.getUser();


        if (book.getQuantity() <= 0) {
            throw new RuntimeException("Book not available");
        }

 // 💳 PAYMENT LOGIC 
    if ("WALLET".equals(method)) {
        if (user.getWalletBalance() < book.getPrice()) {
            throw new RuntimeException("Insufficient balance");
        }
        user.setWalletBalance(user.getWalletBalance() - book.getPrice());
    }

    // CARD → simulate success
    // (you can randomize failure later)

    // save transaction
    transactionService.createTransaction(user, book, method);


        book.setQuantity(book.getQuantity() - 1);

        if (book.getQuantity() == 0) {
            book.setStatus("NOT_AVAILABLE");
        }

        bookRepo.save(book);

        borrow.setRequestStatus("APPROVED");
        borrow.setBorrowStatus("BORROWED");
        borrow.setDueDate(LocalDate.now().plusDays(7));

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

        book.setQuantity(book.getQuantity() + 1);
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

    // =====================================================
    // USER: GET MY BORROWS
    // =====================================================
    public List<Borrow> getMyBorrowsByEmail(String email) {

        User user = userRepo.findByEmail(email);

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

        List<Borrow> borrows = borrowRepo.findAll();

        BorrowStatsDTO dto = new BorrowStatsDTO();

        dto.setTotalBorrows(borrows.size());

        dto.setPending(
                borrows.stream()
                        .filter(b -> "PENDING".equalsIgnoreCase(b.getRequestStatus()))
                        .count()
        );

        dto.setApproved(
                borrows.stream()
                        .filter(b -> "APPROVED".equalsIgnoreCase(b.getRequestStatus()))
                        .count()
        );

        dto.setRejected(
                borrows.stream()
                        .filter(b -> "REJECTED".equalsIgnoreCase(b.getRequestStatus())
                                || "DELETED".equalsIgnoreCase(b.getRequestStatus()))
                        .count()
        );

        dto.setBorrowed(
                borrows.stream()
                        .filter(b -> "BORROWED".equalsIgnoreCase(b.getBorrowStatus()))
                        .count()
        );

        dto.setReturned(
                borrows.stream()
                        .filter(b -> "RETURNED".equalsIgnoreCase(b.getBorrowStatus()))
                        .count()
        );

        return dto;
    }

}