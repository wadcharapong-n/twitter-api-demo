package com.north.twitter.user.internal.domain;

import com.north.twitter.user.api.UserRequest;
import com.north.twitter.user.api.UserResponse;
import com.north.twitter.user.internal.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_ShouldSaveAndReturnUser() {
        UserRequest request = new UserRequest("user1", "User One", "Bio", "password");
        User user = new User(1L, "user1", "User One", "Bio", "password");
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());
        when(userMapper.toEntity(request)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = userService.createUser(request);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void createUser_ShouldThrowException_WhenUsernameExists() {
        UserRequest request = new UserRequest("user1", "User One", "Bio", "password");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username already exists");
    }

    @Test
    void getUserByUsername_ShouldReturnUser() {
        User user = new User(1L, "user1", "User One", "Bio", "password");
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = userService.getUserByUsername("user1");

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getUserByUsername_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByUsername("user1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    @Test
    void getAllUsers_ShouldReturnList() {
        User user = new User(1L, "user1", "User One", "Bio", "password");
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");

        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        List<UserResponse> result = userService.getAllUsers();

        assertThat(result).containsExactly(response);
    }

    @Test
    void updateUser_ShouldUpdateAndReturnUser() {
        UserRequest request = new UserRequest("user1", "Updated Name", "Updated Bio", "password");
        User user = new User(1L, "user1", "User One", "Bio", "password");
        UserResponse response = new UserResponse(1L, "user1", "Updated Name", "Updated Bio");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        doNothing().when(userMapper).updateEntity(request, user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = userService.updateUser("user1", request);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotFound() {
        UserRequest request = new UserRequest("user1", "Updated Name", "Updated Bio", "password");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser("user1", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    @Test
    void deleteUser_ShouldDeleteUser() {
        User user = new User(1L, "user1", "User One", "Bio", "password");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        userService.deleteUser("user1");

        verify(userRepository).delete(user);
    }

    @Test
    void deleteUser_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser("user1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    @Test
    void login_ShouldReturnUser_WhenCredentialsAreValid() {
        User user = new User(1L, "user1", "User One", "Bio", "password");
        UserResponse response = new UserResponse(1L, "user1", "User One", "Bio");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = userService.login("user1", "password");

        assertThat(result).isEqualTo(response);
    }

    @Test
    void login_ShouldThrowException_WhenPasswordInvalid() {
        User user = new User(1L, "user1", "User One", "Bio", "password");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.login("user1", "wrong"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid username or password");
    }

    @Test
    void changePassword_ShouldUpdatePassword() {
        User user = new User(1L, "user1", "User One", "Bio", "oldPassword");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        userService.changePassword("user1", "newPassword");

        assertThat(user.getPassword()).isEqualTo("newPassword");
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordWithOld_ShouldUpdatePassword() {
        User user = new User(1L, "user1", "User One", "Bio", "oldPassword");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        userService.changePassword("user1", "oldPassword", "newPassword");

        assertThat(user.getPassword()).isEqualTo("newPassword");
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordWithOld_ShouldThrow_WhenOldPasswordWrong() {
        User user = new User(1L, "user1", "User One", "Bio", "oldPassword");
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.changePassword("user1", "wrong", "new"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid old password");
    }
}
