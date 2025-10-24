package ru.projects.exception.post;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.projects.exception.LocalizableException;

@ResponseStatus(HttpStatus.CONFLICT)
public class PostTitleAlreadyExists extends LocalizableException {

  public PostTitleAlreadyExists(String title) {
    super("post with title " + title + " already existed", "post.title.existed", title);
  }
}
