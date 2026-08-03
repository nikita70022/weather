package org.project.weather.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.project.weather.dto.auth.UserLoginRequestDTO;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;
import org.project.weather.dto.auth.UserResponseDTO;
import org.project.weather.model.Session;
import org.project.weather.model.User;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {
    @Mapping(target = "login", source = "login")
    @Mapping(target = "password", source = "password")
    User toUser(UserRegistrationRequestDTO userRegistrationRequestDTO);

    @Mapping(target = "login", source = "login")
    @Mapping(target = "password", source = "password")
    User toUser(UserLoginRequestDTO userLoginRequestDTO);

    @Mapping(target = "id", source = "user.id")
    @Mapping(target = "login", source = "user.login")
    @Mapping(target = "sessionId", source = "session.id")
    UserResponseDTO toUserResponse(User user, Session session);
}