package bookrental.backend.controller;

import bookrental.backend.dto.BorrowStatsDTO;
import bookrental.backend.entity.Borrow;
import bookrental.backend.service.BorrowService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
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
    @PutMapping("/approve/{id}") //  FIXED
     public ResponseEntity<Borrow> approveBorrow(
            @PathVariable Integer id,
            @RequestParam String method
    ) {
        System.out.println("the borrow approvalllllllll"+id);
        return ResponseEntity.ok(
                borrowService.approveBorrow(id, method)
        );
    }


     @GetMapping("/reports")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<BorrowReportDTO>> getBorrowReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(borrowService.getBorrowReports(from, to, status));
    }
    
    // ================= ADMIN: GET ALL BORROWS =================
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<Borrow> getAll() {
        return borrowService.getAllBorrowRecords();
    }

    // ================= USER: MY BORROWS =================
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('USER')")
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
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<Borrow> requestBorrow(@PathVariable Integer bookId, @RequestParam String method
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
    @PreAuthorize("hasAnyAuthority('USER','ADMIN')")
    public ResponseEntity<Borrow> returnBook(@PathVariable Integer borrowId) {
        return ResponseEntity.ok(
                borrowService.returnBook(borrowId)
        );
    }

    // ================= ADMIN: REJECT =================
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Borrow> reject(@PathVariable Integer id) {
        return ResponseEntity.ok(
                borrowService.rejectBorrow(id)
        );
    }

    // ================= ADMIN: DELETE =================
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        borrowService.deleteBorrow(id);
        return ResponseEntity.ok().build();
    }

    // ================= ADMIN: DASHBOARD STATS =================
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BorrowStatsDTO> getBorrowStats() {
        return ResponseEntity.ok(borrowService.getBorrowStats());
    }

//     @PostMapping("/pay-and-borrow/{bookId}")

// public ResponseEntity<?> payAndBorrow(@PathVariable Integer bookId, Authentication auth) {
//     String email = auth.getName();

//     try {
//         Borrow borrow = borrowService.payAndBorrow(bookId, email);
//         return ResponseEntity.ok(borrow);
//     } catch (Exception e) {
//         return ResponseEntity.badRequest().body(e.getMessage());
//     }
// }




}