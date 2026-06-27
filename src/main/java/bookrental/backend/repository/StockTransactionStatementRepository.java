package bookrental.backend.repository;

import bookrental.backend.entity.StockTransactionStatement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionStatementRepository
        extends JpaRepository<StockTransactionStatement, Integer> {
}