package org.wallet.config;

import java.util.Locale;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContextHolder;

@Configuration
public class LocaleConfig {

  public LocaleConfig(WebProperties webProperties) {
    Locale locale = webProperties.getLocale();
    if (locale == null) {
      locale = new Locale("ru");
    }

    LocaleContextHolder.setDefaultLocale(locale);
    Locale.setDefault(locale);
  }
}
