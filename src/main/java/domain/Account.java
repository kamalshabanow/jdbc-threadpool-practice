package domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {

  private Long id;
  private Long userId;
  private BigDecimal balance;
  private LocalDateTime createdAt;

  public Account(Long id, Long userId, BigDecimal balance, LocalDateTime createdAt) {
    this.id = id;
    this.userId = userId;
    this.balance = balance;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public Long getUserId() {
    return userId;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
