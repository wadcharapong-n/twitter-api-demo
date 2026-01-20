package com.north.twitter.interaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class InteractionIntegrationTest {

    private RestTestClient client;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void likeAndUnlikeFlow() {
        Long tweetId = 1L;
        String username = "user1";

        // 1. Like
        client.post()
                .uri("/api/interactions/like/" + tweetId + "?username=" + username)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.tweetId").isEqualTo(tweetId)
                .jsonPath("$.username").isEqualTo(username);

        // 2. Check like count
        client.get()
                .uri("/api/interactions/like-count/" + tweetId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isEqualTo(1);

        // 3. Unlike
        client.delete()
                .uri("/api/interactions/unlike/" + tweetId + "?username=" + username)
                .exchange()
                .expectStatus().isNoContent();

        // 4. Check like count again
        client.get()
                .uri("/api/interactions/like-count/" + tweetId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isEqualTo(0);
    }
}
