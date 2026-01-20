package com.north.twitter.interaction.internal.domain;

import com.north.twitter.interaction.api.LikeResponse;
import com.north.twitter.interaction.internal.mapper.LikeMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InteractionServiceTest {

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private LikeMapper likeMapper;

    @InjectMocks
    private InteractionService interactionService;

    private Long tweetId = 1L;
    private String username = "user1";

    @Test
    void like_ShouldCreateLike() {
        when(likeRepository.findByTweetIdAndUsername(tweetId, username)).thenReturn(Optional.empty());
        when(likeRepository.save(any(Like.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(likeMapper.toResponse(any(Like.class))).thenReturn(new LikeResponse(1L, tweetId, username, LocalDateTime.now()));

        LikeResponse response = interactionService.like(tweetId, username);

        assertThat(response.tweetId()).isEqualTo(tweetId);
        assertThat(response.username()).isEqualTo(username);
        verify(likeRepository).save(any(Like.class));
    }

    @Test
    void like_WhenAlreadyLiked_ShouldThrowException() {
        when(likeRepository.findByTweetIdAndUsername(tweetId, username)).thenReturn(Optional.of(new Like()));

        assertThatThrownBy(() -> interactionService.like(tweetId, username))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Already liked this tweet");
    }

    @Test
    void unlike_ShouldDeleteLike() {
        Like like = new Like();
        when(likeRepository.findByTweetIdAndUsername(tweetId, username)).thenReturn(Optional.of(like));

        interactionService.unlike(tweetId, username);

        verify(likeRepository).delete(like);
    }

    @Test
    void unlike_WhenNotLiked_ShouldThrowException() {
        when(likeRepository.findByTweetIdAndUsername(tweetId, username)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interactionService.unlike(tweetId, username))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Not liked this tweet");
    }

    @Test
    void getLikeCount_ShouldReturnCount() {
        when(likeRepository.countByTweetId(tweetId)).thenReturn(5L);

        long count = interactionService.getLikeCount(tweetId);

        assertThat(count).isEqualTo(5L);
    }
}
