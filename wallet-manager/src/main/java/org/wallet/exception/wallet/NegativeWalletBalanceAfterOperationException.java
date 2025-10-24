package org.wallet.exception.wallet;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.wallet.exception.LocalizableException;

@ResponseStatus(HttpStatus.CONFLICT)
public class NegativeWalletBalanceAfterOperationException extends RuntimeException implements LocalizableException {

  private final String walletId;
  private final BigDecimal walletBalance;
  private final BigDecimal amount;

  public NegativeWalletBalanceAfterOperationException(String walletId, BigDecimal walletBalance, BigDecimal amount) {
    super("Wallet balance below zero after operation");

    this.walletId = walletId;
    this.walletBalance = walletBalance;
    this.amount = amount;
  }

  @Override
  public Object[] getArgs() {
    return new Object[]{walletId, walletBalance, amount};
  }

  @Override
  public String getMessageCode() {
    return "error.wallet.negative_balance_after_operation";
  }
}
