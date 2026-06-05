package bookrental.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.Borrow;
import bookrental.backend.entity.User;

import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, Integer> {

    // ================= REQUEST CHECK =================
    boolean existsByUserAndBookAndRequestStatus(User user, Book book, String requestStatus);

    // ================= BORROW CHECK =================
    boolean existsByUserAndBookAndBorrowStatus(User user, Book book, String borrowStatus);

    // ================= MY BORROWS =================
    List<Borrow> findByUserId(Integer userId);
}