
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.service.RegistrationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminRegistrationController {

    private final RegistrationService registrationService;

    public AdminRegistrationController(
            RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @PostMapping("/admin/registrations/{id}/approve")
    public String approveRegistration(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!isAdmin(session)) {
            return "redirect:/";
        }

        try {
            registrationService.approveRegistration(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration approved successfully!"
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/registrations/pending";
    }

    @PostMapping("/admin/registrations/{id}/reject")
    public String rejectRegistration(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!isAdmin(session)) {
            return "redirect:/";
        }

        try {
            registrationService.rejectRegistration(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration rejected successfully. The seat is available again."
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/registrations/pending";
    }
}
