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
import java.util.Optional;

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
    
    System.out.println("=== DEBUG: Starting borrow process ===");
    System.out.println("Book ID: " + bookId);
    System.out.println("Email: " + email);
    System.out.println("Method: " + method);
    
    // Get book
    Book book = bookRepo.findById(bookId)
            .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
    System.out.println("Book found: " + book.getTitle() + ", Quantity: " + book.getQuantity() + ", Price: " + book.getPrice());
    
    // Get user
    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    System.out.println("User found: " + user.getUserName() + ", Balance: " + user.getWalletBalance());
    
    // Check if admin
    if ("ADMIN".equals(user.getAuthority())) {
        System.out.println("ERROR: Admin cannot borrow");
        throw new RuntimeException("Admin cannot borrow books");
    }
    
    // Check for overdue books
    List<Borrow> userBorrows = borrowRepo.findByUserId(user.getId());
    boolean hasOverdue = userBorrows.stream().anyMatch(b ->
            b.getDueDate() != null &&
            b.getReturnDate() == null &&
            b.getDueDate().isBefore(LocalDate.now())
    );
    
    if (hasOverdue) {
        System.out.println("ERROR: User has overdue books");
        throw new RuntimeException("You cannot borrow books. You have overdue books.");
    }
    
    // Check book availability
    if (book.getQuantity() <= 0) {
        System.out.println("ERROR: Book not available. Quantity: " + book.getQuantity());
        throw new RuntimeException("Book not available. No copies left.");
    }
    
    // Check if already requested or borrowed
    boolean alreadyRequested = borrowRepo.existsByUserAndBookAndRequestStatus(user, book, "PENDING");
    boolean alreadyBorrowed = borrowRepo.existsByUserAndBookAndBorrowStatus(user, book, "BORROWED");
    
    if (alreadyRequested) {
        System.out.println("ERROR: User already has a PENDING request for this book");
        throw new RuntimeException("You already have a pending request for this book");
    }
    
    if (alreadyBorrowed) {
        System.out.println("ERROR: User already borrowed this book");
        throw new RuntimeException("You have already borrowed this book");
    }
    
    // CHECK WALLET BALANCE FOR WALLET PAYMENTS
    if ("WALLET".equalsIgnoreCase(method)) {
        double bookPrice = book.getPrice();
        double userBalance = user.getWalletBalance();
        System.out.println("Wallet check - Book price: " + bookPrice + ", User balance: " + userBalance);
        
        if (userBalance < bookPrice) {
            System.out.println("ERROR: Insufficient balance");
            throw new RuntimeException("Insufficient wallet balance. Required: " + bookPrice + ", Available: " + userBalance);
        }
        
        // FOR WALLET PAYMENTS, WE SHOULD IMMEDIATELY DEDUCT AND APPROVE
        // Create transaction
        transactionService.createTransaction(user, book, method);
        
        // Deduct from user wallet
        user.setWalletBalance(userBalance - bookPrice);
        userRepo.save(user);
        System.out.println("Wallet deducted. New balance: " + user.getWalletBalance());
        
        // Add to admin wallet
        User admin = userRepo.findFirstByAuthority("ADMIN")
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        admin.setWalletBalance(admin.getWalletBalance() + bookPrice);
        userRepo.save(admin);
        
        // Create APPROVED borrow record (not PENDING)
        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setUser(user);
        borrow.setBorrowDate(LocalDate.now());
        borrow.setDueDate(LocalDate.now().plusDays(7));
        borrow.setRequestStatus("APPROVED");
        borrow.setBorrowStatus("BORROWED");
        borrow.setPaymentMethod(method);
        
        // Reduce book quantity
        book.setQuantity(book.getQuantity() - 1);
        if (book.getQuantity() == 0) {
            book.setStatus("NOT_AVAILABLE");
        }
        bookRepo.save(book);
        
        Borrow saved = borrowRepo.save(borrow);
        System.out.println("Wallet borrow APPROVED immediately. ID: " + saved.getId());
        return saved;
        
    } else {
        // For CASH payments, create PENDING request
        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setUser(user);
        borrow.setBorrowDate(LocalDate.now());
        borrow.setRequestStatus("PENDING");
        borrow.setBorrowStatus(null);
        borrow.setPaymentMethod(method);
        
        Borrow saved = borrowRepo.save(borrow);
        System.out.println("Cash borrow request PENDING. ID: " + saved.getId());
        return saved;
    }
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

    if (book.getQuantity() <= 0) {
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
    book.setQuantity(book.getQuantity() - 1);

    if (book.getQuantity() == 0) {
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

        List<Borrow> borrows = borrowRepo.findAll();

        BorrowStatsDTO dto = new BorrowStatsDTO();

        long totalBooks = bookRepo.count();
         dto.setTotalBooks(totalBooks);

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


    @Transactional
public Borrow payAndBorrow(Long bookId, String email) {

    Book book = bookRepo.findById(Math.toIntExact(bookId))
            .orElseThrow(() -> new RuntimeException("Book not found"));

     Optional<User> userOptional = userRepo.findByEmail(email);
    User user = userOptional.orElse(null);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    if (book.getQuantity() <= 0) {
        throw new RuntimeException("Book not available");
    }

    double price = book.getPrice();

    if (user.getWalletBalance() < price) {
        throw new RuntimeException("Insufficient balance");
    }

    // deduct user wallet
    user.setWalletBalance(user.getWalletBalance() - price);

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

    book.setQuantity(book.getQuantity() - 1);
    bookRepo.save(book);

    return borrowRepo.save(borrow);
}


@Transactional
public Borrow borrowBookByEmailV0(Integer bookId, String email, String method) {
    
    System.out.println("=== START borrowBookByEmail ===");
    System.out.println("Book ID: " + bookId);
    System.out.println("Email: " + email);
    System.out.println("Method: " + method);
    
    Book book = bookRepo.findById(bookId)
            .orElseThrow(() -> new RuntimeException("Book not found"));
    System.out.println("Book found: " + book.getTitle() + ", Quantity: " + book.getQuantity());
    
    Optional<User> userOptional = userRepo.findByEmail(email);
    User user = userOptional.orElse(null);
    
    if (user == null) {
        System.out.println("ERROR: User not found");
        throw new RuntimeException("User not found");
    }
    System.out.println("User found: " + user.getUserName() + ", Authority: " + user.getAuthority());
    
    if ("ADMIN".equals(user.getAuthority())) {
        System.out.println("ERROR: Admin cannot borrow");
        throw new RuntimeException("Admin cannot borrow books");
    }
    
    // OVERDUE CHECK
    List<Borrow> userBorrows = borrowRepo.findByUserId(user.getId());
    boolean hasOverdue = userBorrows.stream().anyMatch(b ->
            b.getDueDate() != null &&
            b.getReturnDate() == null &&
            b.getDueDate().isBefore(LocalDate.now())
    );
    
    if (hasOverdue) {
        System.out.println("ERROR: User has overdue books");
        throw new RuntimeException("You cannot borrow books. You have overdue books.");
    }
    System.out.println("Overdue check passed");
    
    if (book.getQuantity() <= 0) {
        System.out.println("ERROR: Book not available, Quantity: " + book.getQuantity());
        throw new RuntimeException("Book not available");
    }
    System.out.println("Availability check passed");
    
    boolean alreadyRequested =
            borrowRepo.existsByUserAndBookAndRequestStatus(user, book, "PENDING")
                    || borrowRepo.existsByUserAndBookAndBorrowStatus(user, book, "BORROWED");
    
    if (alreadyRequested) {
        System.out.println("ERROR: User already requested/borrowed this book");
        throw new RuntimeException("You already requested/borrowed this book");
    }
    System.out.println("Duplicate check passed");
    
    // Optional: Check wallet balance if using WALLET method
    if ("WALLET".equalsIgnoreCase(method)) {
        double bookPrice = book.getPrice();
        double userBalance = user.getWalletBalance();
        System.out.println("Wallet check - Book price: " + bookPrice + ", User balance: " + userBalance);
        
        if (userBalance < bookPrice) {
            System.out.println("ERROR: Insufficient wallet balance");
            throw new RuntimeException("Insufficient wallet balance. Required: " + bookPrice + ", Available: " + userBalance);
        }
    }
    
    Borrow borrow = new Borrow();
    borrow.setBook(book);
    borrow.setUser(user);
    borrow.setBorrowDate(LocalDate.now());
    borrow.setRequestStatus("PENDING");
    borrow.setBorrowStatus(null);
    borrow.setPaymentMethod(method);
    
    Borrow saved = borrowRepo.save(borrow);
    System.out.println("Borrow request created successfully with ID: " + saved.getId());
    System.out.println("=== END borrowBookByEmail ===");
    
    return saved;
}
}