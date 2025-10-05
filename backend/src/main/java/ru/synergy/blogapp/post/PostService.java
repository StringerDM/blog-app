package ru.synergy.blogapp.post;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.synergy.blogapp.user.UserEntity;
import ru.synergy.blogapp.user.UserRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    @Transactional
    public PostDto createPost(Long authorId, String title, String content, PostVisibility visibility, List<String> tags) {
        UserEntity author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        String normalizedTitle = title.trim();
        String normalizedContent = content.trim();
        Set<TagEntity> resolvedTags = resolveTags(tags);

        PostEntity post = new PostEntity();
        post.setAuthor(author);
        post.setTitle(normalizedTitle);
        post.setContent(normalizedContent);
        post.setVisibility(visibility);
        post.setDeleted(false);
        post.setTags(new LinkedHashSet<>(resolvedTags));

        PostEntity saved = postRepository.save(post);
        log.info("Post created. postId={}, authorId={}", saved.getId(), authorId);
        return toDto(saved);
    }

    @Transactional
    public PostDto updatePost(Long authorId, Long postId, String title, String content, PostVisibility visibility, List<String> tags) {
        PostEntity post = postRepository.findByIdAndAuthor_IdAndDeletedFalse(postId, authorId)
                .orElseThrow(() -> new PostNotFoundException(postId));

        post.setTitle(title.trim());
        post.setContent(content.trim());
        post.setVisibility(visibility);
        Set<TagEntity> resolvedTags = resolveTags(tags);
        post.getTags().clear();
        post.getTags().addAll(resolvedTags);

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
    public List<PostDto> findPostsForUser(Long authorId, String tagFilter) {
        List<PostEntity> posts = postRepository.findAllByAuthorIdWithAuthor(authorId);
        if (StringUtils.hasText(tagFilter)) {
            String normalized = normalizeTag(tagFilter);
            posts = posts.stream()
                    .filter(post -> post.getTags().stream().anyMatch(tag -> tag.getName().equals(normalized)))
                    .collect(Collectors.toList());
        }
        return posts.stream()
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
        List<String> tags = entity.getTags().stream()
                .map(TagEntity::getName)
                .sorted()
                .toList();

        return new PostDto(
                entity.getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getVisibility(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getAuthor().getId(),
                entity.getAuthor().getUsername(),
                tags
        );
    }

    private Set<TagEntity> resolveTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Set.of();
        }

        LinkedHashSet<String> normalized = tags.stream()
                .filter(StringUtils::hasText)
                .map(this::normalizeTag)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (normalized.isEmpty()) {
            return Set.of();
        }

        List<TagEntity> existing = tagRepository.findByNameIn(normalized);
        Map<String, TagEntity> existingMap = existing.stream()
                .collect(Collectors.toMap(TagEntity::getName, tag -> tag));

        Set<TagEntity> result = new LinkedHashSet<>();
        for (String name : normalized) {
            TagEntity tag = existingMap.get(name);
            if (tag == null) {
                TagEntity created = new TagEntity();
                created.setName(name);
                tag = tagRepository.save(created);
            }
            result.add(tag);
        }

        return result;
    }

    private String normalizeTag(String tag) {
        return tag.trim().toLowerCase();
    }
}
