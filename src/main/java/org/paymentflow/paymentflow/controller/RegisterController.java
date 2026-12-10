package org.paymentflow.paymentflow.controller;

import jakarta.validation.Valid;
import org.paymentflow.paymentflow.form.UserForm;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
public class RegisterController {

    private final UserService userService;

    public RegisterController( UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "register";
    }

    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userForm") UserForm userForm,
            BindingResult bindingResult,
            Model model) {
        System.out.println("Validation errors: " + bindingResult.getAllErrors());

        if (bindingResult.hasErrors()) {
            addFormMetadata(model,"Create a new user", "/register", "Create user");
            return "register";
        }
        userService.register(userForm);
        return "redirect:/";
    }

    private void addFormMetadata(
            Model model,
            String title,
            String action,
            String submitLabel) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("submitLabel", submitLabel);
    }

}
