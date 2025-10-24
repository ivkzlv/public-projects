package ru.projects.mapper;

import org.mapstruct.Mapper;
import ru.projects.domain.Comment;
import ru.projects.dto.comment.CommentDto;

@Mapper(componentModel = "spring")
public interface CommentMapper {

  CommentDto commentToCommentDto(Comment comment);
}
