package ru.projects.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

  private final MessageSource messageSource;
  private final MessageSourceAutoConfiguration messageSourceAutoConfiguration;

  public String render(String messageCode, Object... parameters) {
    return messageSource.getMessage(messageCode, parameters, LocaleContextHolder.getLocale());
  }
}
