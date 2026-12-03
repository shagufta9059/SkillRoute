package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.dto.RegisterRequest;
import com.Blogging.BloggingProject.service.UserService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@Profile("!prod")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult result) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(request);
        } catch (IllegalArgumentException e) {
            result.reject("registrationError", e.getMessage());
            return "register";
        }

        return "redirect:/login";
    }
}