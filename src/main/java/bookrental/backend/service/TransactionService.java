package bookrental.backend.service;

import bookrental.backend.entity.User;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.Transaction;
import bookrental.backend.repository.TransactionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public void createTransaction(User user, Book book, String method) {

        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setBook(book);
        tx.setPaymentMethod(method);
        tx.setAmount(book.getPrice());
        tx.setStatus("SUCCESS");

        transactionRepository.save(tx);
    }
}