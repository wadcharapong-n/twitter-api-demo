package com.north.twitter.interaction.api;

import java.time.LocalDateTime;

public record LikeResponse(
    Long id,
    Long tweetId,
    String username,
    LocalDateTime createdAt
) {}
