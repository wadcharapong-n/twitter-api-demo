package com.north.twitter.tweet.internal.domain;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.mapper.TweetMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TweetServiceTest {

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private TweetMapper tweetMapper;

    @InjectMocks
    private TweetService tweetService;

    @Test
    void createTweet_ShouldSaveAndReturnResponse() {
        // Given
        TweetRequest request = new TweetRequest("Hello", "user1");
        Tweet tweet = new Tweet();
        tweet.setContent("Hello");
        tweet.setUsername("user1");
        
        Tweet savedTweet = Tweet.builder()
                .id(1L)
                .content("Hello")
                .username("user1")
                .createdAt(LocalDateTime.now())
                .build();
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", savedTweet.getCreatedAt(), null, null);

        when(tweetMapper.toEntity(request)).thenReturn(tweet);
        when(tweetRepository.save(any(Tweet.class))).thenReturn(savedTweet);
        when(tweetMapper.toResponse(savedTweet)).thenReturn(response);

        // When
        TweetResponse result = tweetService.createTweet(request);

        // Then
        assertThat(result).isEqualTo(response);
        verify(tweetRepository).save(any(Tweet.class));
    }

    @Test
    void getAllTweets_ShouldReturnList() {
        // Given
        Tweet tweet = Tweet.builder()
                .id(1L)
                .content("Hello")
                .username("user1")
                .createdAt(LocalDateTime.now())
                .build();
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", tweet.getCreatedAt(), null, null);

        when(tweetRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(tweet));
        when(tweetMapper.toResponse(tweet)).thenReturn(response);

        // When
        List<TweetResponse> result = tweetService.getAllTweets();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(response);
    }

    @Test
    void deleteTweet_ShouldCallRepository() {
        // When
        tweetService.deleteTweet(1L);

        // Then
        verify(tweetRepository).deleteById(1L);
    }

    @Test
    void retweet_ShouldCreateRetweet() {
        Tweet original = new Tweet(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        TweetResponse response = new TweetResponse(2L, "Hello", "user2", LocalDateTime.now(), 1L, "user1");

        when(tweetRepository.findById(1L)).thenReturn(java.util.Optional.of(original));
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(tweetMapper.toResponse(any(Tweet.class))).thenReturn(response);

        TweetResponse result = tweetService.retweet(1L, "user2");

        assertThat(result.originalTweetId()).isEqualTo(1L);
        assertThat(result.originalUsername()).isEqualTo("user1");
    }

    @Test
    void searchTweets_ShouldReturnList() {
        Tweet tweet = new Tweet(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", tweet.getCreatedAt(), null, null);

        when(tweetRepository.findByContentContainingIgnoreCaseOrderByCreatedAtDesc("Hello")).thenReturn(List.of(tweet));
        when(tweetMapper.toResponse(tweet)).thenReturn(response);

        List<TweetResponse> result = tweetService.searchTweets("Hello");

        assertThat(result).hasSize(1);
    }

    @Test
    void searchTweetsByUser_ShouldReturnList() {
        Tweet tweet = new Tweet(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", tweet.getCreatedAt(), null, null);

        when(tweetRepository.findByContentContainingIgnoreCaseAndUsernameOrderByCreatedAtDesc("Hello", "user1")).thenReturn(List.of(tweet));
        when(tweetMapper.toResponse(tweet)).thenReturn(response);

        List<TweetResponse> result = tweetService.searchTweetsByUser("Hello", "user1");

        assertThat(result).hasSize(1);
    }
}
