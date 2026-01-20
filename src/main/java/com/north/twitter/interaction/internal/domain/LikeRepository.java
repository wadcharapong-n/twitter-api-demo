package com.north.twitter.interaction.internal.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByTweetIdAndUsername(Long tweetId, String username);
    List<Like> findByTweetId(Long tweetId);
    long countByTweetId(Long tweetId);
}
