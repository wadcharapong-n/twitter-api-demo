package com.north.twitter.suggestion.internal.web;

import com.north.twitter.suggestion.internal.domain.SuggestionService;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.user.api.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    @GetMapping("/tweets/recent/{username}")
    public List<TweetResponse> suggestTweetsByRecentTweets(@PathVariable String username) {
        return suggestionService.suggestTweetsByRecentTweets(username);
    }

    @GetMapping("/users/recent/{username}")
    public List<UserResponse> suggestUsersByRecentTweets(@PathVariable String username) {
        return suggestionService.suggestUsersByRecentTweets(username);
    }

    @GetMapping("/tweets/following/{username}")
    public List<TweetResponse> suggestTweetsByFollowers(@PathVariable String username) {
        return suggestionService.suggestTweetsByFollowers(username);
    }
}