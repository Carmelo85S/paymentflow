package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user/dashboard")
public class DashboardUserController {

    private final UserRepository userRepository;

    public DashboardUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String dashboardPage(Authentication authentication, Model model) {

        String email;

        if (authentication.getPrincipal() instanceof OAuth2User oauthUser) {
            email = oauthUser.getAttribute("email");
        } else {
            email = authentication.getName();
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        model.addAttribute("isLogged", true);
        model.addAttribute("name", user.getName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("email", user.getEmail());

        return "user";
    }
}