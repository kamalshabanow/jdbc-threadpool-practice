package domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletTransaction {

  private Long id;
  private Long fromAccountId;
  private Long toAccountId;
  private BigDecimal amount;
  private String transactionType;
  private LocalDateTime createdAt;

  public WalletTransaction(Long id, Long fromAccountId, Long toAccountId, BigDecimal amount, String transactionType,
                           LocalDateTime createdAt) {
    this.id = id;
    this.fromAccountId = fromAccountId;
    this.toAccountId = toAccountId;
    this.amount = amount;
    this.transactionType = transactionType;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public Long getFromAccountId() {
    return fromAccountId;
  }

  public Long getToAccountId() {
    return toAccountId;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getTransactionType() {
    return transactionType;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
