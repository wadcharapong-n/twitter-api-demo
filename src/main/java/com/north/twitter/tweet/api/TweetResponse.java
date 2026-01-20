package com.north.twitter.tweet.api;

import java.time.LocalDateTime;

public record TweetResponse(
    Long id,
    String content,
    String username,
    LocalDateTime createdAt,
    Long originalTweetId,
    String originalUsername
) {}
