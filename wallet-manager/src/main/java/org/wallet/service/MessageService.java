package org.wallet.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

  private final MessageSource messageSource;

  public String render(String messageCode, Object... parameters) {
    return messageSource.getMessage(messageCode, parameters, LocaleContextHolder.getLocale());
  }
}