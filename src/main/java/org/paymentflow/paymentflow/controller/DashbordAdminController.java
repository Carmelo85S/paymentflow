package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashbordAdminController {
    private UserRepository userRepository;
    private PaymentRequestRepository paymentRequestRepository;

    public DashbordAdminController(UserRepository userRepository, PaymentRequestRepository paymentRequestRepository){
        this.userRepository = userRepository;
        this.paymentRequestRepository = paymentRequestRepository;

    }
    @GetMapping("/dashbord")
    public String dashbordPage(Model model) {
        List<User> users = userRepository.findAll();
        List<PaymentRequest> paymentRequestsList = paymentRequestRepository.findAll();
        int pending = paymentRequestsList.stream().filter(p ->p.getStatus().equals(PaymentRequestStatus.PENDING)).toList().size();
        int size = users.size();
        model.addAttribute("users", users);
        model.addAttribute("size", size);
        model.addAttribute("pending", pending);
        return "dashboard";
    }
}
