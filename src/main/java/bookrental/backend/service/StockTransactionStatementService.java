package bookrental.backend.service;

import bookrental.backend.entity.StockTransactionStatement;
import bookrental.backend.repository.StockTransactionStatementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StockTransactionStatementService {

    @Autowired
    private StockTransactionStatementRepository statementRepository;

    public void saveStatement(
            String StockTransactionType,
            Double amount,
            Double previousBalance,
            Double currentBalance,
            String description,
            String performedBy
    ) {

        StockTransactionStatement statement = new StockTransactionStatement();

        statement.setStockTransactionType(StockTransactionType);
        statement.setAmount(amount);
        statement.setPreviousBalance(previousBalance);
        statement.setCurrentBalance(currentBalance);
        statement.setDescription(description);
        statement.setPerformedBy(performedBy);

        statementRepository.save(statement);
    }
}