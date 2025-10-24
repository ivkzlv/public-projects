package ru.projects.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.projects.AbstractApplicationTest;
import ru.projects.service.ImageService;

public class ImageControllerTest extends AbstractApplicationTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ImageService imageService;

  @BeforeEach
  public void setUp() throws Exception {

    when(imageService.getImage("definedFileId")).thenReturn(new byte[128]);
    when(imageService.getImage("absentFileId")).thenReturn(new byte[0]);
  }

  @Test
  public void shouldReturnImageAsByteArrayWhenFileExists() throws Exception {

    mockMvc.perform(get("/api/v1/image/{id}", "definedFileId"))
        .andExpect(status().isOk())
        .andExpect(content().bytes(new byte[128]));
  }

  @Test
  public void shouldReturnEmptyByteArrayWhenFileNotExist() throws Exception {

    mockMvc.perform(get("/api/v1/image/{id}", "absentFileId"))
        .andExpect(status().isOk())
        .andExpect(content().bytes(new byte[0]));
  }
}
