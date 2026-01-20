package com.north.twitter.social.api;

import java.time.LocalDateTime;

public record FollowResponse(
    Long id,
    String followerUsername,
    String followingUsername,
    LocalDateTime createdAt
) {}
