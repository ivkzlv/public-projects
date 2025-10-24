package ru.projects.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.projects.domain.Comment;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

}
