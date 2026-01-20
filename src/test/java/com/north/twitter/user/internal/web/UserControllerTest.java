package com.north.twitter.user.internal.web;

import com.north.twitter.user.api.UserRequest;
import com.north.twitter.user.api.UserResponse;
import com.north.twitter.user.internal.domain.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class UserControllerTest {

    private RestTestClient client;

    @MockitoBean
    private UserService userService;

    @BeforeEach
    void setUp(WebApplicationContext context) {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void createUser_ShouldReturnCreated() {
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");
        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        UserRequest request = new UserRequest("user1", "User One", "Bio", "password");
        client.post()
                .uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.username").isEqualTo("user1");
    }

    @Test
    void getUserByUsername_ShouldReturnUser() {
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");
        when(userService.getUserByUsername("user1")).thenReturn(response);

        client.get()
                .uri("/api/users/user1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("user1");
    }

    @Test
    void getAllUsers_ShouldReturnList() {
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");
        when(userService.getAllUsers()).thenReturn(List.of(response));

        client.get()
                .uri("/api/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].username").isEqualTo("user1");
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() {
        UserResponse response = new UserResponse(1L, "user1", "Updated Name", "Bio");
        when(userService.updateUser(eq("user1"), any(UserRequest.class))).thenReturn(response);

        UserRequest request = new UserRequest("user1", "Updated Name", "Bio", "password");
        client.put()
                .uri("/api/users/user1")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.displayName").isEqualTo("Updated Name");
    }

    @Test
    void deleteUser_ShouldReturnNoContent() {
        client.delete()
                .uri("/api/users/user1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void register_ShouldReturnCreated() {
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");
        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        UserRequest request = new UserRequest("user1", "User One", "Bio", "password");
        client.post()
                .uri("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.username").isEqualTo("user1");
    }

    @Test
    void login_ShouldReturnUser() {
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");
        when(userService.login("user1", "password")).thenReturn(response);

        client.post()
                .uri("/api/users/login?username=user1&password=password")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("user1");
    }

    @Test
    void resetPassword_ShouldReturnNoContent() {
        client.post()
                .uri("/api/users/user1/reset-password?newPassword=new")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void changePassword_ShouldReturnNoContent() {
        client.post()
                .uri("/api/users/user1/change-password?oldPassword=old&newPassword=new")
                .exchange()
                .expectStatus().isNoContent();
    }
}
