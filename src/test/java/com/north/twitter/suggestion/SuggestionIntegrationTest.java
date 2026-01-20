package com.north.twitter.suggestion;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.user.api.UserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@org.springframework.test.annotation.DirtiesContext(classMode = org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class SuggestionIntegrationTest {

    private RestTestClient client;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void suggestionFlows() {
        // 1. Create users
        client.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .body(new UserRequest("user1", "User One", "Bio", "password")).exchange().expectStatus().isCreated();
        client.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .body(new UserRequest("user2", "User Two", "Bio", "password")).exchange().expectStatus().isCreated();
        client.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON)
                .body(new UserRequest("user3", "User Three", "Bio", "password")).exchange().expectStatus().isCreated();

        // 2. Create tweets with keywords
        client.post().uri("/api/tweets").contentType(MediaType.APPLICATION_JSON)
                .body(new TweetRequest("I am learning SpringBoot today", "user1")).exchange().expectStatus().isCreated();
        client.post().uri("/api/tweets").contentType(MediaType.APPLICATION_JSON)
                .body(new TweetRequest("SpringBoot is very powerful", "user2")).exchange().expectStatus().isCreated();
        client.post().uri("/api/tweets").contentType(MediaType.APPLICATION_JSON)
                .body(new TweetRequest("Random tweet without keywords", "user3")).exchange().expectStatus().isCreated();

        // 3. Test recent tweet suggestions
        client.get().uri("/api/suggestions/tweets/recent/user1")
                .exchange().expectStatus().isOk().expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].username").isEqualTo("user2");

        // 4. Test recent user suggestions
        client.get().uri("/api/suggestions/users/recent/user1")
                .exchange().expectStatus().isOk().expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].username").isEqualTo("user2");

        // 5. Setup social graph for follower suggestions
        // user1 follows user2, user2 follows user3. user1 should get suggestions from user3
        client.post().uri("/api/social/follow/user2?followerUsername=user1").exchange().expectStatus().isCreated();
        client.post().uri("/api/social/follow/user3?followerUsername=user2").exchange().expectStatus().isCreated();

        // 6. Test following-based suggestions
        client.get().uri("/api/suggestions/tweets/following/user1")
                .exchange().expectStatus().isOk().expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].username").isEqualTo("user3");
    }
}