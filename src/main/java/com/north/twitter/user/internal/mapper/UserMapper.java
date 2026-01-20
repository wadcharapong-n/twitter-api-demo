package com.north.twitter.user.internal.mapper;

import com.north.twitter.user.api.UserRequest;
import com.north.twitter.user.api.UserResponse;
import com.north.twitter.user.internal.domain.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    User toEntity(UserRequest request);

    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    void updateEntity(UserRequest request, @MappingTarget User user);
}
