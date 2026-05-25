package org.project.weather.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
    @NotNull(message = "Login cannot be null")
    @NotEmpty(message = "Login should not be empty")
    @Size(min = 2, max = 15, message = "Login should be between 2 and 15 characters")
    private String login;
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[!@#$%^&*]).{8,}$",
            message = "Password should be have min 8 characters, include 1 number and 1 specialize symbol")
    @NotEmpty(message = "Password should not be empty")
    private String password;
    private String confirmPassword;
}