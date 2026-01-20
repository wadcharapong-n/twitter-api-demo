package com.north.twitter.interaction.internal.mapper;

import com.north.twitter.interaction.api.LikeResponse;
import com.north.twitter.interaction.internal.domain.Like;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LikeMapper {
    LikeResponse toResponse(Like like);
}
