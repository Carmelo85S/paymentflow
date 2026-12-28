package org.paymentflow.paymentflow.controller;

import jakarta.validation.Valid;
import org.paymentflow.paymentflow.form.PaymentRequestForm;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
    public String showCreateForm(Model model) {

        model.addAttribute("users", userRepository.findAllUserByRole(USER));
        model.addAttribute("paymentRequestForm", new PaymentRequestForm());

        addFormMetaData(
                model,
                "New Payment Request",
                "/payment-request",
                "Create Payment Request",
                false,
                null
        );

        return "payment-request-form";
    }

    @PostMapping
    public String createPaymentRequest(
            @Valid @ModelAttribute("paymentRequestForm") PaymentRequestForm form,
            BindingResult bindingResult,
            Model model,
            Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userRepository.findAllUserByRole(USER));
            return "payment-request-form";
        }
        String email;
        if (authentication.getPrincipal() instanceof OAuth2User oAuth2User) {
            email = oAuth2User.getAttribute("email");
        } else {
            email = authentication.getName();
        }
        User admin = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Admin user not found"));


        paymentRequestService.createPaymentRequest(
                admin.getId(),
                form.getReceiverId(),
                form.getAmount(),
                form.getDescription(),
                form.getDueDate()
        );

        return "redirect:/dashboard";
    }

    @GetMapping("/{id}")
    public String details(
            @PathVariable Long id, Model model
    ) {
        PaymentRequest paymentRequest = paymentRequestService.getPaymentRequestWithReceiver(id).orElse(null);
        if (paymentRequest == null) {
            return "payment-request/not-found";
        }
        model.addAttribute("paymentRequest", paymentRequest);
        return "payment-request/details";
    }

    @PostMapping("/{id}/delete")
    public String deletePaymentRequest(@PathVariable Long id) {
        paymentRequestService.delete(id);
        return "redirect:/dashboard";
    }

    @PostMapping("/{id}/cancel")
    public String cancelPaymentRequest(@PathVariable Long id){
        paymentRequestService.cancelRequest(id);
        return "redirect:/dashboard";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        PaymentRequest paymentRequest =
                paymentRequestService.findById(id).orElse(null);

        if (paymentRequest == null) {
            return "redirect:/not-found";
        }
        model.addAttribute("users", userRepository.findAllUserByRole(USER));
        model.addAttribute(
                "paymentRequestForm",
                PaymentRequestForm.from(paymentRequest)
        );
        addFormMetaData(
                model,
                "Edit Payment Request",
                "/payment-request/" + id + "/edit",
                "Save Changes",
                true,
                id
        );

        return "payment-request-form";
    }

    @PostMapping("/{id}/edit")
    public String updatePaymentRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute("paymentRequestForm") PaymentRequestForm form,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("users", userRepository.findAllUserByRole(USER));

            addFormMetaData(
                    model,
                    "Edit Payment Request",
                    "/payment-request/" + id + "/edit",
                    "Save Changes",
                    true,
                    id
            );

            return "payment-request-form";
        }

        paymentRequestService.updatePaymentRequest(
                id,form
        );

        return "redirect:/dashboard";
    }

    private void addFormMetaData(Model model, String title, String action,
                                 String submitLabel, boolean editing, Long id) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("submitLabel", submitLabel);
        model.addAttribute("editing", editing);
        model.addAttribute("paymentRequestId", id);
    }




}

