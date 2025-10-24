package ru.projects.service.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import ru.projects.AbstractApplicationTest;
import ru.projects.domain.Comment;
import ru.projects.domain.Post;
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

public class PostServiceTest extends AbstractApplicationTest {

  @Autowired
  private PostService postService;

  @Autowired
  private PostRepository postRepository;

  @Autowired
  private PostMapper postMapper;

  @Autowired
  private CommentMapper commentMapper;

  @MockBean
  private ImageService imageService;

  @BeforeEach
  public void setUp() throws Exception {

    int postsCount = 3;

    List<Post> posts = Stream.iterate(0, i -> i + 1)
        .limit(postsCount)
        .map(n -> Post.builder()
            .title("post_" + n)
            .content("content")
            .build())
        .toList();

    posts.forEach(post -> post.setComments(
        Set.of(Comment.builder()
            .content("comment content")
            .post(post)
            .build())));

    postRepository.saveAll(posts);

    when(imageService.save(any())).thenReturn("fileId");
    when(imageService.getImage(any())).thenReturn(new byte[0]);
  }

  @AfterEach
  public void tearDown() {

    postRepository.deleteAll();
  }

  @Test
  public void shouldReturnAllPosts() {

    List<PostDto> expected = postRepository.findAll()
        .stream()
        .map(n -> postMapper.postToPostDto(n, 1, Set.of()))
        .toList();

    List<PostDto> actual = postService.getPosts(PageRequest.of(0, 10))
        .stream()
        .toList();

    assertEquals(expected, actual);
  }

  @Test
  public void shouldReturnPostWhenTitleDefined() {

    String expectedTitle = "post_0";
    PostDto expected = postMapper.postToPostDto(
        postRepository.findByTitle(expectedTitle).get(), 1, Set.of());

    PostDto actual = postService.getPost(expectedTitle);

    assertEquals(expected, actual);
  }

  @Test
  public void shouldThrowExceptionWhenTitleNotFound() {

    String expectedTitle = "unknown";
    assertThrows(PostTitleNotFound.class, () -> postService.getPost(expectedTitle));
  }

  @Test
  public void shouldAddPostIfTitleIsNotDefined() throws Exception {

    String title = "post title";
    String content = "post content";
    int likesCount = 0;
    int commentsCount = 0;
    Set<String> tags = Set.of();

    PostDto expected = new PostDto(title, content, null, likesCount, commentsCount, tags);

    PostDto actual = postService.savePost(
        SavePostRequest.builder()
            .title(title)
            .content(content)
            .fileId(null)
            .tags(tags)
            .build(),
        new MockMultipartFile("file", "file.jpg", "img/png", new byte[0])
    );

    assertEquals(expected, actual);
  }

  @Test
  public void shouldAddPostWithFileIfItNotBlank() throws Exception {

    String title = "post title";
    String content = "post content";
    String fileId = "fileId";
    int likesCount = 0;
    int commentsCount = 0;
    Set<String> tags = Set.of();

    PostDto expected = new PostDto(title, content, fileId, likesCount, commentsCount, tags);

    PostDto actual = postService.savePost(
        SavePostRequest.builder()
            .title(title)
            .content(content)
            .fileId(fileId)
            .tags(tags)
            .build(),
        new MockMultipartFile("file", "file.jpg", "img/png", new byte[]{1, 2, 3})
    );

    assertEquals(expected, actual);
  }

  @Test
  public void shouldEditPostIfTitleNotDefined() throws Exception {

    String oldTitle = "post_0";
    String newTitle = "post title";

    Post post = postRepository.findByTitle(oldTitle).get();
    PostDto expected = postMapper.postToPostDto(post, 1, Set.of());
    expected.setTitle(newTitle);

    PostDto actual = postService.savePost(
        SavePostRequest.builder()
            .id(post.getId())
            .title(newTitle)
            .content(post.getContent())
            .fileId(post.getFileId())
            .tags(Set.of())
            .build(),
        null
    );

    assertEquals(expected, actual);
  }

  @Test
  public void shouldThrowExceptionPostIfTitleDefined() {

    String oldTitle = "post_0";
    String newTitle = "post_1";

    Post post = postRepository.findByTitle(oldTitle).get();

    assertThrows(PostTitleAlreadyExists.class, () -> postService.savePost(
        SavePostRequest.builder()
            .id(post.getId())
            .title(newTitle)
            .content(post.getContent())
            .fileId(post.getFileId())
            .tags(Set.of())
            .build(),
        null
    ));
  }

  @Test
  public void shouldSavePostCommentWhenPostExists() {

    String title = "post_0";
    int commentsCount = 2;
    Set<String> tags = Set.of();

    Post post = postRepository.findByTitle(title).get();
    PostDto expected = postMapper.postToPostDto(post, commentsCount, tags);

    PostDto actual = postService.saveComment(title,
        SaveCommentRequest.builder().content("comment content").build());

    assertEquals(expected, actual);
  }

  @Test
  public void saveCommentShouldThrowExceptionWhenPostNotExists() {

    String title = "unknown";

    assertThrows(PostTitleNotFound.class, () -> postService.saveComment(title,
        SaveCommentRequest.builder().content("comment content").build()));
  }

  @Test
  @Transactional
  public void getPostCommentsShouldDataWhenPostExists() {

    String title = "post_0";

    List<CommentDto> expected = postRepository.findByTitle(title).get()
        .getComments()
        .stream()
        .map(commentMapper::commentToCommentDto)
        .toList();

    List<CommentDto> actual = postService.getComments(title);

    assertEquals(expected, actual);
  }

  @Test
  public void getPostCommentsShouldThrowExceptionWhenPostNotExists() {

    String title = "unknown";

    assertThrows(PostTitleNotFound.class, () -> postService.getComments(title));
  }
}
