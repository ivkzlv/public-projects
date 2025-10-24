package ru.projects.repository;

import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.projects.domain.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

  Set<Tag> findAllByNameIn(Set<String> names);
}
