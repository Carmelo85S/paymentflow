package org.paymentflow.paymentflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "Java fortsättning");
        model.addAttribute("message", "Välkommen till kursens första Spring Boot-demo!");
        model.addAttribute("topics", List.of(
                "Spring Boot och Spring MVC",
                "Thymeleaf och webbgränssnitt",
                "REST API och HTTP",
                "Docker och driftsättning"
        ));
        return "home";
    }
}