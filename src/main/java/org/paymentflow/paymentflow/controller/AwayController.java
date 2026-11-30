package org.paymentflow.paymentflow.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AwayController {


    @GetMapping("/away")
    public String away(Model model){
        model.addAttribute("pageTitle", "Borta");
        return "away";
    }
}