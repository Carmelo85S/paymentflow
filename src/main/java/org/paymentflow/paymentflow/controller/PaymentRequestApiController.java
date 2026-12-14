package org.paymentflow.paymentflow.controller;

import org.paymentflow.paymentflow.dto.PaymentRequestRs;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payment-request")
public class PaymentRequestApiController {
    private final PaymentRequestService paymentRequestService;

    public PaymentRequestApiController(PaymentRequestService paymentRequestService) {
        this.paymentRequestService = paymentRequestService;
    }

    @GetMapping()
    public List<PaymentRequestRs> getAllPaymentRequest(){
        return paymentRequestService.getAllPaymentsRequest().stream().map(PaymentRequestRs::from).toList();
    }

    @GetMapping("/{id}")
    public PaymentRequestRs getPaymentRequestById(@PathVariable Long id){
        return paymentRequestService.getPaymentRequestById(id).map(PaymentRequestRs::from).orElseThrow(() -> new IllegalArgumentException("Exept"));
    }


}
