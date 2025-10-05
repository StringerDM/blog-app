package ru.synergy.blogapp.post;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    @Query("select p from PostEntity p join fetch p.author where p.author.id = :authorId and p.deleted = false order by p.createdAt desc")
    List<PostEntity> findAllByAuthorIdWithAuthor(Long authorId);

    @Query("select p from PostEntity p join fetch p.author a join ru.synergy.blogapp.user.UserSubscriptionEntity s on s.followee = a where s.follower.id = :followerId and p.deleted = false order by p.createdAt desc")
    List<PostEntity> findAllByFollowerSubscriptions(Long followerId);

    @EntityGraph(attributePaths = "author")
    Slice<PostEntity> findAllByVisibilityAndDeletedFalse(PostVisibility visibility, Pageable pageable);

    java.util.Optional<PostEntity> findByIdAndAuthor_IdAndDeletedFalse(Long postId, Long authorId);
}
