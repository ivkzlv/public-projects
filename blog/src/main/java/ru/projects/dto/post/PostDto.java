package ru.projects.dto.post;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostDto {

  private String title;
  private String content;
  private String fileId;
  private int likesCount;
  private int commentsCount;
  private Set<String> tags;
}
