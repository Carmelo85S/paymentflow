package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
public class DashbordAdminController {
    private UserRepository userRepository;
    private PaymentRequestRepository paymentRequestRepository;

    public DashbordAdminController(UserRepository userRepository, PaymentRequestRepository paymentRequestRepository){
        this.userRepository = userRepository;
        this.paymentRequestRepository = paymentRequestRepository;

    }
    @GetMapping("/dashboard")
    public String dashboardPage(Model model, Principal principal) {

        List<User> users = userRepository.findAllUserByRole(UserRole.USER);

        int usersCount = users.size();

        System.out.println("Principal: "+ principal.getName());
        User admin = userRepository.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("Admin not found"));
        List<PaymentRequest> paymentRequests =
                paymentRequestRepository.findByCreatedByIdWithReceiver(admin.getId());
        long pending = paymentRequests.stream().filter(p -> p.getStatus() == PaymentRequestStatus.PENDING).count();

        BigDecimal sum = new BigDecimal("0");
        for(PaymentRequest p : paymentRequests){
            sum= sum.add(p.getAmount());
        }
        model.addAttribute("usersCount", usersCount);
        model.addAttribute("pending", pending);
        model.addAttribute("sum", sum);


        model.addAttribute("paymentRequests", paymentRequests);
        return "dashboard";
    }
}
