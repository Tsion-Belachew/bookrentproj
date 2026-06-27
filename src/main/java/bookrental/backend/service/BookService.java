package bookrental.backend.service;

import bookrental.backend.entity.Book;
import bookrental.backend.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Helper method to get current user
    private String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "SYSTEM";
    }

    // In BookService.java, add these methods:
    public List<Book> getApprovedBooks() {
        List<Book> books = bookRepository.findByApprovalStatus("APPROVED");
        // Log the data to see if stock, issued, available are being fetched
        for (Book book : books) {
            logger.info("Approved Book: {}, Stock: {}, Issued: {}, Available: {}", 
                book.getTitle(), book.getStock(), book.getIssued(), book.getAvailable());
        }
        return books;
    }

    public List<Book> getPendingBooks() {
        List<Book> books = bookRepository.findByApprovalStatus("PENDING");
        for (Book book : books) {
            logger.info("Pending Book: {}, Stock: {}, Issued: {}, Available: {}", 
                book.getTitle(), book.getStock(), book.getIssued(), book.getAvailable());
        }
        return books;
    }

    // ================= GET ALL BOOKS =================
    public List<Book> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        // Log the data to see if stock, issued, available are being fetched
        for (Book book : books) {
            logger.info("Book: {}, Stock: {}, Issued: {}, Available: {}", 
                book.getTitle(), book.getStock(), book.getIssued(), book.getAvailable());
        }
        return books;
    }

    // get book by id
    public Book getBookById(Integer id) {
        return bookRepository.findById(id).orElse(null);
    }

    // ================= ADD BOOK =================
    public Book addBook(Book book) {

        if (book.getPrice() == null) {
            book.setPrice(0.0); // fallback
        }
        // Optional safety defaults
        if (book.getStatus() == null || book.getStatus().isEmpty()) {
            book.setStatus(book.getStock() > 0 ? "AVAILABLE" : "NOT_AVAILABLE");
        }

        // Set default values if null
        if (book.getStock() == null) {
            book.setStock(0);
        }
        if (book.getIssued() == null) {
            book.setIssued(0);
        }
        if (book.getAvailable() == null) {
            book.setAvailable(book.getStock() - book.getIssued());
        }

        logger.info("Adding Book: {}, Stock: {}, Issued: {}, Available: {}", 
            book.getTitle(), book.getStock(), book.getIssued(), book.getAvailable());

        return bookRepository.save(book);
    }

    // ================= DELETE BOOK =================
    public void deleteBook(Integer id) {

        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found");
        }

        bookRepository.deleteById(id);
        logger.info("Deleted Book with ID: {}", id);
    }

    // ================= UPDATE BOOK =================
    public Book updateBook(Integer id, Book updatedBook) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setTitle(updatedBook.getTitle());
        book.setAuthor(updatedBook.getAuthor());
        book.setIsbn(updatedBook.getIsbn());
        book.setCategory(updatedBook.getCategory());
        book.setEdition(updatedBook.getEdition());
        book.setYearPublished(updatedBook.getYearPublished());
        
        // Update stock if provided
        if (updatedBook.getStock() != null) {
            book.setStock(updatedBook.getStock());
        }
        book.setPrice(updatedBook.getPrice());

        // Ensure issued and available are set
        if (book.getIssued() == null) {
            book.setIssued(0);
        }
        // Recalculate available
        book.setAvailable(book.getStock() - book.getIssued());

        // Optional status auto-update (safe logic)
        if (book.getStock() > 0) {
            book.setStatus("AVAILABLE");
        } else {
            book.setStatus("NOT_AVAILABLE");
        }

        logger.info("Updated Book: {}, Stock: {}, Issued: {}, Available: {}", 
            book.getTitle(), book.getStock(), book.getIssued(), book.getAvailable());

        return bookRepository.save(book);
    }

    // ================= APPROVE BOOK =================
    public Book approveBook(Integer bookId) {
        // Find the book by ID
        Book book = bookRepository.findById(Math.toIntExact(bookId))
            .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        // Log before update
        logger.info("📖 Approving book: {}, ID: {}", book.getTitle(), bookId);
        logger.info("📊 Current status: {}, Stock: {}, Issued: {}, Available: {}", 
            book.getApprovalStatus(), book.getStock(), book.getIssued(), book.getAvailable());
        
        // Update the approval status
        book.setApprovalStatus("APPROVED");
        book.setStatus("AVAILABLE");
        book.setApprovedBy(getCurrentUser());
        book.setApprovedAt(LocalDateTime.now());
        
        // Recalculate available
        book.setAvailable(book.getStock() - book.getIssued());
        
        // 🔥 CRITICAL: Save the changes to the database
        Book savedBook = bookRepository.save(book);
        
        // Log after update
        logger.info("✅ Book approved successfully!");
        logger.info("📊 New status: {}, Stock: {}, Issued: {}, Available: {}", 
            savedBook.getApprovalStatus(), savedBook.getStock(), savedBook.getIssued(), savedBook.getAvailable());
        
        return savedBook;
    }

    // ================= REJECT BOOK =================
    public Book rejectBook(Integer bookId, String reason) {
        // Find the book by ID
        Book book = bookRepository.findById(Math.toIntExact(bookId))
            .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        // Log before update
        logger.info("📖 Rejecting book: {}, ID: {}", book.getTitle(), bookId);
        logger.info("📊 Current status: {}, Stock: {}, Issued: {}, Available: {}", 
            book.getApprovalStatus(), book.getStock(), book.getIssued(), book.getAvailable());
        
        // Update the rejection status
        book.setApprovalStatus("REJECTED");
        book.setStatus("REJECTED");
        book.setRejectionReason(reason);
        book.setApprovedBy(getCurrentUser());
        book.setApprovedAt(LocalDateTime.now());
        
        // 🔥 CRITICAL: Save the changes to the database
        Book savedBook = bookRepository.save(book);
        
        // Log after update
        logger.info("❌ Book rejected successfully!");
        logger.info("📊 New status: {}, Stock: {}, Issued: {}, Available: {}", 
            savedBook.getApprovalStatus(), savedBook.getStock(), savedBook.getIssued(), savedBook.getAvailable());
        
        return savedBook;
    }
}