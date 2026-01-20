package com.north.twitter.social.internal.web;

import com.north.twitter.social.api.BlockResponse;
import com.north.twitter.social.api.FollowResponse;
import com.north.twitter.social.internal.domain.SocialGraphService;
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
class SocialGraphControllerTest {

    private RestTestClient client;

    @MockitoBean
    private SocialGraphService socialGraphService;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void follow_ShouldReturnCreated() {
        FollowResponse response = new FollowResponse(1L, "follower", "following", LocalDateTime.now());
        when(socialGraphService.follow("follower", "following")).thenReturn(response);

        client.post()
                .uri("/api/social/follow/following?followerUsername=follower")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.followerUsername").isEqualTo("follower")
                .jsonPath("$.followingUsername").isEqualTo("following");
    }

    @Test
    void unfollow_ShouldReturnNoContent() {
        client.delete()
                .uri("/api/social/unfollow/following?followerUsername=follower")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void getFollowing_ShouldReturnList() {
        when(socialGraphService.getFollowing("user1")).thenReturn(List.of("user2"));

        client.get()
                .uri("/api/social/user1/following")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo("user2");
    }

    @Test
    void getFollowers_ShouldReturnList() {
        when(socialGraphService.getFollowers("user2")).thenReturn(List.of("user1"));

        client.get()
                .uri("/api/social/user2/followers")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo("user1");
    }

    @Test
    void block_ShouldReturnCreated() {
        BlockResponse response = new BlockResponse(1L, "blocker", "blocked", LocalDateTime.now());
        when(socialGraphService.block("blocker", "blocked")).thenReturn(response);

        client.post()
                .uri("/api/social/block/blocked?blockerUsername=blocker")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.blockerUsername").isEqualTo("blocker")
                .jsonPath("$.blockedUsername").isEqualTo("blocked");
    }

    @Test
    void unblock_ShouldReturnNoContent() {
        client.delete()
                .uri("/api/social/unblock/blocked?blockerUsername=blocker")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void getBlocks_ShouldReturnList() {
        when(socialGraphService.getBlocks("user1")).thenReturn(List.of("user2"));

        client.get()
                .uri("/api/social/user1/blocks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo("user2");
    }
}
