package ru.projects.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.projects.service.ImageService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/image")
public class ImageController {

  private final ImageService imageService;

  @GetMapping(value = "/{id}", produces = {MediaType.IMAGE_JPEG_VALUE})
  public byte[] getImage(@PathVariable String id) throws Exception {
    return imageService.getImage(id);
  }
}
