package ru.synergy.blogapp.post;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import ru.synergy.blogapp.security.AppUserDetails;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
@Validated
public class PostController {
    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostDto> createPost(@AuthenticationPrincipal AppUserDetails principal,
                                              @Valid @RequestBody CreatePostRequest request) {
        if (principal == null) {
            log.warn("Attempt to create post without authentication");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        PostVisibility visibility = parseVisibility(request.visibility());
        PostDto post = postService.createPost(
                principal.getUser().getId(),
                request.title().trim(),
                request.content().trim(),
                visibility,
                request.tags()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @GetMapping
    public ResponseEntity<List<PostDto>> myPosts(@AuthenticationPrincipal AppUserDetails principal,
                                                 @RequestParam(value = "tag", required = false) String tag) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<PostDto> posts = postService.findPostsForUser(principal.getUser().getId(), tag);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/feed")
    public ResponseEntity<List<PostDto>> subscriptionsFeed(@AuthenticationPrincipal AppUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<PostDto> posts = postService.findFeedForUser(principal.getUser().getId());
        return ResponseEntity.ok(posts);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDto> updatePost(@PathVariable Long postId,
                                              @AuthenticationPrincipal AppUserDetails principal,
                                              @Valid @RequestBody UpdatePostRequest request) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        PostVisibility visibility = parseVisibility(request.visibility());
        PostDto post = postService.updatePost(
                principal.getUser().getId(),
                postId,
                request.title(),
                request.content(),
                visibility,
                request.tags()
        );
        return ResponseEntity.ok(post);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId,
                                           @AuthenticationPrincipal AppUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        postService.deletePost(principal.getUser().getId(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public")
    public ResponseEntity<PublicPostsSliceDto> publicPosts(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                           @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        PublicPostsSliceDto posts = postService.findPublicPosts(page, size);
        return ResponseEntity.ok(posts);
}

    private PostVisibility parseVisibility(String value) {
        if (value == null || value.isBlank()) {
            return PostVisibility.PUBLIC;
        }
        try {
            PostVisibility parsed = PostVisibility.valueOf(value.trim().toUpperCase());
            if (parsed == PostVisibility.PRIVATE) {
                return PostVisibility.REQUEST_ONLY;
            }
            return parsed;
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown visibility value");
        }
    }
}
