package com.north.twitter.social.internal.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface FollowRepository extends JpaRepository<Follow, Long> {
    Optional<Follow> findByFollowerUsernameAndFollowingUsername(String followerUsername, String followingUsername);
    List<Follow> findByFollowerUsername(String followerUsername);
    List<Follow> findByFollowingUsername(String followingUsername);
    long countByFollowerUsername(String followerUsername);
    long countByFollowingUsername(String followingUsername);
}
