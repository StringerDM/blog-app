package ru.synergy.blogapp.post;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {
    @Query("select c from CommentEntity c join fetch c.author where c.post.id = :postId order by c.createdAt asc")
    List<CommentEntity> findByPostIdWithAuthor(Long postId);
}
