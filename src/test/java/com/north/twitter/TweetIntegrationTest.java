package com.north.twitter;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@org.springframework.test.annotation.DirtiesContext(classMode = org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class TweetIntegrationTest {

    private RestTestClient restTestClient;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        restTestClient = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void createAndGetTweets() {
        TweetRequest request = new TweetRequest("Integration Test Tweet", "userIT");

        TweetResponse created = restTestClient.post()
                .uri("/api/tweets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TweetResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(created).isNotNull();
        assertThat(created.content()).isEqualTo("Integration Test Tweet");

        restTestClient.get()
                .uri("/api/tweets")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].content").isEqualTo("Integration Test Tweet");

        restTestClient.delete()
                .uri("/api/tweets/" + created.id())
                .exchange()
                .expectStatus().isNoContent();

        restTestClient.get()
                .uri("/api/tweets")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(0);
    }
    @Test
    void retweetAndSearchFlow() {
        // 1. Create a tweet
        TweetRequest request = new TweetRequest("Searchable content", "user1");
        TweetResponse original = restTestClient.post()
                .uri("/api/tweets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TweetResponse.class)
                .returnResult()
                .getResponseBody();

        // 2. Retweet it
        TweetResponse retweet = restTestClient.post()
                .uri("/api/tweets/" + original.id() + "/retweet?username=user2")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TweetResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(retweet.originalTweetId()).isEqualTo(original.id());
        assertThat(retweet.originalUsername()).isEqualTo("user1");

        // 3. Search for keyword
        restTestClient.get()
                .uri("/api/tweets/search?keyword=Searchable")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2);

        // 4. Advanced search
        restTestClient.get()
                .uri("/api/tweets/search/advanced?keyword=Searchable&username=user2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].username").isEqualTo("user2");
    }
}
