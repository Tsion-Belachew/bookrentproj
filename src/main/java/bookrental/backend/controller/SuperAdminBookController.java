package bookrental.backend.controller;

import bookrental.backend.entity.Book;
import bookrental.backend.repository.BookRepository;
import bookrental.backend.service.BookService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/super/books")
@CrossOrigin(origins = "http://localhost:4200")
public class SuperAdminBookController {

    private final BookRepository bookRepo;
    private final BookService bookService;

    public SuperAdminBookController(BookRepository bookRepo, BookService bookService) {
        this.bookRepo = bookRepo;
        this.bookService = bookService;
    }

    // ==================== SUPER ADMIN VIEWS ====================

    // 1. Get all pending requests (NEW, UPDATE, DELETE)
    @GetMapping("/pending-all")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<List<Book>> getAllPendingRequests() {
        List<Book> pendingRequests = bookRepo.findByApprovalStatusIn(
            List.of("PENDING", "PENDING_UPDATE", "PENDING_DELETE")
        );
        System.out.println("📊 Found " + pendingRequests.size() + " total pending requests");
        return ResponseEntity.ok(pendingRequests);
    }

    // 2. Get pending NEW books only
    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<List<Book>> getPendingBooks() {
        List<Book> pendingBooks = bookRepo.findByApprovalStatus("PENDING");
        System.out.println("📊 Found " + pendingBooks.size() + " pending new books");
        return ResponseEntity.ok(pendingBooks);
    }

    // 3. Get pending UPDATE requests only
    @GetMapping("/pending-updates")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<List<Book>> getPendingUpdates() {
        List<Book> pendingUpdates = bookRepo.findByApprovalStatus("PENDING_UPDATE");
        System.out.println("📊 Found " + pendingUpdates.size() + " pending update requests");
        return ResponseEntity.ok(pendingUpdates);
    }

    // 4. Get pending DELETE requests only
    @GetMapping("/pending-deletions")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<List<Book>> getPendingDeletions() {
        List<Book> pendingDeletions = bookRepo.findByApprovalStatus("PENDING_DELETE");
        System.out.println("📊 Found " + pendingDeletions.size() + " pending deletion requests");
        return ResponseEntity.ok(pendingDeletions);
    }

    // 5. Get all books (Super Admin full access)
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<List<Book>> getAllBooksForSuperAdmin() {
        List<Book> allBooks = bookRepo.findAll();
        System.out.println("📊 Returning " + allBooks.size() + " books for Super Admin");
        return ResponseEntity.ok(allBooks);
    }

    // ==================== SUPER ADMIN APPROVES ====================

    // 6. Approve NEW book
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> approveBook(@PathVariable Integer id) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING books can be approved
        if (!"PENDING".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING status. Current status: " + book.getApprovalStatus());
        }
        
        // Update book status
        book.setApprovalStatus("APPROVED");
        book.setStatus("AVAILABLE");
        book.setApprovedBy(getCurrentUsername());
        book.setApprovedAt(LocalDateTime.now());
        
        // Update available count
        if (book.getStock() != null && book.getIssued() != null) {
            book.setAvailable(book.getStock() - book.getIssued());
        }
        
