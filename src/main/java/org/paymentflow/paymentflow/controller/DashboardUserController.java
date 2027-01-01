package org.paymentflow.paymentflow.controller;

import jakarta.persistence.EntityNotFoundException;
import org.paymentflow.paymentflow.model.Payment;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.paymentflow.paymentflow.service.PaymentService;
import org.paymentflow.paymentflow.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/user/dashboard")
public class DashboardUserController {

    private final UserService userService;
    private final PaymentRequestService paymentRequestService;
    private final PaymentService paymentService;

    public DashboardUserController(UserService userService, PaymentRequestService paymentRequestService, PaymentService paymentService) {
        this.userService = userService;
        this.paymentRequestService = paymentRequestService;
        this.paymentService = paymentService;
    }

    @GetMapping
    public String dashboardPage(Authentication authentication, Model model) {

        String email;

        if (authentication.getPrincipal() instanceof OAuth2User oauthUser) {
            email = oauthUser.getAttribute("email");
        } else {
            email = authentication.getName();
        }

        User user = userService.findByMail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        List<PaymentRequest> allMine =
                paymentRequestService.findByReceiverIdWithUsers(user.getId());

        long pendingCount = allMine.stream()
                .filter(p -> p.getStatus() == PaymentRequestStatus.PENDING)
                .count();

        long expiredCount = allMine.stream()
                .filter(p -> p.getStatus() == PaymentRequestStatus.EXPIRED)
                .count();

        long paidCount = allMine.stream()
                .filter(p -> p.getStatus() == PaymentRequestStatus.PAID)
                .count();

        model.addAttribute("isLogged", true);
        model.addAttribute("name", user.getName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("myPending", pendingCount);
        model.addAttribute("myExpired", expiredCount);
        model.addAttribute("myPaid", paidCount);
        model.addAttribute("allMine", allMine);

        return "user";
    }

    @PostMapping("/pay/{id}")
    public String startPayment(@PathVariable Long id) {
        Payment payment = paymentService.startPayment(id);

        paymentService.completePayment(payment.getId());

        return "redirect:/user/dashboard";
    }
}