package com.north.twitter.user.api;

public record UserResponse(
    Long id,
    String username,
    String displayName,
    String bio
) {}
