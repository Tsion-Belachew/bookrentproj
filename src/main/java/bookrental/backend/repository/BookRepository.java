package bookrental.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import bookrental.backend.entity.Book;

public interface BookRepository extends JpaRepository<Book, Integer> {
}