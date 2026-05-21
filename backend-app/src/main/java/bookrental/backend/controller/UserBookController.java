package bookrental.backend.controller;

import bookrental.backend.entity.Book;
import bookrental.backend.repository.BookRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/user/books")
@CrossOrigin(origins = "http://localhost:4200")

public class UserBookController {

    private final BookRepository bookRepository;

    public UserBookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // 👇 USER CAN VIEW ALL BOOKS
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // 👇 VIEW SINGLE BOOK
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Integer id) {
        Optional<Book> book = bookRepository.findById(id);
        return book.orElse(null);
    }
}