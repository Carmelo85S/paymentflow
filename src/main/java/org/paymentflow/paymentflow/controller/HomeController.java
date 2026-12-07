package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;

@Controller
@RequestMapping("/")
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService){
        this.userService = userService;
    }

    @GetMapping
    public String showHome(Model model){
        model.addAttribute("title", "PayFlow");
        model.addAttribute("description","A platform to manage payment requests, " +
                "track transactions and simplify payment management.");

        model.addAttribute("features", Arrays.asList(
                "Payment request management",
                "Payment processing",
                "Transaction history",
                "Review payment history"
        ));

        model.addAttribute("userSteps", Arrays.asList(
                "Sign in using Google or GitHub",
                "View persona payment requests",
                "Submit payments",
                "Track payment status",
                "Review history"
        ));

        return "home";

    }
}
