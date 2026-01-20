package com.north.twitter.suggestion.internal.domain;

import com.north.twitter.social.internal.domain.SocialGraphService;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.domain.Tweet;
import com.north.twitter.tweet.internal.domain.TweetRepository;
import com.north.twitter.tweet.internal.mapper.TweetMapper;
import com.north.twitter.user.api.UserResponse;
import com.north.twitter.user.internal.domain.User;
import com.north.twitter.user.internal.domain.UserRepository;
import com.north.twitter.user.internal.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SuggestionService {

    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final SocialGraphService socialGraphService;

    /**
     * Suggest tweets based on keywords found in user's recent tweets.
     */
    public List<TweetResponse> suggestTweetsByRecentTweets(String username) {
        List<Tweet> userTweets = tweetRepository.findByUsernameOrderByCreatedAtDesc(username);
        if (userTweets.isEmpty()) {
            return Collections.emptyList();
        }

        // Simple keyword extraction from the last 5 tweets
        Set<String> keywords = userTweets.stream()
                .limit(5)
                .flatMap(t -> List.of(t.getContent().split("\\s+")).stream())
                .filter(word -> word.length() > 4)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (keywords.isEmpty()) {
            return Collections.emptyList();
        }

        // Find tweets containing any of these keywords, excluding own
        return tweetRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> !t.getUsername().equals(username))
                .filter(t -> keywords.stream().anyMatch(k -> t.getContent().toLowerCase().contains(k)))
                .limit(10)
                .map(tweetMapper::toResponse)
                .toList();
    }

    /**
     * Suggest users who have tweeted with similar keywords as the given user.
     */
    public List<UserResponse> suggestUsersByRecentTweets(String username) {
        List<Tweet> userTweets = tweetRepository.findByUsernameOrderByCreatedAtDesc(username);
        if (userTweets.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> keywords = userTweets.stream()
                .limit(5)
                .flatMap(t -> List.of(t.getContent().split("\\s+")).stream())
                .filter(word -> word.length() > 4)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (keywords.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> suggestedUsernames = tweetRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> !t.getUsername().equals(username))
                .filter(t -> keywords.stream().anyMatch(k -> t.getContent().toLowerCase().contains(k)))
                .map(Tweet::getUsername)
                .collect(Collectors.toSet());

        // Also exclude already following
        List<String> following = socialGraphService.getFollowing(username);
        suggestedUsernames.removeAll(following);

        return userRepository.findAll().stream()
                .filter(u -> suggestedUsernames.contains(u.getUsername()))
                .limit(5)
                .map(userMapper::toResponse)
                .toList();
    }

    /**
     * Suggest tweets from users that the people you follow are following.
     */
    public List<TweetResponse> suggestTweetsByFollowers(String username) {
        List<String> following = socialGraphService.getFollowing(username);
        if (following.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> targetUsernames = new HashSet<>();
        for (String f : following) {
            targetUsernames.addAll(socialGraphService.getFollowing(f));
        }

        // Remove self and already following
        targetUsernames.remove(username);
        targetUsernames.removeAll(following);

        if (targetUsernames.isEmpty()) {
            return Collections.emptyList();
        }

        return tweetRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> targetUsernames.contains(t.getUsername()))
                .limit(10)
                .map(tweetMapper::toResponse)
                .toList();
    }
}