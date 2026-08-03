package org.project.weather.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.weather.config.TestConfig;
import org.project.weather.dto.auth.UserLoginRequestDTO;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;
import org.project.weather.dto.auth.UserResponseDTO;
import org.project.weather.exception.UserAlreadyExistsException;
import org.project.weather.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;
import static org.springframework.test.context.jdbc.SqlConfig.TransactionMode.ISOLATED;


@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = {TestConfig.class})
@DirtiesContext
@TestPropertySource(locations = "classpath:application-test.properties")
public class AuthenticationServiceImplIT {

    private final AuthenticationService authenticationServiceImpl;

    @Autowired
    public AuthenticationServiceImplIT(AuthenticationService authenticationService) {
        this.authenticationServiceImpl = authenticationService;
    }

    @Test
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void givenUserRequest_whenAddToDataBase_thenReturnsUserResponse() {
        UserRegistrationRequestDTO userRegistrationRequestDTO = new UserRegistrationRequestDTO();
        userRegistrationRequestDTO.setLogin("user2");
        userRegistrationRequestDTO.setPassword("User123!");
        UserResponseDTO userResponseDTO = authenticationServiceImpl.addUser(userRegistrationRequestDTO);

        assert userResponseDTO != null;
        assert "user2".equals(userResponseDTO.getLogin());
        assertEquals(1, userResponseDTO.getId());
        assert userResponseDTO.getSessionId() != null;
    }

    @Test
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void givenUserRequest_whenFoundUser_thenReturnsSession() {
        UserLoginRequestDTO userLoginRequestDTO = new UserLoginRequestDTO();
        userLoginRequestDTO.setLogin("user1");
        userLoginRequestDTO.setPassword("User123!");
        java.util.Optional<UUID> sessionId = authenticationServiceImpl.authenticate(userLoginRequestDTO);

        assert sessionId.isPresent();
    }


    @Test
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/AuthenticationServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void givenUsername_whenAddUser_thenThrowsException() {
        UserRegistrationRequestDTO userRegistrationRequestDTO = new UserRegistrationRequestDTO();
        userRegistrationRequestDTO.setLogin("user1");
        userRegistrationRequestDTO.setPassword("User123!");

        assertThrows(
                UserAlreadyExistsException.class,
                () -> {
                    authenticationServiceImpl.addUser(userRegistrationRequestDTO);
                }
        );
    }
}