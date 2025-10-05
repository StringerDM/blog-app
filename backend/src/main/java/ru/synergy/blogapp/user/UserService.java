package ru.synergy.blogapp.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSubscriptionRepository userSubscriptionRepository;

    @Transactional
    public UserDto registerUser(String username, String email, String rawPassword) {
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase();

        validateUnique(normalizedUsername, normalizedEmail);

        UserEntity user = new UserEntity();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setBio(null);
        user.setAvatarUrl(null);

        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto toDto(UserEntity entity) {
        return new UserDto(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getBio(),
                entity.getAvatarUrl(),
                entity.getCreatedAt()
        );
    }

    private void validateUnique(String username, String email) {
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new UserAlreadyExistsException("Username is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("Email is already registered");
        }
    }

    @Transactional(readOnly = true)
    public java.util.List<UserListItemDto> listUsersForSubscription(Long currentUserId) {
        java.util.Set<Long> subscribedIds = java.util.Set.copyOf(userSubscriptionRepository.findFolloweeIdsByFollowerId(currentUserId));

        return userRepository.findAll().stream()
                .filter(user -> !user.getId().equals(currentUserId))
                .map(user -> new UserListItemDto(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        subscribedIds.contains(user.getId())
                ))
                .toList();
    }

    @Transactional
    public void subscribe(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new IllegalArgumentException("Cannot subscribe to yourself");
        }

        UserEntity follower = userRepository.findById(followerId)
                .orElseThrow(() -> new IllegalArgumentException("Follower not found"));
        UserEntity followee = userRepository.findById(followeeId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (userSubscriptionRepository.existsByFollower_IdAndFollowee_Id(followerId, followeeId)) {
            throw new SubscriptionAlreadyExistsException("Already subscribed to this user");
        }

        UserSubscriptionEntity subscription = new UserSubscriptionEntity();
        subscription.setFollower(follower);
        subscription.setFollowee(followee);

        userSubscriptionRepository.save(subscription);
        log.info("User subscribed. followerId={}, followeeId={}", followerId, followeeId);
    }
}
