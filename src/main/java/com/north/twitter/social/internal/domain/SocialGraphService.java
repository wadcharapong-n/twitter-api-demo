package com.north.twitter.social.internal.domain;

import com.north.twitter.social.api.BlockResponse;
import com.north.twitter.social.api.FollowResponse;
import com.north.twitter.social.internal.mapper.BlockMapper;
import com.north.twitter.social.internal.mapper.FollowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class SocialGraphService {

    private final FollowRepository followRepository;
    private final FollowMapper followMapper;
    private final BlockRepository blockRepository;
    private final BlockMapper blockMapper;

    public FollowResponse follow(String followerUsername, String followingUsername) {
        if (followerUsername.equals(followingUsername)) {
            throw new IllegalArgumentException("You cannot follow yourself");
        }
        
        if (blockRepository.findByBlockerUsernameAndBlockedUsername(followerUsername, followingUsername).isPresent()) {
            throw new IllegalArgumentException("You have blocked this user");
        }

        if (blockRepository.findByBlockerUsernameAndBlockedUsername(followingUsername, followerUsername).isPresent()) {
            throw new IllegalArgumentException("This user has blocked you");
        }

        if (followRepository.findByFollowerUsernameAndFollowingUsername(followerUsername, followingUsername).isPresent()) {
            throw new IllegalArgumentException("Already following this user");
        }

        Follow follow = Follow.builder()
                .followerUsername(followerUsername)
                .followingUsername(followingUsername)
                .createdAt(LocalDateTime.now())
                .build();

        return followMapper.toResponse(followRepository.save(follow));
    }

    public void unfollow(String followerUsername, String followingUsername) {
        Follow follow = followRepository.findByFollowerUsernameAndFollowingUsername(followerUsername, followingUsername)
                .orElseThrow(() -> new IllegalArgumentException("Not following this user"));
        followRepository.delete(follow);
    }

    public BlockResponse block(String blockerUsername, String blockedUsername) {
        if (blockerUsername.equals(blockedUsername)) {
            throw new IllegalArgumentException("You cannot block yourself");
        }

        if (blockRepository.findByBlockerUsernameAndBlockedUsername(blockerUsername, blockedUsername).isPresent()) {
            throw new IllegalArgumentException("Already blocked this user");
        }

        // Auto unfollow when blocking
        followRepository.findByFollowerUsernameAndFollowingUsername(blockerUsername, blockedUsername)
                .ifPresent(followRepository::delete);
        followRepository.findByFollowerUsernameAndFollowingUsername(blockedUsername, blockerUsername)
                .ifPresent(followRepository::delete);

        Block block = Block.builder()
                .blockerUsername(blockerUsername)
                .blockedUsername(blockedUsername)
                .createdAt(LocalDateTime.now())
                .build();

        return blockMapper.toResponse(blockRepository.save(block));
    }

    public void unblock(String blockerUsername, String blockedUsername) {
        Block block = blockRepository.findByBlockerUsernameAndBlockedUsername(blockerUsername, blockedUsername)
                .orElseThrow(() -> new IllegalArgumentException("User is not blocked"));
        blockRepository.delete(block);
    }

    @Transactional(readOnly = true)
    public List<String> getBlocks(String username) {
        return blockRepository.findByBlockerUsername(username).stream()
                .map(Block::getBlockedUsername)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getFollowing(String username) {
        return followRepository.findByFollowerUsername(username).stream()
                .map(Follow::getFollowingUsername)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getFollowers(String username) {
        return followRepository.findByFollowingUsername(username).stream()
                .map(Follow::getFollowerUsername)
                .toList();
    }
}
