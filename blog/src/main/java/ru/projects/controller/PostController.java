package ru.projects.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.projects.dto.comment.CommentDto;
import ru.projects.dto.comment.SaveCommentRequest;
import ru.projects.dto.post.PostDto;
import ru.projects.dto.post.SavePostRequest;
import ru.projects.service.domain.PostService;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PostController {

  private final PostService postService;

  @GetMapping("/posts")
  public Page<PostDto> getAllPosts(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size
  ) {
    return postService.getPosts(PageRequest.of(page, size));
  }

  @GetMapping("/post/{title}")
  public PostDto getPost(@PathVariable String title) {
    return postService.getPost(title);
  }

  @PostMapping(value = "/post", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
  public PostDto savePost(
      SavePostRequest post,
      @RequestPart(required = false) MultipartFile file
  ) throws Exception {

    return postService.savePost(post, file);
  }

  @GetMapping("/post/{title}/comments")
  public List<CommentDto> getComments(@PathVariable String title) {

    return postService.getComments(title);
  }

  @PostMapping("/post/{title}/comment")
  public PostDto saveComment(@PathVariable String title, @RequestBody SaveCommentRequest request) {

    return postService.saveComment(title, request);
  }
}
