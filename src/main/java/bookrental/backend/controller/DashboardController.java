package bookrental.backend.controller;

import bookrental.backend.entity.StockTransaction;
import bookrental.backend.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin("*")
public class DashboardController {

    @Autowired
    private StockTransactionRepository stockTransactionRepository;

    // ================= ADMIN DASHBOARD =================

    // 📚 All StockTransactions (Admin view)
    @GetMapping("/admin/stock-transactions")
    public List<StockTransaction> getAllStockTransactions() {
        return stockTransactionRepository.findAll();
    }

    // ================= SUPER ADMIN DASHBOARD =================

    // Get total stock added
    @GetMapping("/superadmin/total-stock-added")
    public Integer getTotalStockAdded() {
        return stockTransactionRepository.findAll()
                .stream()
                .filter(t -> "ADD".equalsIgnoreCase(t.getAction()))
                .mapToInt(StockTransaction::getStock)
                .sum();
    }

    // Get total stock removed
    @GetMapping("/superadmin/total-stock-removed")
    public Integer getTotalStockRemoved() {
        return stockTransactionRepository.findAll()
                .stream()
                .filter(t -> "DEPRECIATE".equalsIgnoreCase(t.getAction()))
                .mapToInt(StockTransaction::getStock)
                .sum();
    }

    // Get net stock balance
    @GetMapping("/superadmin/net-stock")
    public Integer getNetStock() {
        int added = stockTransactionRepository.findAll()
                .stream()
                .filter(t -> "ADD".equalsIgnoreCase(t.getAction()))
                .mapToInt(StockTransaction::getStock)
                .sum();
        
        int removed = stockTransactionRepository.findAll()
                .stream()
                .filter(t -> "DEPRECIATE".equalsIgnoreCase(t.getAction()))
                .mapToInt(StockTransaction::getStock)
                .sum();
        
        return added - removed;
    }
}