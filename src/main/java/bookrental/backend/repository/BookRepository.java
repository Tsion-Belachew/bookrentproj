package bookrental.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bookrental.backend.entity.Book;
import java.util.List;

@Repository

public interface BookRepository extends JpaRepository<Book, Integer> {
    List<Book> findByApprovalStatus(String status);

      // Find books by approval status
    
    // Find approved books (available for users)
    List<Book> findByApprovalStatusAndStatus(String approvalStatus, String status);
    
    // Find books by title, author, or ISBN (for search)
    List<Book> findByTitleContainingOrAuthorContainingOrIsbnContaining(String title, String author, String isbn);
    
    // New method for finding multiple statuses
    List<Book> findByApprovalStatusIn(List<String> approvalStatuses);

}