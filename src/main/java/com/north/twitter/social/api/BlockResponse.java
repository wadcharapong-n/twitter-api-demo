package com.north.twitter.social.api;

import java.time.LocalDateTime;

public record BlockResponse(
    Long id,
    String blockerUsername,
    String blockedUsername,
    LocalDateTime createdAt
) {
}
