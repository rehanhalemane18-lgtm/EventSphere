
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.User;
import com.eventsphere.eventsphere.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(required = false) Integer eventId,
            Model model) {

        model.addAttribute("eventId", eventId);
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) Integer eventId,
            HttpSession session,
            Model model) {

        User user = userService.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (user == null ||
                !userService.checkPassword(
                        password, user.getPassword())) {

            model.addAttribute("error", "Invalid email or password.");
            model.addAttribute("eventId", eventId);
            return "login";
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("userName", user.getName());
        session.setAttribute("userRole", user.getRole());

        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        }

        if ("VOLUNTEER".equals(user.getRole())) {
            return "redirect:/volunteer/dashboard";
        }

        if ("STUDENT".equals(user.getRole())
                && eventId != null && eventId > 0) {
            return "redirect:/events/" + eventId;
        }

        return "redirect:/student/dashboard";
    }
}
