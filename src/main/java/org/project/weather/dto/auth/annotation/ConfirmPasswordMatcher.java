package org.project.weather.dto.auth.annotation;

import lombok.NoArgsConstructor;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;

import javax.validation.ConstraintValidatorContext;
import java.util.Objects;

@NoArgsConstructor
public class ConfirmPasswordMatcher implements javax.validation.ConstraintValidator<ConfirmPasswordMatch, UserRegistrationRequestDTO> {

    @Override
    public boolean isValid(UserRegistrationRequestDTO userRegistrationRequestDTO, ConstraintValidatorContext context) {

        String password = userRegistrationRequestDTO.getPassword();
        String confirmPassword = userRegistrationRequestDTO.getConfirmPassword();

        boolean valid = Objects.equals(password, confirmPassword);

        if (!valid) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate()
                    )
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return valid;
    }
}