package bookrental.backend.controller;

import bookrental.backend.entity.StockTransactionStatement;
import bookrental.backend.repository.StockTransactionStatementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statements")
public class StockTransactionStatementController {

    @Autowired
    private StockTransactionStatementRepository repository;

    @GetMapping
    public List<StockTransactionStatement> getAllStatements() {
        return repository.findAll();
    }
}