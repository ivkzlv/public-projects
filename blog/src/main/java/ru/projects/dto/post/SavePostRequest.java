package ru.projects.dto.post;

import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.NonNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavePostRequest {

  private Long id;

  @NonNull
  private String title;
  @NonNull
  private String content;

  private String fileId;

  @Builder.Default
  private Set<String> tags = new HashSet<>();
}
