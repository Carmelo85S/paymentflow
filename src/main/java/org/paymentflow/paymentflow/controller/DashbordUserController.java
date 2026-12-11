package org.paymentflow.paymentflow.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class DashbordUserController {

    @GetMapping
    public String loggedPage(@AuthenticationPrincipal OAuth2User user, Model model) {
        if (user != null) {
            model.addAttribute("isLogged", true);
            model.addAttribute("name", user.getAttribute("name") != null ? user.getAttribute("name") : user.getAttribute("login"));
            model.addAttribute("email", user.getAttribute("email"));
            model.addAttribute("picture", user.getAttribute("picture") != null ? user.getAttribute("picture") : user.getAttribute("avatar_url"));
        } else {
            model.addAttribute("isLogged", false);
        }
        return "user";
    }

}
