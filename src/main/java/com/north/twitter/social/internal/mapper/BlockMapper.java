package com.north.twitter.social.internal.mapper;

import com.north.twitter.social.api.BlockResponse;
import com.north.twitter.social.internal.domain.Block;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockMapper {
    BlockResponse toResponse(Block block);
}
