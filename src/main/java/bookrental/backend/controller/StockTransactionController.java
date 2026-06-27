package bookrental.backend.controller;

import bookrental.backend.entity.StockTransaction;
import bookrental.backend.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-transactions")
@CrossOrigin("*")
public class StockTransactionController {

    @Autowired
    private StockTransactionRepository stockTransactionRepository;

    // 📌 Get all StockTransactions (Admin / Super Admin)
    @GetMapping
    public List<StockTransaction> getAllStockTransactions() {
        return stockTransactionRepository.findAll();
    }

    // 📌 Get StockTransaction by ID
    @GetMapping("/{id}")
    public StockTransaction getById(@PathVariable Integer id) {
        return stockTransactionRepository.findById(id).orElse(null);
    }

    // 📌 Get StockTransactions by book
    @GetMapping("/book/{bookId}")
    public List<StockTransaction> getByBook(@PathVariable Integer bookId) {
        return stockTransactionRepository.findByBookId(bookId);
    }

    // 📌 Get StockTransactions by action (ADD or DEPRECIATE)
    @GetMapping("/action/{action}")
    public List<StockTransaction> getByAction(@PathVariable String action) {
        return stockTransactionRepository.findAll()
                .stream()
                .filter(t -> action.equalsIgnoreCase(t.getAction()))
                .toList();
    }

    // 📌 Get StockTransactions by action type (GIFT, PURCHASE, etc.)
    @GetMapping("/action-type/{actionType}")
    public List<StockTransaction> getByActionType(@PathVariable String actionType) {
        return stockTransactionRepository.findAll()
                .stream()
                .filter(t -> actionType.equalsIgnoreCase(t.getActionType()))
                .toList();
    }
}