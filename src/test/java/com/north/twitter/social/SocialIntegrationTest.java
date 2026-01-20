package com.north.twitter.social;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@org.springframework.test.annotation.DirtiesContext(classMode = org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class SocialIntegrationTest {

    private RestTestClient client;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void followAndUnfollowFlow() {
        String follower = "userA";
        String following = "userB";

        // 1. Follow
        client.post()
                .uri("/api/social/follow/" + following + "?followerUsername=" + follower)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.followerUsername").isEqualTo(follower)
                .jsonPath("$.followingUsername").isEqualTo(following);

        // 2. Check following
        client.get()
                .uri("/api/social/" + follower + "/following")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo(following);

        // 3. Check followers
        client.get()
                .uri("/api/social/" + following + "/followers")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo(follower);

        // 4. Unfollow
        client.delete()
                .uri("/api/social/unfollow/" + following + "?followerUsername=" + follower)
                .exchange()
                .expectStatus().isNoContent();

        // 5. Check following again
        client.get()
                .uri("/api/social/" + follower + "/following")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }
    @Test
    void blockAndUnblockFlow() {
        String blocker = "userX";
        String blocked = "userY";

        // 1. Block
        client.post()
                .uri("/api/social/block/" + blocked + "?blockerUsername=" + blocker)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.blockerUsername").isEqualTo(blocker)
                .jsonPath("$.blockedUsername").isEqualTo(blocked);

        // 2. Try to follow - should fail
        client.post()
                .uri("/api/social/follow/" + blocked + "?followerUsername=" + blocker)
                .exchange()
                .expectStatus().isBadRequest();

        // 3. Check blocks
        client.get()
                .uri("/api/social/" + blocker + "/blocks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0]").isEqualTo(blocked);

        // 4. Unblock
        client.delete()
                .uri("/api/social/unblock/" + blocked + "?blockerUsername=" + blocker)
                .exchange()
                .expectStatus().isNoContent();

        // 5. Check blocks again
        client.get()
                .uri("/api/social/" + blocker + "/blocks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }
}
