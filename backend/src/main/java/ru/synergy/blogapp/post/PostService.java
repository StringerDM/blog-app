package ru.synergy.blogapp.post;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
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
    public PostDto createPost(Long authorId, String title, String content, PostVisibility visibility) {
        UserEntity author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        String normalizedTitle = title.trim();
        String normalizedContent = content.trim();

        PostEntity post = new PostEntity();
        post.setAuthor(author);
        post.setTitle(normalizedTitle);
        post.setContent(normalizedContent);
        post.setVisibility(visibility);
        post.setDeleted(false);

        PostEntity saved = postRepository.save(post);
        log.info("Post created. postId={}, authorId={}", saved.getId(), authorId);
        return toDto(saved);
    }

    @Transactional
    public PostDto updatePost(Long authorId, Long postId, String title, String content, PostVisibility visibility) {
        PostEntity post = postRepository.findByIdAndAuthor_IdAndDeletedFalse(postId, authorId)
                .orElseThrow(() -> new PostNotFoundException(postId));

        post.setTitle(title.trim());
        post.setContent(content.trim());
        post.setVisibility(visibility);

        PostEntity saved = postRepository.save(post);
        log.info("Post updated. postId={}, authorId={}", postId, authorId);
        return toDto(saved);
    }

    @Transactional
    public void deletePost(Long authorId, Long postId) {
        PostEntity post = postRepository.findByIdAndAuthor_IdAndDeletedFalse(postId, authorId)
                .orElseThrow(() -> new PostNotFoundException(postId));
        post.setDeleted(true);
        log.info("Post deleted (soft). postId={}, authorId={}", postId, authorId);
    }

    @Transactional(readOnly = true)
    public List<PostDto> findPostsForUser(Long authorId) {
        return postRepository.findAllByAuthorIdWithAuthor(authorId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PostDto> findFeedForUser(Long followerId) {
        return postRepository.findAllByFollowerSubscriptions(followerId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicPostsSliceDto findPublicPosts(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Slice<PostEntity> slice = postRepository.findAllByVisibilityAndDeletedFalse(PostVisibility.PUBLIC, pageRequest);
        List<PostDto> posts = slice.getContent().stream()
                .map(this::toDto)
                .toList();
        return new PublicPostsSliceDto(slice.getNumber(), slice.getSize(), slice.hasNext(), posts);
    }

    private PostDto toDto(PostEntity entity) {
        return new PostDto(
                entity.getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getVisibility(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getAuthor().getId(),
                entity.getAuthor().getUsername()
        );
    }
}
