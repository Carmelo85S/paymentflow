package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.paymentflow.paymentflow.model.UserRole.USER;

@Controller
@RequestMapping("/payment-request")
public class PaymentRequestController {
    private final PaymentRequestService paymentRequestService;
    private final UserRepository userRepository;

    public PaymentRequestController(PaymentRequestService paymentRequestService, UserRepository userRepository) {
        this.paymentRequestService = paymentRequestService;
        this.userRepository = userRepository;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model){
        model.addAttribute("users", userRepository.findAllUserByRole(USER));
        return "payment-request-form";
    }
}
