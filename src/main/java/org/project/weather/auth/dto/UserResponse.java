package org.project.weather.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.project.weather.user.model.Session;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private long id;
    private String login;
    private Session session;
}