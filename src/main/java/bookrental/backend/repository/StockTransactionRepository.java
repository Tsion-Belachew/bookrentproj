package bookrental.backend.repository;

import bookrental.backend.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Integer> {
    
    // Find by book ID - ADD THIS METHOD
    List<StockTransaction> findByBookId(Integer bookId);
    
    // Find by action (ADD or DEPRECIATE)
    List<StockTransaction> findByAction(String action);
    
    // Find by action type (GIFT, PURCHASE, etc.)
    List<StockTransaction> findByActionType(String actionType);
}