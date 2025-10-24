package ru.projects.configuration;

import java.util.Locale;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

@Configuration
public class LocaleConfiguration {

  @Bean
  public LocaleResolver localeResolver(WebProperties properties) {
    Locale locale = properties.getLocale();
    if (locale == null) {
      locale = Locale.of("ru");
    }

    SessionLocaleResolver resolver = new SessionLocaleResolver();
    resolver.setDefaultLocale(locale);

    return resolver;
  }
}