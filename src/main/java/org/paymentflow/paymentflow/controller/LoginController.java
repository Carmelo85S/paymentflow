package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.form.UserFormLogin;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/login")
public class LoginController {


    @GetMapping
    public String showLogin(Model model){
        model.addAttribute("loginForm", new UserFormLogin());
        return "login";
    }
}
