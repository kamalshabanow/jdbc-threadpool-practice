package repository;

import config.DatabaseConfig;
import domain.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class AccountRepository {

  public Long create(Long userId) {
    String sql = """
        INSERT INTO accounts (user_id, balance)
        VALUES (?, ?)
        """;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
    ) {

      ps.setLong(1, userId);
      ps.setBigDecimal(2, BigDecimal.ZERO);

      int affectedRows = ps.executeUpdate();

      if (affectedRows == 0) {
        throw new RuntimeException("Account was not created");
      }

      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getLong(1);
        }

        throw new RuntimeException("Generated account id was not returned");
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to create account", ex);
    }
  }

  public Optional<Account> findById(Long id) {
    String sql = """
        SELECT id, user_id, balance, created_at
        FROM accounts
        WHERE id = ?
        """;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
    ) {
      ps.setLong(1, id);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          return Optional.empty();
        }

        return Optional.of(mapToAccount(rs));
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to find account by id: " + id, ex);
    }
  }

  public int increaseBalance(Connection connection, Long accountId, BigDecimal amount) throws SQLException {
    String sql = """
        UPDATE accounts
        SET balance = balance + ?
        WHERE id = ?
        """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setBigDecimal(1, amount);
      ps.setLong(2, accountId);

      return ps.executeUpdate();
    }
  }

  public int decreaseBalance(Connection connection, Long accountId, BigDecimal amount) throws SQLException {
    String sql = """
        UPDATE accounts
        SET balance = balance - ?
        WHERE id = ? AND balance >= ?
        """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setBigDecimal(1, amount);
      ps.setLong(2, accountId);
      ps.setBigDecimal(3, amount);

      return ps.executeUpdate();
    }
  }

  public Optional<BigDecimal> findBalanceByAccountId(Long accountId) {
    String sql = """
        SELECT balance
        FROM accounts
        WHERE id = ?
        """;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql);
    ) {
      ps.setLong(1, accountId);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          return Optional.empty();
        }

        return Optional.of(rs.getBigDecimal("balance"));
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to find balance by account id: " + accountId, ex);
    }
  }

  private Account mapToAccount(ResultSet rs) throws SQLException {
    return new Account(
        rs.getLong("id"),
        rs.getLong("user_id"),
        rs.getBigDecimal("balance"),
        rs.getTimestamp("created_at").toLocalDateTime()
    );
  }
}
