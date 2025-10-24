package org.wallet.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.wallet.exception.operation.InvalidOperationTypeException;

public enum OperationType {

  DEPOSIT, WITHDRAW;

  @JsonCreator
  public static OperationType fromString(String value) {
    try {
      return OperationType.valueOf(value.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new InvalidOperationTypeException(value);
    }
  }
}
