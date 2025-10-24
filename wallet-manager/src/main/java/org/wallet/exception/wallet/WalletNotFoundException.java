package org.wallet.exception.wallet;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.wallet.exception.LocalizableException;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class WalletNotFoundException extends RuntimeException implements LocalizableException {

  private final String walletId;

  public WalletNotFoundException(String walletId) {
    super("Wallet not found");

    this.walletId = walletId;
  }

  @Override
  public Object[] getArgs() {
    return new Object[]{walletId};
  }

  @Override
  public String getMessageCode() {
    return "error.wallet.not_found";
  }
}
