package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConfig {

  private static final HikariDataSource datasource;

  static {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl("jdbc:postgresql://localhost:5432/wallet_db");
    config.setUsername("postgres");
    config.setPassword("kamal1964");

    config.setMaximumPoolSize(10);
    config.setMinimumIdle(2);
    config.setConnectionTimeout(30000);

    datasource = new HikariDataSource(config);
  }

  private DatabaseConfig() {
  }

  public static Connection getConnection() {
    try {
      return datasource.getConnection();
    } catch (SQLException ex) {
      throw new RuntimeException("Failed to get connection from pool", ex);
    }
  }
}
