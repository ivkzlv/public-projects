package ru.projects.dto.post;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostViewDto {

  private String title;
  private String content;
  private String fileId;
  private int likesCount;

  private Set<String> tags;
  private Set<String> comments;
}
