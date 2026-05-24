package repository;

import config.DatabaseConfig;
import domain.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;


public class UserRepository {

  public Long create(String fullName, String email) {
    String sql = """
        INSERT INTO users (full_name, email)
        VALUES (?,?)
        """;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
    ) {
      ps.setString(1, fullName);
      ps.setString(2, email);

      int affectedRows = ps.executeUpdate();

      if (affectedRows == 0) {
        throw new RuntimeException("User was not created");
      }

      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getLong(1);
        }

        throw new RuntimeException("Generated user id was not returned");
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to create user", ex);
    }
  }

  public Optional<User> findById(Long id) {
    String sql = """
        SELECT id, full_name, email, created_at
        FROM users
        WHERE id = ?
        """;

    try (
        Connection connection = DatabaseConfig.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql)
    ) {

      ps.setLong(1, id);

      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
          return Optional.empty();
        }

        return Optional.of(mapToUser(rs));
      }

    } catch (SQLException ex) {
      throw new RuntimeException("Failed to find user by id: " + id, ex);
    }
  }

  private User mapToUser(ResultSet rs) throws SQLException {
    return new User(
        rs.getLong("id"),
        rs.getString("full_name"),
        rs.getString("email"),
        rs.getTimestamp("created_at").toLocalDateTime()
    );
  }
}
