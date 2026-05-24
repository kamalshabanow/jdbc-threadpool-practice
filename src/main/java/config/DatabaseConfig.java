package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

  private static final String URL = "jdbc:postgresql://localhost:5432/wallet_db";
  private static final String USERNAME = "postgres";
  private static final String PASSWORD = "kamal1964";

  private DatabaseConfig() {
  }

  public static Connection getConnection() {
    try {
      return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    } catch (SQLException e) {
      throw new RuntimeException("Failed to connect to database", e);
    }
  }
}
