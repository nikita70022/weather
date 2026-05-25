package org.project.weather.services;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.weather.config.TestConfig;
import org.project.weather.auth.dto.UserRequest;
import org.project.weather.auth.dto.UserResponse;
import org.project.weather.user.model.Session;
import org.project.weather.auth.service.Impl.AuthenticationServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = {TestConfig.class})
@DirtiesContext
@TestPropertySource(locations = "classpath:application-test.properties")
public class AuthenticationServiceImplIT {

    @Autowired
    private final AuthenticationServiceImpl authenticationServiceImpl;
    private static SessionFactory sessionFactory;

    @Autowired
    public AuthenticationServiceImplIT(AuthenticationServiceImpl authenticationServiceImpl,
                                       SessionFactory sessionFactory) {
        this.authenticationServiceImpl = authenticationServiceImpl;
        AuthenticationServiceImplIT.sessionFactory = sessionFactory;
    }


    @AfterAll
    public static void afterAll() {
        org.hibernate.Session session = sessionFactory.openSession();
        session.beginTransaction();

        session.createNativeQuery("DROP ALL OBJECTS")
                .executeUpdate();

        session.getTransaction().commit();
        session.close();
    }

    @Transactional
    @Test
    public void givenUserRequest_whenAddToDataBase_thenReturnsUserResponse() {
        UserRequest userRequest = new UserRequest();
        userRequest.setLogin("user2");
        userRequest.setPassword("User123!");
        UserResponse userResponse = authenticationServiceImpl.addUser(userRequest);

        assert userResponse != null;
        assert "user2".equals(userResponse.getLogin());
        assertEquals(2, userResponse.getId());
        assert userResponse.getSession() != null;
    }

    @Transactional
    @Test
    public void givenUserRequest_whenFoundUser_thenReturnsSession() {
        UserRequest userRequest = new UserRequest();
        userRequest.setLogin("user1");
        userRequest.setPassword("User123!");
        java.util.Optional<Session> session = authenticationServiceImpl.authenticate(userRequest);

        assert session.isPresent();
    }

    @Transactional
    @Test
    public void givenUsername_whenFoundUser_thenReturnsBoolean() throws Exception {
        assert authenticationServiceImpl.existByLogin("user1");
    }


}