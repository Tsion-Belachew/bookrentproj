package bookrental.backend.controller;

import bookrental.backend.dto.BorrowStatsDTO;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.Borrow;
import bookrental.backend.entity.User;
import bookrental.backend.repository.BookRepository;
import bookrental.backend.repository.BorrowRepository;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.service.BorrowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class BorrowController {

    private final BorrowService borrowService;
    private final UserRepository userRepo;
    private final BookRepository bookRepo;
    private final BorrowRepository borrowRepo;

    public BorrowController(BorrowService borrowService, 
                           UserRepository userRepo,
                           BookRepository bookRepo,
                           BorrowRepository borrowRepo) {
        this.borrowService = borrowService;
        this.userRepo = userRepo;
        this.bookRepo = bookRepo;
        this.borrowRepo = borrowRepo;
    }

    // ================= USER: REQUEST BORROW =================
    @PostMapping("/request/{bookId}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> requestBorrow(
            @PathVariable Integer bookId, 
            @RequestParam String method) {
        try {
            // Get email from Security Context (more secure)
            String userEmail = SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getName();
            
            System.out.println("Borrow request - Book ID: " + bookId);
            System.out.println("Payment Method: " + method);
            System.out.println("User Email: " + userEmail);
            
            Borrow borrow = borrowService.borrowBookByEmail(bookId, userEmail, method);
            
            return ResponseEntity.ok(borrow);
            
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to process borrow request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ================= DEBUG: USER STATUS =================
    @GetMapping("/debug/user-status")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> getUserStatus() {
        try {
            String email = SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getName();
            
            User user = userRepo.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            // Check book status
            Book book = bookRepo.findById(1).orElse(null);
            
            Map<String, Object> status = new HashMap<>();
            status.put("userEmail", email);
            status.put("userAuthority", user.getAuthority());
            status.put("userWalletBalance", user.getWalletBalance());
            status.put("userStatus", user.getStatus());
            
            if (book != null) {
                status.put("bookId", book.getId());
                status.put("bookTitle", book.getTitle());
                status.put("bookQuantity", book.getQuantity());
                status.put("bookPrice", book.getPrice());
                status.put("bookStatus", book.getStatus());
            }
            
            // Check if user has any overdue books
            List<Borrow> userBorrows = borrowRepo.findByUserId(user.getId());
            boolean hasOverdue = userBorrows.stream().anyMatch(b ->
                    b.getDueDate() != null &&
                    b.getReturnDate() == null &&
                    b.getDueDate().isBefore(LocalDate.now())
            );
            status.put("hasOverdueBooks", hasOverdue);
            
            // Check if already requested this book
            boolean alreadyRequested = false;
            if (book != null) {
                alreadyRequested = borrowRepo.existsByUserAndBookAndRequestStatus(user, book, "PENDING");
                status.put("alreadyRequested", alreadyRequested);
            }
            
            return ResponseEntity.ok(status);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // ================= ADMIN: APPROVE =================
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> approveBorrow(
            @PathVariable Integer id,
            @RequestParam(required = false) String method
    ) {
        try {
            Borrow borrow = borrowService.approveBorrow(id, method);
            return ResponseEntity.ok(borrow);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ================= ADMIN: GET ALL BORROWS =================
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<Borrow>> getAll() {
        return ResponseEntity.ok(borrowService.getAllBorrowRecords());
    }

    // ================= USER: MY BORROWS =================
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<List<Borrow>> getMyBorrows() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
        
        return ResponseEntity.ok(borrowService.getMyBorrowsByEmail(email));
    }

    // ================= RETURN BOOK =================
    @PutMapping("/return/{borrowId}")
    @PreAuthorize("hasAnyAuthority('USER','ADMIN')")
    public ResponseEntity<?> returnBook(@PathVariable Integer borrowId) {
        try {
            Borrow borrow = borrowService.returnBook(borrowId);
            return ResponseEntity.ok(borrow);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ================= ADMIN: REJECT =================
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> reject(@PathVariable Integer id) {
        try {
            Borrow borrow = borrowService.rejectBorrow(id);
            return ResponseEntity.ok(borrow);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ================= ADMIN: DELETE =================
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        borrowService.deleteBorrow(id);
        return ResponseEntity.ok().build();
    }

    // ================= ADMIN: DASHBOARD STATS =================
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BorrowStatsDTO> getBorrowStats() {
        return ResponseEntity.ok(borrowService.getBorrowStats());
    }
}