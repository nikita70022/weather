package org.project.weather.auth.controller;

import lombok.RequiredArgsConstructor;
import org.project.weather.auth.dto.UserRequest;
import org.project.weather.auth.dto.UserResponse;
import org.project.weather.auth.factory.MySessionFactory;
import org.project.weather.auth.service.AuthenticationService;
import org.project.weather.user.model.Session;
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

@Controller
@RequiredArgsConstructor
public class AuthenticationController {

    private final MySessionFactory mySessionFactory;
    private final AuthenticationService authenticationServiceImpl;

    @GetMapping(value = "/sign-up")
    public String getRegistration(Model model) {
        model.addAttribute("user", new UserRequest());
        return "sign-up";
    }


    @PostMapping(value = "/sign-up")
    public String postRegistration(@Valid @ModelAttribute("user") UserRequest userRequest,
                                   BindingResult bindingResult,
                                   HttpServletResponse response, Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userRequest);
            return "sign-up";
        }
        if (!userRequest.getPassword().equals(userRequest.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword",
                    "password.notMatch",
                    "Confirm password does not match");
            model.addAttribute("user", userRequest);
            return "sign-up";
        }
        if (authenticationServiceImpl.existByLogin(userRequest.getLogin())) {
            bindingResult.rejectValue("login", "user.exists", "User already exists");
            model.addAttribute("user", userRequest);
            return "sign-up";
        }

        UserResponse userAdded = authenticationServiceImpl.addUser(userRequest);
        response.addCookie(mySessionFactory.getUpdatedCookie(userAdded.getSession()));

        return "redirect:/locations/index";
    }


    @GetMapping(value = "/sign-in")
    public String getLogin(Model model) {
        model.addAttribute("user", new UserRequest());
        return "sign-in";
    }


    @PostMapping(value = "/sign-in")
    public String postLogin(@Valid @ModelAttribute("user") UserRequest userRequest,
                            BindingResult bindingResult,
                            HttpServletResponse response,
                            Model model) {

        if (bindingResult.hasErrors()) {
            return "sign-in";
        }

        Optional<Session> session = authenticationServiceImpl.authenticate(userRequest);

        if (session.isEmpty()) {
            bindingResult.rejectValue("login",
                    "user.userNotExists",
                    "User not exists");
            bindingResult.rejectValue("password",
                    "user.incorrectPassword",
                    "Incorrect password");
            model.addAttribute("user", userRequest);
            return "sign-in";
        }

        response.addCookie(mySessionFactory.getUpdatedCookie(session.get()));

        return "redirect:/locations/index";
    }


    @PostMapping(value = "/sign-out")
    public String logOut(HttpServletRequest request, HttpServletResponse response) {

        authenticationServiceImpl.deleteSession(mySessionFactory.deleteSession(request.getCookies()));
        response.addCookie(mySessionFactory.getClearedCookie());

        return "redirect: http://localhost:8080/sign-in";
    }
}