package org.project.weather.user.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.project.weather.auth.dto.UserRequest;
import org.project.weather.auth.dto.UserResponse;
import org.project.weather.user.model.Session;
import org.project.weather.user.model.User;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {
    @Mapping(target = "login", source = "login")
    @Mapping(target = "password", source = "password")
    User toUser(UserRequest userRequest);

    @Mapping(target = "id", source = "user.id")
    @Mapping(target = "login", source = "user.login")
    @Mapping(target = "session", source = "session")
    UserResponse toUserResponse(User user, Session session);
}