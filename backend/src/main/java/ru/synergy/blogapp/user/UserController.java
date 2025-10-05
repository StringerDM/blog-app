package ru.synergy.blogapp.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.synergy.blogapp.security.AppUserDetails;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserListItemDto>> listUsers(@AuthenticationPrincipal AppUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<UserListItemDto> users = userService.listUsersForSubscription(principal.getUser().getId());
        return ResponseEntity.ok(users);
    }

    @PostMapping("/{userId}/subscribe")
    public ResponseEntity<Void> subscribe(@PathVariable Long userId,
                                          @AuthenticationPrincipal AppUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userService.subscribe(principal.getUser().getId(), userId);
        log.info("Subscribe endpoint success. followerId={}, followeeId={}", principal.getUser().getId(), userId);
        return ResponseEntity.noContent().build();
    }
}
