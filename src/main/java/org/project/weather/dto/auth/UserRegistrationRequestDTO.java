package org.project.weather.dto.auth;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.project.weather.dto.auth.annotation.ConfirmPasswordMatch;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@ConfirmPasswordMatch
public class UserRegistrationRequestDTO {
    @NotNull(message = "Login can not be null")
    @NotEmpty(message = "Login should not be empty")
    @Size(min = 2, max = 15, message = "Login should be between 2 and 15 characters")
    private String login;
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[!@#$%^&*]).{8,}$",
            message = "Password should be have min 8 characters, include 1 number and 1 specialize symbol")
    @NotEmpty(message = "Password should not be empty")
    @NotNull(message = "Password can not be null")
    private String password;
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[!@#$%^&*]).{8,}$",
            message = "Confirm password should be have min 8 characters, include 1 number and 1 specialize symbol")
    @NotEmpty(message = "Password should not be empty")
    @NotNull(message = "Confirm password can not be null")
    private String confirmPassword;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}