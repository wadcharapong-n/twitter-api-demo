package com.north.twitter.interaction.internal.domain;

import com.north.twitter.interaction.api.LikeResponse;
import com.north.twitter.interaction.internal.mapper.LikeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class InteractionService {

    private final LikeRepository likeRepository;
    private final LikeMapper likeMapper;

    public LikeResponse like(Long tweetId, String username) {
        if (likeRepository.findByTweetIdAndUsername(tweetId, username).isPresent()) {
            throw new IllegalArgumentException("Already liked this tweet");
        }

        Like like = Like.builder()
                .tweetId(tweetId)
                .username(username)
                .createdAt(LocalDateTime.now())
                .build();

        return likeMapper.toResponse(likeRepository.save(like));
    }

    public void unlike(Long tweetId, String username) {
        Like like = likeRepository.findByTweetIdAndUsername(tweetId, username)
                .orElseThrow(() -> new IllegalArgumentException("Not liked this tweet"));
        likeRepository.delete(like);
    }

    @Transactional(readOnly = true)
    public long getLikeCount(Long tweetId) {
        return likeRepository.countByTweetId(tweetId);
    }
}
