package com.north.twitter.suggestion.internal.web;

import com.north.twitter.suggestion.internal.domain.SuggestionService;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.user.api.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class SuggestionControllerTest {

    private RestTestClient client;

    @MockitoBean
    private SuggestionService suggestionService;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void suggestTweetsByRecentTweets_ShouldReturnList() {
        TweetResponse response = new TweetResponse(1L, "Content", "user2", LocalDateTime.now(), null, null);
        when(suggestionService.suggestTweetsByRecentTweets("user1")).thenReturn(List.of(response));

        client.get()
                .uri("/api/suggestions/tweets/recent/user1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].username").isEqualTo("user2");
    }

    @Test
    void suggestUsersByRecentTweets_ShouldReturnList() {
        UserResponse response = new UserResponse(2L, "user2", "Name", "Bio");
        when(suggestionService.suggestUsersByRecentTweets("user1")).thenReturn(List.of(response));

        client.get()
                .uri("/api/suggestions/users/recent/user1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].username").isEqualTo("user2");
    }

    @Test
    void suggestTweetsByFollowers_ShouldReturnList() {
        TweetResponse response = new TweetResponse(3L, "Content", "user3", LocalDateTime.now(), null, null);
        when(suggestionService.suggestTweetsByFollowers("user1")).thenReturn(List.of(response));

        client.get()
                .uri("/api/suggestions/tweets/following/user1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].username").isEqualTo("user3");
    }
}