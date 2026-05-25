package bookrental.backend.controller;

import bookrental.backend.dto.BorrowStatsDTO;
import bookrental.backend.entity.Borrow;
import bookrental.backend.service.BorrowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// BORROW API

@RestController
@RequestMapping("/api/borrow")
@CrossOrigin(origins = "http://localhost:4200")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    // ================= ADMIN: APPROVE =================
    @PutMapping("/approve/{id}") // ✅ FIXED
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Borrow> approveBorrow(
            @PathVariable Integer id,
            @RequestParam String method
    ) {
        return ResponseEntity.ok(
                borrowService.approveBorrow(id, method)
        );
    }

    // ================= ADMIN: GET ALL BORROWS =================
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Borrow> getAll() {
        return borrowService.getAllBorrowRecords();
    }

    // ================= USER: MY BORROWS =================
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Borrow>> getMyBorrows() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(
                borrowService.getMyBorrowsByEmail(email)
        );
    }

    // ================= USER: REQUEST BORROW =================
    @PostMapping("/request/{bookId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Borrow> requestBorrow(@PathVariable Integer bookId,         @RequestParam String method
) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(
                borrowService.borrowBookByEmail(bookId, email, method)
        );
    }

    // ================= RETURN BOOK =================
    @PutMapping("/return/{borrowId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Borrow> returnBook(@PathVariable Integer borrowId) {
        return ResponseEntity.ok(
                borrowService.returnBook(borrowId)
        );
    }

    // ================= ADMIN: REJECT =================
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Borrow> reject(@PathVariable Integer id) {
        return ResponseEntity.ok(
                borrowService.rejectBorrow(id)
        );
    }

    // ================= ADMIN: DELETE =================
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        borrowService.deleteBorrow(id);
        return ResponseEntity.ok().build();
    }

    // ================= ADMIN: DASHBOARD STATS =================
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BorrowStatsDTO> getBorrowStats() {
        return ResponseEntity.ok(borrowService.getBorrowStats());
    }
}