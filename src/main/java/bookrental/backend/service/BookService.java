package bookrental.backend.service;

import bookrental.backend.entity.Book;
import bookrental.backend.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // ================= GET ALL BOOKS =================
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // ================= ADD BOOK =================
    public Book addBook(Book book) {

       if (book.getPrice() == null) {
            book.setPrice(0.0); // fallback
        }
            // Optional safety defaults
        if (book.getStatus() == null || book.getStatus().isEmpty()) {
            book.setStatus(book.getQuantity() > 0 ? "AVAILABLE" : "NOT_AVAILABLE");
        }

        return bookRepository.save(book);
    }

    // ================= DELETE BOOK =================
    public void deleteBook(Integer id) {

        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found");
        }

        bookRepository.deleteById(id);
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
        book.setQuantity(updatedBook.getQuantity());
        book.setPrice(updatedBook.getPrice());

        // Optional status auto-update (safe logic)
        if (book.getQuantity() > 0) {
            book.setStatus("AVAILABLE");
        } else {
            book.setStatus("NOT_AVAILABLE");
        }

        return bookRepository.save(book);
    }
}