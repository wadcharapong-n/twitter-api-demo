package com.north.twitter.interaction.internal.web;

import com.north.twitter.interaction.api.LikeResponse;
import com.north.twitter.interaction.internal.domain.InteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping("/like/{tweetId}")
    @ResponseStatus(HttpStatus.CREATED)
    public LikeResponse like(@PathVariable Long tweetId, @RequestParam String username) {
        return interactionService.like(tweetId, username);
    }

    @DeleteMapping("/unlike/{tweetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable Long tweetId, @RequestParam String username) {
        interactionService.unlike(tweetId, username);
    }

    @GetMapping("/like-count/{tweetId}")
    public long getLikeCount(@PathVariable Long tweetId) {
        return interactionService.getLikeCount(tweetId);
    }
}
