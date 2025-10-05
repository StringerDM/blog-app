package ru.synergy.blogapp.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscriptionEntity, Long> {
    boolean existsByFollower_IdAndFollowee_Id(Long followerId, Long followeeId);

    @Query("select s.followee.id from UserSubscriptionEntity s where s.follower.id = :followerId")
    List<Long> findFolloweeIdsByFollowerId(Long followerId);
}
