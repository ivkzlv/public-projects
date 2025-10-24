package ru.projects.service.domain;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.projects.domain.Comment;
import ru.projects.domain.Post;
import ru.projects.domain.Tag;
import ru.projects.dto.comment.CommentDto;
import ru.projects.dto.comment.SaveCommentRequest;
import ru.projects.dto.post.PostDto;
import ru.projects.dto.post.SavePostRequest;
import ru.projects.exception.post.PostTitleAlreadyExists;
import ru.projects.exception.post.PostTitleNotFound;
import ru.projects.mapper.CommentMapper;
import ru.projects.mapper.PostMapper;
import ru.projects.repository.PostRepository;
import ru.projects.service.ImageService;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

  private final PostRepository postRepository;
  private final PostMapper postMapper;

  private final ImageService imageService;
  private final TagService tagService;

  private final CommentMapper commentMapper;

  @Transactional(readOnly = true)
  public Page<PostDto> getPosts(Pageable pageable) {
    return postRepository.findAll(pageable)
        .map(this::postToPostDto);
  }

  private PostDto postToPostDto(Post post) {
    return postMapper.postToPostDto(post,
        post.getComments()
            .size(),
        post.getTags()
            .stream()
            .map(Tag::getName)
            .collect(Collectors.toSet()));
  }

  @Transactional(readOnly = true)
  public PostDto getPost(String title) {

    Post post = postRepository.findByTitle(title)
        .orElseThrow(() -> new PostTitleNotFound(title));

    Set<String> tags = post.getTags()
        .stream()
        .map(Tag::getName)
        .collect(Collectors.toSet());

    return postMapper.postToPostDto(post, post.getComments().size(), tags);
  }

  @Transactional(readOnly = true)
  public List<CommentDto> getComments(String title) {

    Post post = postRepository.findByTitle(title)
        .orElseThrow(() -> new PostTitleNotFound(title));

    return post.getComments()
        .stream()
        .map(commentMapper::commentToCommentDto)
        .toList();
  }

  @Transactional
  public PostDto saveComment(String postTitle, SaveCommentRequest request) {

    Post post = postRepository.findByTitle(postTitle)
        .orElseThrow(() -> new PostTitleNotFound(postTitle));

    Set<Long> comments = post.getComments()
        .stream()
        .map(Comment::getId)
        .collect(Collectors.toSet());

    if (!comments.contains(request.getId())) {
      post.getComments().add(Comment.builder()
          .content(request.getContent())
          .post(post)
          .build());
    } // need edition

    Post result = postRepository.save(post);
    return postToPostDto(result);
  }

  @Transactional
  public PostDto savePost(SavePostRequest request, MultipartFile file) throws Exception {

    Post post = request.getId() != null
        ? postRepository.findById(request.getId()).orElse(new Post())
        : new Post();

    if (!request.getTitle().equals(post.getTitle())
        && postRepository.existsByTitle(request.getTitle())) {

      throw new PostTitleAlreadyExists(request.getTitle());
    }

    String fileId = file != null && !file.isEmpty()
        ? imageService.save(file)
        : post.getFileId();

    Post result = postMapper.savePostRequestToPost(post, request, fileId,
        tagService.saveTags(request.getTags()));

    postRepository.save(result);
    return postToPostDto(result);
  }
}
