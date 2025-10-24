package org.wallet.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetWalletBalanceResponse {

  private String walletId;
  private BigDecimal balance;
}
