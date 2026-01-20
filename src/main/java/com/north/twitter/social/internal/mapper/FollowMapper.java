package com.north.twitter.social.internal.mapper;

import com.north.twitter.social.api.FollowResponse;
import com.north.twitter.social.internal.domain.Follow;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FollowMapper {
    FollowResponse toResponse(Follow follow);
}
