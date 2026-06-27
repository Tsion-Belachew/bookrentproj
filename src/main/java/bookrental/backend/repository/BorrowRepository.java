// package bookrental.backend.repository;

// import org.springframework.data.jpa.repository.JpaRepository;
// import bookrental.backend.entity.Book;
// import bookrental.backend.entity.Borrow;
// import bookrental.backend.entity.User;

// import java.util.List;

// public interface BorrowRepository extends JpaRepository<Borrow, Integer> {

//     // ================= REQUEST CHECK =================
//     boolean existsByUserAndBookAndRequestStatus(User user, Book book, String requestStatus);

//     // ================= BORROW CHECK =================
//     boolean existsByUserAndBookAndBorrowStatus(User user, Book book, String borrowStatus);

//     // ================= MY BORROWS =================
//     List<Borrow> findByUserId(Integer userId);
// }


package bookrental.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.Borrow;
import bookrental.backend.entity.User;

import java.time.LocalDate;
import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, Integer> {

    // ================= NATIVE QUERIES FOR REPORTS =================
    @Query(value = "SELECT * FROM borrows WHERE request_status = :status", nativeQuery = true)
    List<Borrow> findByStatus(@Param("status") String status);
    
    @Query(value = "SELECT * FROM borrows WHERE borrow_date BETWEEN :from AND :to", nativeQuery = true)
    List<Borrow> findByBorrowDateBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
    
    @Query(value = "SELECT * FROM borrows WHERE borrow_date BETWEEN :from AND :to AND request_status = :status", nativeQuery = true)
    List<Borrow> findByBorrowDateBetweenAndStatus(
        @Param("from") LocalDate from, 
        @Param("to") LocalDate to, 
        @Param("status") String status
    );

    // ================= REQUEST CHECK =================
    boolean existsByUserAndBookAndRequestStatus(User user, Book book, String requestStatus);

    // ================= BORROW CHECK =================
    boolean existsByUserAndBookAndBorrowStatus(User user, Book book, String borrowStatus);

    // ================= MY BORROWS =================
    List<Borrow> findByUserId(Integer userId);
}