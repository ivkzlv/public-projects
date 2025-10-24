package ru.projects.exception.post;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.projects.exception.LocalizableException;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PostTitleNotFound extends LocalizableException {

  public PostTitleNotFound(String title) {
    super("post with title " + title + " not found", "post.title.not_found", title);
  }
}
