package org.wallet.exception;

public interface LocalizableException {

  Object[] getArgs();

  String getMessageCode();
}
