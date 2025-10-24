package ru.projects.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.projects.dto.BlogError;
import ru.projects.service.MessageService;

@RestControllerAdvice
@RequiredArgsConstructor
public class BlogExceptionHandler {

  private final MessageService messageService;

  @ExceptionHandler(Exception.class)
  public ResponseEntity<BlogError> processException(Exception e) {
    BlogError error = new BlogError();

    ResponseStatus responseStatus =
        AnnotationUtils.findAnnotation(e.getClass(), ResponseStatus.class);

    BodyBuilder builder;
    if (responseStatus != null) {
      builder = ResponseEntity.status(responseStatus.value());
      error.setCode("error." + responseStatus.value().value());
    } else {
      builder = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    if (e instanceof LocalizableException ex) {
      if (ex.getMessageCode() != null) {
        String message = messageService.render(ex.getMessageCode(), ex.getMessageArgs());
        error.setMessage(message);
      }
    }

    return builder.body(error);
  }
}
