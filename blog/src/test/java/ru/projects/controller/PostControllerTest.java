package ru.projects.controller;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;
import ru.projects.AbstractApplicationTest;
import ru.projects.domain.Comment;
import ru.projects.domain.Post;
import ru.projects.dto.comment.SaveCommentRequest;
import ru.projects.repository.PostRepository;
import ru.projects.service.ImageService;

public class PostControllerTest extends AbstractApplicationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private PostRepository postRepository;

  @MockBean
  private ImageService imageService;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  public void setUp() throws Exception {

    int postsCount = 3;

    List<Post> posts = Stream.iterate(0, i -> i + 1)
        .limit(postsCount)
        .map(n -> Post.builder()
            .title("post_" + n)
            .content("content")
            .fileId("fileId")
            .build())
        .toList();

    posts.forEach(post -> post.setComments(
        Set.of(Comment.builder()
            .content("comment content")
            .post(post)
            .build())));

    postRepository.saveAll(posts);

    when(imageService.save(any())).thenReturn("fileId");
    when(imageService.getImage(any())).thenReturn(new byte[128]);
  }

  @AfterEach
  public void tearDown() {

    postRepository.deleteAll();
  }

  @Test
  public void shouldReturnPosts() throws Exception {

    mockMvc.perform(get("/api/v1/posts")
            .requestAttr("page", 0)
            .requestAttr("size", 10))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isNotEmpty())
        .andExpect(jsonPath("$.content[0].title").value("post_0"))
        .andExpect(jsonPath("$.content[0].content").value("content"));
  }

  @Test
  public void shouldReturnPostWhenTitleDefined() throws Exception {

    String title = "post_0";

    mockMvc.perform(get("/api/v1/post/{title}", title))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value(title))
        .andExpect(jsonPath("$.content").value("content"))
        .andExpect(jsonPath("$.fileId").value("fileId"))
        .andExpect(jsonPath("$.likesCount").value(0))
        .andExpect(jsonPath("$.commentsCount").value(1))
        .andExpect(jsonPath("$.tags").isEmpty());
  }

  @Test
  public void shouldReturnNotFoundWhenTitleNotDefined() throws Exception {

    mockMvc.perform(get("/api/v1/post/{title}", "unknown"))
        .andExpect(status().isNotFound());
  }

  @Test
  public void shouldAddPostWhenTitleNotDefined() throws Exception {

    String title = "new_post";
    String content = "post content";

    MockMultipartFile file = new MockMultipartFile(
        "file",
        "image.jpg",
        "image/jpg",
        new byte[]{1, 2, 3}
    );

    mockMvc.perform(multipart("/api/v1/post")
            .file(file)
            .param("title", title)
            .param("content", content))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value(title))
        .andExpect(jsonPath("$.content").value(content))
        .andExpect(jsonPath("$.fileId").value("fileId"))
        .andExpect(jsonPath("$.likesCount").value(0))
        .andExpect(jsonPath("$.commentsCount").value(0))
        .andExpect(jsonPath("$.tags").isEmpty());
  }

  @Test
  public void shouldEditPostWhenTitleNotDefined() throws Exception {

    String title = "post_0";
    String newContent = "edited post content";

    Post post = postRepository.findByTitle(title).get();

    assertNotEquals(newContent, post.getContent());
    mockMvc.perform(multipart("/api/v1/post")
            .param("id", post.getId().toString())
            .param("title", title)
            .param("content", newContent))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").value(newContent));
  }

  @Test
  public void shouldThrowExceptionWhenTitleDefined() throws Exception {

    String title = "post_0";
    String content = "post content";

    MockMultipartFile file = new MockMultipartFile(
        "file",
        "image.jpg",
        "image/jpg",
        new byte[]{1, 2, 3}
    );

    mockMvc.perform(multipart("/api/v1/post")
            .file(file)
            .param("title", title)
            .param("content", content))
        .andExpect(status().isConflict());
  }

  @Test
  public void shouldReturnPostCommentsWhenTitleDefined() throws Exception {

    String title = "post_0";

    mockMvc.perform(get("/api/v1/post/{title}/comments", title))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.[*]").isNotEmpty())
        .andExpect(jsonPath("$.[0].content").value("comment content"));
  }

  @Test
  public void getCommentsShouldThrowExceptionWhenTitleNotDefined() throws Exception {

    mockMvc.perform(get("/api/v1/post/{title}/comments", "unknown"))
        .andExpect(status().isNotFound());
  }

  @Test
  public void shouldAddPostCommentWhenTitleDefined() throws Exception {

    String title = "post_0";

    SaveCommentRequest request = SaveCommentRequest.builder()
        .content("comment content 2")
        .build();

    mockMvc.perform(post("/api/v1/post/{title}/comment", title)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value(title))
        .andExpect(jsonPath("$.commentsCount").value(2));
  }

  @Test
  public void saveCommentShouldThrowExceptionWhenTitleNotDefined() throws Exception {

    String title = "unknown";

    SaveCommentRequest request = SaveCommentRequest.builder()
        .content("comment content 2")
        .build();

    mockMvc.perform(post("/api/v1/post/{title}/comment", title)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsBytes(request)))
        .andExpect(status().isNotFound());
  }
}
