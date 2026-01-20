package com.north.twitter.tweet.internal.domain;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.mapper.TweetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TweetService {

    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;

    @Transactional
    public TweetResponse createTweet(TweetRequest request) {
        Tweet tweet = tweetMapper.toEntity(request);
        tweet.setCreatedAt(LocalDateTime.now());
        Tweet savedTweet = tweetRepository.save(tweet);
        return tweetMapper.toResponse(savedTweet);
    }

    public List<TweetResponse> getAllTweets() {
        return tweetRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(tweetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteTweet(Long id) {
        tweetRepository.deleteById(id);
    }

    @Transactional
    public TweetResponse retweet(Long tweetId, String username) {
        Tweet originalTweet = tweetRepository.findById(tweetId)
                .orElseThrow(() -> new IllegalArgumentException("Original tweet not found"));

        Tweet retweet = Tweet.builder()
                .content(originalTweet.getContent())
                .username(username)
                .createdAt(LocalDateTime.now())
                .originalTweetId(originalTweet.getId())
                .originalUsername(originalTweet.getUsername())
                .build();

        Tweet savedRetweet = tweetRepository.save(retweet);
        return tweetMapper.toResponse(savedRetweet);
    }

    public List<TweetResponse> searchTweets(String keyword) {
        return tweetRepository.findByContentContainingIgnoreCaseOrderByCreatedAtDesc(keyword).stream()
                .map(tweetMapper::toResponse)
                .toList();
    }

    public List<TweetResponse> searchTweetsByUser(String keyword, String username) {
        return tweetRepository.findByContentContainingIgnoreCaseAndUsernameOrderByCreatedAtDesc(keyword, username).stream()
                .map(tweetMapper::toResponse)
                .toList();
    }
}
