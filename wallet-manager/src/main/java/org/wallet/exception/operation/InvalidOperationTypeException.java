package org.wallet.exception.operation;

import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.wallet.domain.OperationType;
import org.wallet.exception.LocalizableException;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidOperationTypeException extends RuntimeException implements LocalizableException {

  private final String operationType;

  public InvalidOperationTypeException(String operationType) {
    super("Invalid operation type definition");

    this.operationType = operationType;
  }

  @Override
  public Object[] getArgs() {
    return new Object[]{operationType, Arrays.toString(OperationType.values())};
  }

  @Override
  public String getMessageCode() {
    return "error.operation_type.invalid_definition";
  }
}
