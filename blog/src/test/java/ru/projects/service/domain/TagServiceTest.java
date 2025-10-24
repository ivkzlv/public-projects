package ru.projects.service.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.projects.AbstractApplicationTest;
import ru.projects.domain.Tag;

public class TagServiceTest extends AbstractApplicationTest {

  @Autowired
  private TagService tagService;

  @Test
  public void shouldSaveTags() {

    Set<String> expected = Set.of("tag_1", "tag_2", "tag_3");

    Set<String> actual = tagService.saveTags(expected)
        .stream()
        .map(Tag::getName)
        .collect(Collectors.toSet());

    assertEquals(expected, actual);
  }
}
