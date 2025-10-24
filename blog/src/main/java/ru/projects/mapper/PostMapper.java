package ru.projects.mapper;

import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.projects.domain.Post;
import ru.projects.domain.Tag;
import ru.projects.dto.post.PostDto;
import ru.projects.dto.post.PostViewDto;
import ru.projects.dto.post.SavePostRequest;

@Mapper(componentModel = "spring")
public interface PostMapper {

  @Mapping(target = "commentsCount", source = "commentsCount")
  @Mapping(target = "tags", source = "tags")
  PostDto postToPostDto(Post post, int commentsCount, Set<String> tags);

  @Mapping(target = "fileId", source = "fileId")
  @Mapping(target = "tags", source = "tags")
  @Mapping(target = "likesCount", ignore = true)
  @Mapping(target = "comments", ignore = true)
  Post savePostRequestToPost(@MappingTarget Post post, SavePostRequest request, String fileId, Set<Tag> tags);

  @Mapping(target = "tags", source = "tags")
  @Mapping(target = "comments", source = "comments")
  PostViewDto postToPostViewDto(Post post, Set<String> tags, Set<String> comments);
}
