package ru.synergy.blogapp.post;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.synergy.blogapp.user.UserEntity;
import ru.synergy.blogapp.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public PostDto createPost(Long authorId, String title, String content) {
        UserEntity author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        String normalizedTitle = title.trim();
        String normalizedContent = content.trim();

        PostEntity post = new PostEntity();
        post.setAuthor(author);
        post.setTitle(normalizedTitle);
        post.setContent(normalizedContent);
        post.setVisibility(PostVisibility.PUBLIC);
        post.setDeleted(false);

        PostEntity saved = postRepository.save(post);
        log.info("Post created. postId={}, authorId={}", saved.getId(), authorId);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<PostDto> findPostsForUser(Long authorId) {
        return postRepository.findAllByAuthor_IdAndDeletedFalseOrderByCreatedAtDesc(authorId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private PostDto toDto(PostEntity entity) {
        return new PostDto(
                entity.getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getVisibility(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
