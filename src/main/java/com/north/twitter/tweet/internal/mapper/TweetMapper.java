package com.north.twitter.tweet.internal.mapper;

import com.north.twitter.tweet.api.TweetRequest;
import com.north.twitter.tweet.api.TweetResponse;
import com.north.twitter.tweet.internal.domain.Tweet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TweetMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Tweet toEntity(TweetRequest request);

    TweetResponse toResponse(Tweet tweet);
}
