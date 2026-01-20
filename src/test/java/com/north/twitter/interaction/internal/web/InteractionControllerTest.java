package com.north.twitter.interaction.internal.web;

import com.north.twitter.interaction.api.LikeResponse;
import com.north.twitter.interaction.internal.domain.InteractionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class InteractionControllerTest {

    private RestTestClient client;

    @MockitoBean
    private InteractionService interactionService;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void like_ShouldReturnCreated() {
        LikeResponse response = new LikeResponse(1L, 1L, "user1", LocalDateTime.now());
        when(interactionService.like(1L, "user1")).thenReturn(response);

        client.post()
                .uri("/api/interactions/like/1?username=user1")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.tweetId").isEqualTo(1)
                .jsonPath("$.username").isEqualTo("user1");
    }

    @Test
    void unlike_ShouldReturnNoContent() {
        client.delete()
                .uri("/api/interactions/unlike/1?username=user1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void getLikeCount_ShouldReturnCount() {
        when(interactionService.getLikeCount(1L)).thenReturn(10L);

        client.get()
                .uri("/api/interactions/like-count/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isEqualTo(10);
    }
}
