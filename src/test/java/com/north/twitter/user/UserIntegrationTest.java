package com.north.twitter.user;

import com.north.twitter.user.api.UserRequest;
import com.north.twitter.user.api.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@org.springframework.test.annotation.DirtiesContext(classMode = org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class UserIntegrationTest {

    private RestTestClient client;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void userLifecycle_ShouldWorkCorrectly() {
        // 1. Create User
        UserRequest createRequest = new UserRequest("testuser", "Test User", "My bio", "password");
        UserResponse createdUser = client.post()
                .uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(createRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserResponse.class)
                .returnResult().getResponseBody();

        assertThat(createdUser).isNotNull();
        assertThat(createdUser.username()).isEqualTo("testuser");

        // 2. Get User
        client.get()
                .uri("/api/users/testuser")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.displayName").isEqualTo("Test User");

        // 3. Update User
        UserRequest updateRequest = new UserRequest("testuser", "Updated Name", "Updated Bio", "password");
        client.put()
                .uri("/api/users/testuser")
                .contentType(MediaType.APPLICATION_JSON)
                .body(updateRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.displayName").isEqualTo("Updated Name")
                .jsonPath("$.bio").isEqualTo("Updated Bio");

        // 4. Get All Users
        client.get()
                .uri("/api/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1);

        // 5. Delete User
        client.delete()
                .uri("/api/users/testuser")
                .exchange()
                .expectStatus().isNoContent();

        // 6. Verify Deleted
        client.get()
                .uri("/api/users/testuser")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void authFlow_ShouldWorkCorrectly() {
        // 1. Register
        UserRequest registerRequest = new UserRequest("authuser", "Auth User", "Bio", "secret123");
        client.post()
                .uri("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(registerRequest)
                .exchange()
                .expectStatus().isCreated();

        // 2. Login
        client.post()
                .uri("/api/users/login?username=authuser&password=secret123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("authuser");

        // 3. Change password
        client.post()
                .uri("/api/users/authuser/change-password?oldPassword=secret123&newPassword=newsecret")
                .exchange()
                .expectStatus().isNoContent();

        // 4. Verify login with new password
        client.post()
                .uri("/api/users/login?username=authuser&password=newsecret")
                .exchange()
                .expectStatus().isOk();

        // 5. Reset password
        client.post()
                .uri("/api/users/authuser/reset-password?newPassword=resetpwd")
                .exchange()
                .expectStatus().isNoContent();

        // 6. Verify login with reset password
        client.post()
                .uri("/api/users/login?username=authuser&password=resetpwd")
                .exchange()
                .expectStatus().isOk();
    }
}
