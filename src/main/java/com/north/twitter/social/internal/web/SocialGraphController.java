package com.north.twitter.social.internal.web;

import com.north.twitter.social.api.BlockResponse;
import com.north.twitter.social.api.FollowResponse;
import com.north.twitter.social.internal.domain.SocialGraphService;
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

import java.util.List;

@RestController
@RequestMapping("/api/social")
@RequiredArgsConstructor
public class SocialGraphController {

    private final SocialGraphService socialGraphService;

    @PostMapping("/follow/{followingUsername}")
    @ResponseStatus(HttpStatus.CREATED)
    public FollowResponse follow(@RequestParam String followerUsername, @PathVariable String followingUsername) {
        return socialGraphService.follow(followerUsername, followingUsername);
    }

    @DeleteMapping("/unfollow/{followingUsername}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(@RequestParam String followerUsername, @PathVariable String followingUsername) {
        socialGraphService.unfollow(followerUsername, followingUsername);
    }

    @PostMapping("/block/{blockedUsername}")
    @ResponseStatus(HttpStatus.CREATED)
    public BlockResponse block(@RequestParam String blockerUsername, @PathVariable String blockedUsername) {
        return socialGraphService.block(blockerUsername, blockedUsername);
    }

    @DeleteMapping("/unblock/{blockedUsername}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(@RequestParam String blockerUsername, @PathVariable String blockedUsername) {
        socialGraphService.unblock(blockerUsername, blockedUsername);
    }

    @GetMapping("/{username}/blocks")
    public List<String> getBlocks(@PathVariable String username) {
        return socialGraphService.getBlocks(username);
    }

    @GetMapping("/{username}/following")
    public List<String> getFollowing(@PathVariable String username) {
        return socialGraphService.getFollowing(username);
    }

    @GetMapping("/{username}/followers")
    public List<String> getFollowers(@PathVariable String username) {
        return socialGraphService.getFollowers(username);
    }
}
