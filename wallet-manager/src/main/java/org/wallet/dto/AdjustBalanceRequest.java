package org.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.UUID;
import org.wallet.domain.OperationType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdjustBalanceRequest {

  @NotBlank(message = "{validation.adjust_wallet_request.id.is_empty}")
  @UUID(message = "{validation.adjust_wallet_request.id.not_uuid}")
  private String walletId;

  @NotNull(message = "{validation.adjust_wallet_request.operation_type.is_empty}")
  private OperationType operationType;

  @NotNull(message = "{validation.adjust_wallet_request.amount.is_empty}")
  @DecimalMin(value = "0.01", message = "{validation.adjust_wallet_request.amount.less_or_equal_to_zero}")
  private BigDecimal amount;
}
