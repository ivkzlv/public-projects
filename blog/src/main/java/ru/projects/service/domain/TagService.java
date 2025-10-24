package ru.projects.service.domain;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.projects.domain.Tag;
import ru.projects.repository.TagRepository;

@Service
@RequiredArgsConstructor
public class TagService {

  private final TagRepository tagRepository;

  @Transactional
  public Set<Tag> saveTags(Set<String> tagNames) {

    Set<Tag> tags = tagRepository.findAllByNameIn(tagNames);
    Set<String> oldTags = tags.stream()
        .map(Tag::getName)
        .collect(Collectors.toSet());

    Set<Tag> newTags = tagNames.stream()
        .filter(Predicate.not(oldTags::contains))
        .map(n -> Tag.builder().name(n).build())
        .collect(Collectors.toSet());

    List<Tag> savedTags = tagRepository.saveAll(newTags);
    return Stream.concat(tags.stream(), savedTags.stream())
        .collect(Collectors.toSet());
  }
}
