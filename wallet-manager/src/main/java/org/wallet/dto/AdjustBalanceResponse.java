package org.wallet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import lombok.Getter;
import lombok.Setter;
import org.wallet.domain.OperationType;

@Getter
@Setter
public class AdjustBalanceResponse {

  private String walletId;

  private OperationType operationType;
  private BigDecimal amount;

  private LocalDateTime timestamp;

  private BigDecimal balance;
}
