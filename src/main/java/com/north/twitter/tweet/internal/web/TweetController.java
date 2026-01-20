package com.north.twitter.tweet.internal.web;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.domain.TweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tweets")
@RequiredArgsConstructor
public class TweetController {

    private final TweetService tweetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TweetResponse createTweet(@Valid @RequestBody TweetRequest request) {
        return tweetService.createTweet(request);
    }

    @GetMapping
    public List<TweetResponse> getAllTweets() {
        return tweetService.getAllTweets();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTweet(@PathVariable Long id) {
        tweetService.deleteTweet(id);
    }

    @PostMapping("/{id}/retweet")
    @ResponseStatus(HttpStatus.CREATED)
    public TweetResponse retweet(@PathVariable Long id, @RequestParam String username) {
        return tweetService.retweet(id, username);
    }

    @GetMapping("/search")
    public List<TweetResponse> search(@RequestParam String keyword) {
        return tweetService.searchTweets(keyword);
    }

    @GetMapping("/search/advanced")
    public List<TweetResponse> advancedSearch(@RequestParam String keyword, @RequestParam String username) {
        return tweetService.searchTweetsByUser(keyword, username);
    }
}
