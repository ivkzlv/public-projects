package org.wallet.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.wallet.dto.WalletManagerError;
import org.wallet.exception.operation.InvalidOperationTypeException;
import org.wallet.service.MessageService;

@RestControllerAdvice
@RequiredArgsConstructor
public class WalletManagerExceptionHandler {

  private final MessageService messageService;

  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
  public List<WalletManagerError> processValidationExceptions(Exception ex) {
    if (ex instanceof MethodArgumentNotValidException argumentNotValidException) {
      return argumentNotValidException.getBindingResult().getAllErrors()
          .stream().map(error -> new WalletManagerError(error.getDefaultMessage()))
          .toList();
    }

    ConstraintViolationException constraintViolationException = (ConstraintViolationException) ex;
    return constraintViolationException.getConstraintViolations()
        .stream().map(error -> new WalletManagerError(error.getMessage()))
        .toList();
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<WalletManagerError> processException(Exception ex) {
    WalletManagerError error = new WalletManagerError();

    ResponseStatus responseStatus = AnnotationUtils.findAnnotation(ex.getClass(), ResponseStatus.class);

    BodyBuilder builder;
    if (responseStatus != null) {
      builder = ResponseEntity.status(responseStatus.value());
    } else {
      builder = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    Throwable cause = ex.getCause();
    while (cause != null) {
      if (cause instanceof InvalidOperationTypeException operationTypeException) {
        builder = ResponseEntity.status(HttpStatus.BAD_REQUEST);
        ex = operationTypeException;
      }

      cause = cause.getCause();
    }

    if (ex instanceof LocalizableException localizableException) {
      if (localizableException.getMessageCode() != null) {
        String message = messageService.render(localizableException.getMessageCode(), localizableException.getArgs());
        error.setMessage(message);
      }
    }

    return builder.body(error);
  }
}
