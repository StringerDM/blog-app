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
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentDto addComment(Long authorId, Long postId, String content) {
        PostEntity post = postRepository.findByIdAndDeletedFalse(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
        UserEntity author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        String normalizedContent = content == null ? "" : content.trim();
        if (normalizedContent.isEmpty()) {
            throw new IllegalArgumentException("Comment must not be empty");
        }

        CommentEntity comment = new CommentEntity();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(normalizedContent);

        CommentEntity saved = commentRepository.save(comment);
        log.info("Comment created. commentId={}, postId={}, authorId={}", saved.getId(), postId, authorId);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<CommentDto> listComments(Long postId) {
        postRepository.findByIdAndDeletedFalse(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
        List<CommentEntity> comments = commentRepository.findByPostIdWithAuthor(postId);
        return comments.stream()
                .map(this::toDto)
                .toList();
    }

    private CommentDto toDto(CommentEntity entity) {
        return new CommentDto(
                entity.getId(),
                entity.getPost().getId(),
                entity.getAuthor().getId(),
                entity.getAuthor().getUsername(),
                entity.getContent(),
                entity.getCreatedAt()
        );
    }
}
