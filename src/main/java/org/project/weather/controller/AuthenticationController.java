package org.project.weather.controller;

import lombok.RequiredArgsConstructor;
import org.project.weather.dto.auth.UserLoginRequestDTO;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;
import org.project.weather.dto.auth.UserResponseDTO;
import org.project.weather.exception.UserAlreadyExistsException;
import org.project.weather.service.AuthenticationService;
import org.project.weather.helper.CookieHelper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationServiceImpl;

    @GetMapping(value = "/sign-up")
    public String getRegistration(Model model) {
        model.addAttribute("user", new UserRegistrationRequestDTO());
        return "sign-up";
    }


    @PostMapping(value = "/sign-up")
    public String postRegistration(@Valid @ModelAttribute("user") UserRegistrationRequestDTO userRegistrationRequestDTO,
                                   BindingResult bindingResult,
                                   HttpServletResponse response, Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userRegistrationRequestDTO);
            return "sign-up";
        }

        try {
            UserResponseDTO userAdded = authenticationServiceImpl.addUser(userRegistrationRequestDTO);
            response.addCookie(CookieHelper.getUpdatedCookie(userAdded.getSessionId()));
        } catch (UserAlreadyExistsException e) {
            bindingResult.rejectValue("login", "user.exists", "User already exists");
            model.addAttribute("user", userRegistrationRequestDTO);
            return "sign-up";
        }

        return "redirect:/locations/index";
    }


    @GetMapping(value = "/sign-in")
    public String getLogin(Model model) {
        model.addAttribute("user", new UserRegistrationRequestDTO());
        return "sign-in";
    }


    @PostMapping(value = "/sign-in")
    public String postLogin(@Valid @ModelAttribute("user") UserLoginRequestDTO userLoginRequestDTO,
                            BindingResult bindingResult,
                            HttpServletResponse response,
                            Model model) {

        if (bindingResult.hasErrors()) {
            return "sign-in";
        }

        Optional<UUID> sessionId = authenticationServiceImpl.authenticate(userLoginRequestDTO);
        if (sessionId.isEmpty()) {
            bindingResult.rejectValue("login",
                    "user.userNotExists",
                    "User not exists");
            bindingResult.rejectValue("password",
                    "user.incorrectPassword",
                    "Incorrect password");
            model.addAttribute("user", userLoginRequestDTO);
            return "sign-in";
        }

        response.addCookie(CookieHelper.getUpdatedCookie(sessionId.get()));

        return "redirect:/locations/index";
    }


    @PostMapping(value = "/sign-out")
    public String logOut(HttpServletRequest request, HttpServletResponse response) {

        Optional<UUID> uuid = CookieHelper.extractUUID(request.getCookies());
        uuid.ifPresent(authenticationServiceImpl::deleteSession);

        response.addCookie(CookieHelper.getClearedCookie());
        return "redirect:/sign-in";
    }
}