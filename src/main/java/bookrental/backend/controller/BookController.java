package bookrental.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import bookrental.backend.entity.Book;
import bookrental.backend.service.BookService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

//BOOKLIST API
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:4200")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // ==================== PUBLIC ENDPOINTS ====================
    
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/approved")
    public List<Book> getApprovedBooks() {
        List<Book> books = bookService.getApprovedBooks();
        System.out.println("📊 Returning " + books.size() + " approved books");
        for (Book book : books) {
            System.out.println("Book: " + book.getTitle() + 
                ", Stock: " + book.getStock() + 
                ", Issued: " + book.getIssued() + 
                ", Available: " + book.getAvailable());
        }
        return books;
    }

    // ==================== ADMIN & SUPER ADMIN ENDPOINTS ====================
    
    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public List<Book> getAllBooksForAdminAndSuperAdmin() {
        List<Book> books = bookService.getAllBooks();
        System.out.println("📊 Returning " + books.size() + " books for Admin/Super Admin");
        for (Book book : books) {
            System.out.println("Book: " + book.getTitle() + 
                ", Approval: " + book.getApprovalStatus() +
                ", Stock: " + book.getStock());
        }
        return books;
    }

    // ==================== ADMIN SUBMITS REQUESTS ====================

    // 1. Admin submits NEW book for approval
    @PostMapping("/submit")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> submitBookForApproval(@RequestBody BookRequest bookRequest) {
        try {
            Book book = new Book();
            book.setTitle(bookRequest.getTitle());
            book.setAuthor(bookRequest.getAuthor());
            book.setIsbn(bookRequest.getIsbn());
            book.setCategory(bookRequest.getCategory());
            book.setEdition(bookRequest.getEdition());
            book.setYearPublished(bookRequest.getYearPublished());
            book.setPrice(bookRequest.getPrice());
            book.setStock(bookRequest.getStock());
            book.setIssued(0);
            book.setAvailable(bookRequest.getStock());
            book.setApprovalStatus("PENDING");
            book.setSubmittedBy(getCurrentUsername());
            book.setSubmittedAt(LocalDateTime.now());
            book.setStatus("PENDING");
            
            Book savedBook = bookService.addBook(book);
            System.out.println("📤 New book submitted for approval: " + savedBook.getTitle());
            return ResponseEntity.ok(savedBook);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to submit book: " + e.getMessage());
        }
    }

    // 2. Admin submits UPDATE request for approval
    @PutMapping("/submit-update/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> submitUpdateForApproval(@PathVariable Integer id, @RequestBody BookRequest bookRequest) {
        try {
            Book existingBook = bookService.getBookById(id);
            if (existingBook == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Book not found with ID: " + id);
            }
            
            // Store the current approved version for rollback if needed
            // Update the book with new values but set status to PENDING_UPDATE
            existingBook.setTitle(bookRequest.getTitle());
            existingBook.setAuthor(bookRequest.getAuthor());
            existingBook.setIsbn(bookRequest.getIsbn());
            existingBook.setCategory(bookRequest.getCategory());
            existingBook.setEdition(bookRequest.getEdition());
            existingBook.setYearPublished(bookRequest.getYearPublished());
            existingBook.setPrice(bookRequest.getPrice());
            existingBook.setStock(bookRequest.getStock());
            existingBook.setAvailable(bookRequest.getStock());
            
            // Set to PENDING_UPDATE for Super Admin approval
            existingBook.setApprovalStatus("PENDING_UPDATE");
            existingBook.setSubmittedBy(getCurrentUsername());
            existingBook.setSubmittedAt(LocalDateTime.now());
            existingBook.setStatus("PENDING_UPDATE");
            
            Book updatedBook = bookService.updateBook(id, existingBook);
            System.out.println("📤 Book update submitted for approval: " + updatedBook.getTitle());
            return ResponseEntity.ok("Book update submitted for Super Admin approval");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to submit update: " + e.getMessage());
        }
    }

    // 3. Admin submits DELETE request for approval
    @PostMapping("/submit-delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> submitDeleteForApproval(@PathVariable Integer id) {
        try {
            Book book = bookService.getBookById(id);
            if (book == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Book not found with ID: " + id);
            }
            
            // Check if book is already pending for deletion
            if ("PENDING_DELETE".equals(book.getApprovalStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Book deletion is already pending approval");
            }
            
            // Set to PENDING_DELETE for Super Admin approval
            book.setApprovalStatus("PENDING_DELETE");
            book.setSubmittedBy(getCurrentUsername());
            book.setSubmittedAt(LocalDateTime.now());
            book.setStatus("PENDING_DELETE");
            
            bookService.updateBook(id, book);
            System.out.println("📤 Book deletion request submitted for approval: " + book.getTitle());
            return ResponseEntity.ok("Book deletion request submitted for Super Admin approval");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to submit deletion request: " + e.getMessage());
        }
    }

    // ==================== TEST ENDPOINT ====================
    
    @GetMapping("/test-issued-available")
    public ResponseEntity<List<Map<String, Object>>> testIssuedAvailable() {
        List<Book> books = bookService.getApprovedBooks();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Book book : books) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", book.getId());
            map.put("title", book.getTitle());
            map.put("stock", book.getStock());
            map.put("issued", book.getIssued());
            map.put("available", book.getAvailable());
            result.add(map);
        }
        
        return ResponseEntity.ok(result);
    }

    // ==================== HELPER METHODS ====================
    
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return "unknown";
    }
}