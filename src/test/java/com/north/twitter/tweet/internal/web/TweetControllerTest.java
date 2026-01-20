package com.north.twitter.tweet.internal.web;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.domain.TweetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class TweetControllerTest {

    private RestTestClient client;

    @MockitoBean
    private TweetService tweetService;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void createTweet_ShouldReturnCreated() {
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        when(tweetService.createTweet(any(TweetRequest.class))).thenReturn(response);

        TweetRequest request = new TweetRequest("Hello", "user1");
        client.post()
                .uri("/api/tweets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.content").isEqualTo("Hello");
    }

    @Test
    void getAllTweets_ShouldReturnList() {
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        when(tweetService.getAllTweets()).thenReturn(List.of(response));

        client.get()
                .uri("/api/tweets")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].content").isEqualTo("Hello");
    }

    @Test
    void deleteTweet_ShouldReturnNoContent() {
        client.delete()
                .uri("/api/tweets/1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void retweet_ShouldReturnCreated() {
        TweetResponse response = new TweetResponse(2L, "Hello", "user2", LocalDateTime.now(), 1L, "user1");
        when(tweetService.retweet(1L, "user2")).thenReturn(response);

        client.post()
                .uri("/api/tweets/1/retweet?username=user2")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.originalTweetId").isEqualTo(1)
                .jsonPath("$.originalUsername").isEqualTo("user1");
    }

    @Test
    void search_ShouldReturnList() {
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        when(tweetService.searchTweets("Hello")).thenReturn(List.of(response));

        client.get()
                .uri("/api/tweets/search?keyword=Hello")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].content").isEqualTo("Hello");
    }

    @Test
    void advancedSearch_ShouldReturnList() {
        TweetResponse response = new TweetResponse(1L, "Hello", "user1", LocalDateTime.now(), null, null);
        when(tweetService.searchTweetsByUser("Hello", "user1")).thenReturn(List.of(response));

        client.get()
                .uri("/api/tweets/search/advanced?keyword=Hello&username=user1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].content").isEqualTo("Hello")
                .jsonPath("$[0].username").isEqualTo("user1");
    }
}