        // Save and return
        Book savedBook = bookRepo.save(book);
        System.out.println("✅ New book approved successfully: " + savedBook.getTitle());
        return ResponseEntity.ok(savedBook);
    }

    // 7. Reject NEW book
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> rejectBook(@PathVariable Integer id, 
                                       @RequestBody(required = false) Map<String, String> rejectionData) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING books can be rejected
        if (!"PENDING".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING status. Current status: " + book.getApprovalStatus());
        }
        
        // Update book status
        book.setApprovalStatus("REJECTED");
        book.setStatus("REJECTED");
        
        // Get rejection reason if provided
        if (rejectionData != null && rejectionData.containsKey("reason")) {
            book.setRejectionReason(rejectionData.get("reason"));
        }
        
        book.setApprovedBy(getCurrentUsername());
        book.setApprovedAt(LocalDateTime.now());
        
        Book savedBook = bookRepo.save(book);
        System.out.println("❌ New book rejected: " + savedBook.getTitle());
        return ResponseEntity.ok(savedBook);
    }

    // 8. Approve UPDATE request
    @PutMapping("/approve-update/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> approveUpdate(@PathVariable Integer id) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING_UPDATE books can be approved
        if (!"PENDING_UPDATE".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING_UPDATE status. Current status: " + book.getApprovalStatus());
        }
        
        // Update book status to APPROVED
        book.setApprovalStatus("APPROVED");
        book.setStatus("AVAILABLE");
        book.setApprovedBy(getCurrentUsername());
        book.setApprovedAt(LocalDateTime.now());
        
        // Update available count
        if (book.getStock() != null && book.getIssued() != null) {
            book.setAvailable(book.getStock() - book.getIssued());
        }
        
        Book savedBook = bookRepo.save(book);
        System.out.println("✅ Book update approved successfully: " + savedBook.getTitle());
        return ResponseEntity.ok(savedBook);
    }

    // 9. Reject UPDATE request
    @PutMapping("/reject-update/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> rejectUpdate(@PathVariable Integer id, 
                                         @RequestBody(required = false) Map<String, String> rejectionData) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING_UPDATE books can be rejected
        if (!"PENDING_UPDATE".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING_UPDATE status. Current status: " + book.getApprovalStatus());
        }
        
        // Revert to APPROVED status (keep the old version)
        book.setApprovalStatus("APPROVED");
        book.setStatus("AVAILABLE");
        
        // Get rejection reason if provided
        if (rejectionData != null && rejectionData.containsKey("reason")) {
            book.setRejectionReason(rejectionData.get("reason"));
        }
        
        book.setApprovedBy(getCurrentUsername());
        book.setApprovedAt(LocalDateTime.now());
        
        // Update available count
        if (book.getStock() != null && book.getIssued() != null) {
            book.setAvailable(book.getStock() - book.getIssued());
        }
        
        Book savedBook = bookRepo.save(book);
        System.out.println("❌ Book update rejected for: " + savedBook.getTitle());
        return ResponseEntity.ok(savedBook);
    }

    // 10. Approve DELETE request
    @PutMapping("/approve-delete/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> approveDelete(@PathVariable Integer id) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING_DELETE books can be approved for deletion
        if (!"PENDING_DELETE".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING_DELETE status. Current status: " + book.getApprovalStatus());
        }
        
        // Delete the book permanently
        bookRepo.deleteById(id);
        System.out.println("🗑️ Book deleted permanently by Super Admin: " + book.getTitle());
        
        return ResponseEntity.ok("Book deleted permanently");
    }

    // 11. Reject DELETE request
    @PutMapping("/reject-delete/{id}")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> rejectDelete(@PathVariable Integer id, 
                                         @RequestBody(required = false) Map<String, String> rejectionData) {
        Optional<Book> bookOptional = bookRepo.findById(id);
        
        if (!bookOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book not found with ID: " + id);
        }
        
        Book book = bookOptional.get();
        
        // Only PENDING_DELETE books can be rejected for deletion
        if (!"PENDING_DELETE".equals(book.getApprovalStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Book is not in PENDING_DELETE status. Current status: " + book.getApprovalStatus());
        }
        
        // Restore book to APPROVED status
        book.setApprovalStatus("APPROVED");
        book.setStatus("AVAILABLE");
        
        // Get rejection reason if provided
        if (rejectionData != null && rejectionData.containsKey("reason")) {
            book.setRejectionReason(rejectionData.get("reason"));
        }
        
        book.setApprovedBy(getCurrentUsername());
        book.setApprovedAt(LocalDateTime.now());
        
        // Update available count
        if (book.getStock() != null && book.getIssued() != null) {
            book.setAvailable(book.getStock() - book.getIssued());
        }
        
        Book savedBook = bookRepo.save(book);
        System.out.println("❌ Deletion rejected for book: " + savedBook.getTitle());
        return ResponseEntity.ok("Deletion request rejected. Book restored to APPROVED status.");
    }

    // ==================== HELPER METHODS ====================
    
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return "SYSTEM";
    }
}