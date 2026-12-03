package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.model.Payment;
import org.paymentflow.paymentflow.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class TransactionsPageController {

 /*   private final PaymentService paymentService;

    public TransactionsPageController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public String listTransactions(Model model){
        model.addAttribute("pageTitle", "Transactions");
        model.addAttribute("payments", paymentService.findAll());

        return "list";
    }

    @GetMapping("/{paymentId}")
    public String transactionDetails(@PathVariable String paymentId, Model model) {

        Payment transaction = paymentService.findByPaymentId(paymentId)
                .orElse(null);

        if (transaction == null) {
            return "not-found";
        }

        model.addAttribute("transaction", transaction);

        return "details";
    }

  /* @GetMapping("/{id}")
    public String transactionDetails(@PathVariable Long id, Model model){
        Payment transaction = paymentService.findById(id).orElse(null);

        if(transaction == null){
            return "not-found";
        }

        model.addAttribute("transaction", transaction);
        return "details";
    }*/
}
