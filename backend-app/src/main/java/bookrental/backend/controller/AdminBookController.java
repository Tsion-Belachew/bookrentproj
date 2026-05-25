package bookrental.backend.controller;

import bookrental.backend.entity.Book;
import bookrental.backend.repository.BookRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/admin/books")
@CrossOrigin(origins = "http://localhost:4200")

public class AdminBookController {

    private final BookRepository bookRepo;

    public AdminBookController(BookRepository bookRepo) {
        this.bookRepo = bookRepo;
    }

    // CREATE/ADD
    @PostMapping
    public Book createBook(@RequestBody Book book) {
        return bookRepo.save(book);
    }

    // READ ALL/GET
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

     // DELETE
  @DeleteMapping("/{id}")
public ResponseEntity<Void> deleteBook(@PathVariable Integer id) {

    if (!bookRepo.existsById(id)) {
        return ResponseEntity.notFound().build();
    }

    bookRepo.deleteById(id);
    return ResponseEntity.noContent().build();
}


    // UPDATE
    @PutMapping("/{id}")
public ResponseEntity<Book> updateBook(@PathVariable Integer id, @RequestBody Book updated) {

    return bookRepo.findById(id)
            .map(book -> {
                book.setTitle(updated.getTitle());
                book.setAuthor(updated.getAuthor());
                book.setQuantity(updated.getQuantity());
                return ResponseEntity.ok(bookRepo.save(book));
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
}
}
   