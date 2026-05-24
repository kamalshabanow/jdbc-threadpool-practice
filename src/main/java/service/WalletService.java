package service;

import config.DatabaseConfig;
import repository.AccountRepository;
import repository.TransactionRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class WalletService {

  private final AccountRepository accountRepository = new AccountRepository();
  private final TransactionRepository transactionRepository = new TransactionRepository();

  public void deposit(Long accountId, BigDecimal amount) {
    validateAmount(amount);

    try (Connection connection = DatabaseConfig.getConnection()) {
      connection.setAutoCommit(false);

      try {
        int affectedRows = accountRepository.increaseBalance(connection, accountId, amount);

        if (affectedRows == 0) {
          throw new RuntimeException("Account not found: " + accountId);
        }

        transactionRepository.create(
            connection,
            null,
            accountId,
            amount,
            "DEPOSIT"
        );

        connection.commit();
      } catch (Exception ex) {
        connection.rollback();
        throw ex;
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Deposit failed", ex);
    }
  }

  public void withdraw(Long accountId, BigDecimal amount) {
    validateAmount(amount);

    try (Connection connection = DatabaseConfig.getConnection()) {
      connection.setAutoCommit(false);

      try {
        int affectedRows = accountRepository.decreaseBalance(connection, accountId, amount);

        if (affectedRows == 0) {
          throw new RuntimeException("Account not found or insufficient balance: " + accountId);
        }

        transactionRepository.create(
            connection,
            accountId,
            null,
            amount,
            "WITHDRAW"
        );

        connection.commit();
      } catch (Exception ex) {
        connection.rollback();
        throw ex;
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Withdraw failed", ex);
    }
  }

  public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
    validateAmount(amount);

    if (fromAccountId.equals(toAccountId)) {
      throw new RuntimeException("Cannot transfer money to the same account");
    }

    try (Connection connection = DatabaseConfig.getConnection()) {
      connection.setAutoCommit(false);

      try {
        int decreasedRows = accountRepository.decreaseBalance(connection, fromAccountId, amount);

        if (decreasedRows == 0) {
          throw new RuntimeException("Sender account not found or insufficient balance: " + fromAccountId);
        }

        int increasedRows = accountRepository.increaseBalance(connection, toAccountId, amount);

        if (increasedRows == 0) {
          throw new RuntimeException("Receiver account not found: " + fromAccountId);
        }

        transactionRepository.create(
            connection,
            fromAccountId,
            toAccountId,
            amount,
            "TRANSFER"
        );

        connection.commit();
      } catch (Exception exception) {
        connection.rollback();
        throw exception;
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Transfer Failed", ex);
    }
  }

  public BigDecimal getBalance(Long accountId) {
    return accountRepository.findBalanceByAccountId(accountId)
        .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));
  }

  private void validateAmount(BigDecimal amount) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new RuntimeException("Amount must be greater than zero");
    }
  }
}
