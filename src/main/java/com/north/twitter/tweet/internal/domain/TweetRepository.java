package com.north.twitter.tweet.internal.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TweetRepository extends JpaRepository<Tweet, Long> {
    List<Tweet> findAllByOrderByCreatedAtDesc();
    List<Tweet> findByContentContainingIgnoreCaseOrderByCreatedAtDesc(String content);
    List<Tweet> findByContentContainingIgnoreCaseAndUsernameOrderByCreatedAtDesc(String content, String username);
    List<Tweet> findByUsernameOrderByCreatedAtDesc(String username);
}
