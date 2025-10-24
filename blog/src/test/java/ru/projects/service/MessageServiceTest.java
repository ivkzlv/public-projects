package ru.projects.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import ru.projects.AbstractApplicationTest;

public class MessageServiceTest extends AbstractApplicationTest {

  @Autowired
  private MessageService messageService;

  @Autowired
  private MessageSource messageSource;

  @Test
  public void shouldRenderMessage() {

    String messageCode = "post.title.existed";
    String postTitle = "post_0";

    String expected = messageSource.getMessage(
        messageCode, new Object[]{postTitle}, LocaleContextHolder.getLocale());

    String actual = messageService.render(messageCode, postTitle);

    assertEquals(expected, actual);
  }
}
