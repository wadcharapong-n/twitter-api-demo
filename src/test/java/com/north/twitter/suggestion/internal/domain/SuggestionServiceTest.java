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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuggestionServiceTest {

    @Mock
    private TweetRepository tweetRepository;
    @Mock
    private TweetMapper tweetMapper;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private SocialGraphService socialGraphService;

    @InjectMocks
    private SuggestionService suggestionService;

    @Test
    void suggestTweetsByRecentTweets_ShouldReturnSuggestions() {
        Tweet myTweet = new Tweet(1L, "Learning Spring Modulith", "user1", LocalDateTime.now(), null, null);
        Tweet otherTweet = new Tweet(2L, "Spring Boot is great", "user2", LocalDateTime.now(), null, null);
        TweetResponse response = new TweetResponse(2L, "Spring Boot is great", "user2", otherTweet.getCreatedAt(), null, null);

        when(tweetRepository.findByUsernameOrderByCreatedAtDesc("user1")).thenReturn(List.of(myTweet));
        when(tweetRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(myTweet, otherTweet));
        when(tweetMapper.toResponse(otherTweet)).thenReturn(response);

        List<TweetResponse> results = suggestionService.suggestTweetsByRecentTweets("user1");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).content()).isEqualTo("Spring Boot is great");
    }

    @Test
    void suggestUsersByRecentTweets_ShouldReturnSuggestions() {
        Tweet myTweet = new Tweet(1L, "Learning Spring Modulith", "user1", LocalDateTime.now(), null, null);
        Tweet otherTweet = new Tweet(2L, "Spring Boot is great", "user2", LocalDateTime.now(), null, null);
        User user2 = new User(2L, "user2", "User Two", "Bio", "pass");
        UserResponse response = new UserResponse(2L, "user2", "User Two", "Bio");

        when(tweetRepository.findByUsernameOrderByCreatedAtDesc("user1")).thenReturn(List.of(myTweet));
        when(tweetRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(myTweet, otherTweet));
        when(socialGraphService.getFollowing("user1")).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of(user2));
        when(userMapper.toResponse(user2)).thenReturn(response);

        List<UserResponse> results = suggestionService.suggestUsersByRecentTweets("user1");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).username()).isEqualTo("user2");
    }

    @Test
    void suggestTweetsByFollowers_ShouldReturnSuggestions() {
        when(socialGraphService.getFollowing("user1")).thenReturn(List.of("user2"));
        when(socialGraphService.getFollowing("user2")).thenReturn(List.of("user3"));
        
        Tweet tweet3 = new Tweet(3L, "Content from user3", "user3", LocalDateTime.now(), null, null);
        TweetResponse response = new TweetResponse(3L, "Content from user3", "user3", tweet3.getCreatedAt(), null, null);

        when(tweetRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(tweet3));
        when(tweetMapper.toResponse(tweet3)).thenReturn(response);

        List<TweetResponse> results = suggestionService.suggestTweetsByFollowers("user1");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).username()).isEqualTo("user3");
    }
}