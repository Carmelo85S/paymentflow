package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class DashboardAdminController {
    private final PaymentRequestService paymentRequestService;
    private final UserRepository userRepository;
    private final PaymentRequestRepository paymentRequestRepository;

    public DashboardAdminController(UserRepository userRepository, PaymentRequestRepository paymentRequestRepository, PaymentRequestService paymentRequestService){
        this.userRepository = userRepository;
        this.paymentRequestRepository = paymentRequestRepository;
        this.paymentRequestService = paymentRequestService;
    }
    @GetMapping("/dashboard")
    public String dashboardPage(Model model, Principal principal) {
        paymentRequestService.expireRequest();
        List<User> users = userRepository.findAllUserByRole(UserRole.USER);

        int usersCount = users.size();

        User admin = userRepository.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("Admin not found"));
        List<PaymentRequest> paymentRequests =
                paymentRequestRepository.findByCreatedByIdWithReceiver(admin.getId());

        PaymentRequest.PaymentRequestStats stats = paymentRequestService.calculateStats(paymentRequests);
        model.addAttribute("usersCount", usersCount);
        model.addAttribute("stats", stats);
        model.addAttribute("paymentRequests", paymentRequests);
        return "dashboard";
    }

    @GetMapping("/admin/see-all-users")
    public String seeAllUsers(Model model){
        List<User> users = userRepository
                .findAll()
                .stream()
                .filter(user -> user.getRole().equals(UserRole.USER))
                .toList();

        model.addAttribute("users", users);

        return "see-all-users";
    }
}
