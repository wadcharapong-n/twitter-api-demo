package com.north.twitter.tweet.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record TweetRequest(
    @NotBlank @Size(max = 280) String content,
    @NotBlank String username
) {}
