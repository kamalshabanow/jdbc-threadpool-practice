package repository;

import config.DatabaseConfig;
import domain.WalletTransaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

  public void create(
      Connection connection,
      Long fromAccountId,
      Long toAccountId,
      BigDecimal amount,
      String transactionType
  ) throws SQLException {
    String sql = """
        INSERT INTO wallet_transactions
        (from_account_id, to_account_id, amount, transaction_type)
        VALUES (?, ?, ?, ?)
        """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      if (fromAccountId == null) {
        ps.setNull(1, Types.BIGINT);
      } else {
        ps.setLong(1, fromAccountId);
      }

      if (toAccountId == null) {
        ps.setNull(2, Types.BIGINT);
      } else {
        ps.setLong(2, toAccountId);
      }

      ps.setBigDecimal(3, amount);
      ps.setString(4, transactionType);

      ps.executeUpdate();
    }
  }

  public List<WalletTransaction> findByAccountId(Long accountId, int page, int size) {
    String sql = """
        SELECT id, from_account_id, to_account_id, amount, transaction_type, created_at
        FROM wallet_transactions
        WHERE from_account_id = ? OR to_account_id = ?
        ORDER BY created_at DESC
        LIMIT ?
        OFFSET ?
        """;

    int offset = page * size;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql);
    ) {

      ps.setLong(1, accountId);
      ps.setLong(2, accountId);
      ps.setInt(3, size);
      ps.setInt(4, offset);

      try (ResultSet rs = ps.executeQuery()) {
        List<WalletTransaction> transactions = new ArrayList<>();

        while (rs.next()) {
          transactions.add(mapToTransaction(rs));
        }

        return transactions;
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to find transactions by account id: " + accountId, ex);
    }
  }

  private WalletTransaction mapToTransaction(ResultSet rs) throws SQLException {
    Long fromAccountId = rs.getLong("from_account_id");

    if (rs.wasNull()) {
      fromAccountId = null;
    }

    Long toAccountId = rs.getLong("to_account_id");

    if (rs.wasNull()) {
      toAccountId = null;
    }

    return new WalletTransaction(
        rs.getLong("id"),
        fromAccountId,
        toAccountId,
        rs.getBigDecimal("amount"),
        rs.getString("transaction_type"),
        rs.getTimestamp("created_at").toLocalDateTime()
    );
  }
}
