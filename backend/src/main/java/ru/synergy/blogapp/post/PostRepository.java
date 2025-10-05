package ru.synergy.blogapp.post;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    List<PostEntity> findAllByAuthor_IdAndDeletedFalseOrderByCreatedAtDesc(Long authorId);
}
