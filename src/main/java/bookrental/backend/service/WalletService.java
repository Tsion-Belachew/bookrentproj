package bookrental.backend.service;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WalletService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StockTransactionStatementService statementService;

    //  DEPOSIT (Recharge wallet)
    public void deposit(User user, Double amount) {

        Double previous = user.getWalletBalance();
        Double updated = previous + amount;

        user.setWalletBalance(updated);
        userRepository.save(user);

        statementService.saveStatement(
                "DEPOSIT",
                amount,
                previous,
                updated,
                "Wallet recharge",
                user.getEmail()
        );
    }

    //  WITHDRAW (Book payment / fine)
    public void withdraw(User user, Double amount, String reason) {

        Double previous = user.getWalletBalance();
        Double updated = previous - amount;

        user.setWalletBalance(updated);
        userRepository.save(user);

        statementService.saveStatement(
                "WITHDRAWAL",
                amount,
                previous,
                updated,
                reason,
                user.getEmail()
        );
    }
}