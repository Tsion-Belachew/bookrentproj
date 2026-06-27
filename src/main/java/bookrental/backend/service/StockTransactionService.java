package bookrental.backend.service;

import bookrental.backend.entity.Book;
import bookrental.backend.entity.StockTransaction;
import bookrental.backend.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class StockTransactionService {

    @Autowired
    private StockTransactionRepository stockTransactionRepository;

    public void createStockTransaction(Book book, String action, String actionType, 
                                       Integer stock, Integer previousStock, 
                                       Integer newStock, String performedBy, String notes) {
        StockTransaction tx = new StockTransaction();
        tx.setBook(book);
        tx.setAction(action);
        tx.setActionType(actionType);
        tx.setStock(stock);
        tx.setPreviousStock(previousStock);
        tx.setNewStock(newStock);
        tx.setPerformedBy(performedBy);
        tx.setNotes(notes);
        tx.setPerformedAt(LocalDateTime.now());

        stockTransactionRepository.save(tx);
    }
}