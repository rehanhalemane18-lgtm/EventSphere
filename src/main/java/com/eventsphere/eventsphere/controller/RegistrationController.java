
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.User;
import com.eventsphere.eventsphere.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationPage(
            @RequestParam(required = false) Integer eventId,
            Model model) {

        model.addAttribute("user", new User());
        model.addAttribute("eventId", eventId);
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(required = false) Integer eventId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Please fill in all required fields.");
            model.addAttribute("eventId", eventId);
            return "register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("eventId", eventId);
            return "register";
        }

        if (password.length() < 8) {
            model.addAttribute("error", "Password must contain at least 8 characters.");
            model.addAttribute("eventId", eventId);
            return "register";
        }

        try {
            userService.registerStudent(name, email, password);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Account created successfully! Please log in."
            );

            if (eventId != null && eventId > 0) {
                return "redirect:/login?eventId=" + eventId;
            }

            return "redirect:/login";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("eventId", eventId);
            return "register";
        }
    }
}
