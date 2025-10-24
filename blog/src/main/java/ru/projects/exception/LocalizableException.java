package ru.projects.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class LocalizableException extends RuntimeException {

  private final String messageCode;
  private final Object[] messageArgs;

  protected LocalizableException(String message, String messageCode) {

    super(message);
    this.messageCode = messageCode;
    this.messageArgs = null;
  }

  protected LocalizableException(String message, String messageCode, Object... messageArgs) {

    super(message);
    this.messageCode = messageCode;
    this.messageArgs = messageArgs;
  }

  protected LocalizableException(String message, Throwable cause, String messageCode,
      Object... messageArgs) {

    super(message, cause);
    this.messageCode = messageCode;
    this.messageArgs = messageArgs;
  }
}
