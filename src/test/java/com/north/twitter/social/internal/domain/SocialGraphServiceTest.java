package com.north.twitter.social.internal.domain;

import com.north.twitter.social.api.BlockResponse;
import com.north.twitter.social.api.FollowResponse;
import com.north.twitter.social.internal.mapper.BlockMapper;
import com.north.twitter.social.internal.mapper.FollowMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SocialGraphServiceTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private FollowMapper followMapper;

    @Mock
    private BlockRepository blockRepository;

    @Mock
    private BlockMapper blockMapper;

    @InjectMocks
    private SocialGraphService socialGraphService;

    private String follower = "user1";
    private String following = "user2";

    @Test
    void follow_ShouldCreateFollow() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.empty());
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(following, follower)).thenReturn(Optional.empty());
        when(followRepository.findByFollowerUsernameAndFollowingUsername(follower, following)).thenReturn(Optional.empty());
        when(followRepository.save(any(Follow.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(followMapper.toResponse(any(Follow.class))).thenReturn(new FollowResponse(1L, follower, following, LocalDateTime.now()));

        FollowResponse response = socialGraphService.follow(follower, following);

        assertThat(response.followerUsername()).isEqualTo(follower);
        assertThat(response.followingUsername()).isEqualTo(following);
        verify(followRepository).save(any(Follow.class));
    }

    @Test
    void follow_WhenSameUser_ShouldThrowException() {
        assertThatThrownBy(() -> socialGraphService.follow(follower, follower))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You cannot follow yourself");
    }

    @Test
    void follow_WhenAlreadyFollowing_ShouldThrowException() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.empty());
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(following, follower)).thenReturn(Optional.empty());
        when(followRepository.findByFollowerUsernameAndFollowingUsername(follower, following)).thenReturn(Optional.of(new Follow()));

        assertThatThrownBy(() -> socialGraphService.follow(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Already following this user");
    }

    @Test
    void follow_WhenBlockedByMe_ShouldThrowException() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.of(new Block()));

        assertThatThrownBy(() -> socialGraphService.follow(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You have blocked this user");
    }

    @Test
    void follow_WhenBlockedByThem_ShouldThrowException() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.empty());
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(following, follower)).thenReturn(Optional.of(new Block()));

        assertThatThrownBy(() -> socialGraphService.follow(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("This user has blocked you");
    }

    @Test
    void block_ShouldCreateBlock() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.empty());
        when(followRepository.findByFollowerUsernameAndFollowingUsername(follower, following)).thenReturn(Optional.of(new Follow()));
        when(followRepository.findByFollowerUsernameAndFollowingUsername(following, follower)).thenReturn(Optional.of(new Follow()));
        when(blockRepository.save(any(Block.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(blockMapper.toResponse(any(Block.class))).thenReturn(new BlockResponse(1L, follower, following, LocalDateTime.now()));

        BlockResponse response = socialGraphService.block(follower, following);

        assertThat(response.blockerUsername()).isEqualTo(follower);
        assertThat(response.blockedUsername()).isEqualTo(following);
        verify(blockRepository).save(any(Block.class));
        verify(followRepository, org.mockito.Mockito.times(2)).delete(any(Follow.class));
    }

    @Test
    void block_WhenSameUser_ShouldThrowException() {
        assertThatThrownBy(() -> socialGraphService.block(follower, follower))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You cannot block yourself");
    }

    @Test
    void block_WhenAlreadyBlocked_ShouldThrowException() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.of(new Block()));

        assertThatThrownBy(() -> socialGraphService.block(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Already blocked this user");
    }

    @Test
    void unblock_ShouldDeleteBlock() {
        Block block = new Block();
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.of(block));

        socialGraphService.unblock(follower, following);

        verify(blockRepository).delete(block);
    }

    @Test
    void unblock_WhenNotBlocked_ShouldThrowException() {
        when(blockRepository.findByBlockerUsernameAndBlockedUsername(follower, following)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> socialGraphService.unblock(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User is not blocked");
    }

    @Test
    void getBlocks_ShouldReturnList() {
        Block block = Block.builder().blockedUsername(following).build();
        when(blockRepository.findByBlockerUsername(follower)).thenReturn(List.of(block));

        List<String> blocks = socialGraphService.getBlocks(follower);

        assertThat(blocks).containsExactly(following);
    }

    @Test
    void unfollow_ShouldDeleteFollow() {
        Follow follow = new Follow();
        when(followRepository.findByFollowerUsernameAndFollowingUsername(follower, following)).thenReturn(Optional.of(follow));

        socialGraphService.unfollow(follower, following);

        verify(followRepository).delete(follow);
    }

    @Test
    void unfollow_WhenNotFollowing_ShouldThrowException() {
        when(followRepository.findByFollowerUsernameAndFollowingUsername(follower, following)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> socialGraphService.unfollow(follower, following))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Not following this user");
    }

    @Test
    void getFollowing_ShouldReturnList() {
        Follow follow = Follow.builder().followingUsername(following).build();
        when(followRepository.findByFollowerUsername(follower)).thenReturn(List.of(follow));

        List<String> followingList = socialGraphService.getFollowing(follower);

        assertThat(followingList).containsExactly(following);
    }

    @Test
    void getFollowers_ShouldReturnList() {
        Follow follow = Follow.builder().followerUsername(follower).build();
        when(followRepository.findByFollowingUsername(following)).thenReturn(List.of(follow));

        List<String> followersList = socialGraphService.getFollowers(following);

        assertThat(followersList).containsExactly(follower);
    }
}
