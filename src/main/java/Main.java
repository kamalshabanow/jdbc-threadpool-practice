import domain.WalletTransaction;
import repository.AccountRepository;
import repository.TransactionRepository;
import repository.UserRepository;
import service.WalletService;

import java.math.BigDecimal;
import java.util.List;

public class Main {

  public static void main(String[] args) {
    UserRepository userRepository = new UserRepository();
    AccountRepository accountRepository = new AccountRepository();
    TransactionRepository transactionRepository = new TransactionRepository();

    WalletService walletService = new WalletService();

    Long kamalId = userRepository.create("Kamal Shabanov", "kamalshabanov2@gmail.com");
    Long anarId = userRepository.create("Anar Abdullayev", "anarabdullayev@gmail.com");

    Long kamalAccountId = accountRepository.create(kamalId);
    Long anarAccountId = accountRepository.create(anarId);

    walletService.deposit(kamalAccountId, new BigDecimal("100.00"));

    walletService.transfer(
        kamalAccountId,
        anarAccountId,
        new BigDecimal("30.00")
    );

    walletService.withdraw(
        anarAccountId,
        new BigDecimal("10.00")
    );

    BigDecimal kamalBalance = walletService.getBalance(kamalAccountId);
    BigDecimal anarBalance = walletService.getBalance(anarAccountId);

    System.out.println("Kamal balance: " + kamalBalance);
    System.out.println("Anar balance: " + anarBalance);

    List<WalletTransaction> kamalTransactions =
        transactionRepository.findByAccountId(kamalAccountId, 0, 10);

    for (WalletTransaction transaction : kamalTransactions) {
      System.out.println(
          "Transaction: " +
              transaction.getTransactionType() +
              ", amount: " + transaction.getAmount() +
              ", from: " + transaction.getFromAccountId() +
              ", to: " + transaction.getToAccountId() +
              ", createdAt: " + transaction.getCreatedAt()
      );
    }
  }
}