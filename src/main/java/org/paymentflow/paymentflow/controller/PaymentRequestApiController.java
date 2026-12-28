package org.paymentflow.paymentflow.controller;

import jakarta.validation.Valid;
import org.paymentflow.paymentflow.dto.PaymentRequestRq;
import org.paymentflow.paymentflow.dto.PaymentRequestRs;
import org.paymentflow.paymentflow.form.PaymentRequestForm;
import org.paymentflow.paymentflow.service.PaymentRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/payment-request")
public class PaymentRequestApiController {
    private final PaymentRequestService paymentRequestService;

    public PaymentRequestApiController(PaymentRequestService paymentRequestService) {
        this.paymentRequestService = paymentRequestService;
    }

    @GetMapping()
    public List<PaymentRequestRs> getAllPaymentRequest() {
        return paymentRequestService.getAllPaymentsRequest().stream().map(PaymentRequestRs::from).toList();
    }

    @GetMapping("/{id}")
    public PaymentRequestRs getPaymentRequestById(@PathVariable Long id) {
        return paymentRequestService.getPaymentRequestById(id).map(PaymentRequestRs::from).orElseThrow(() -> new IllegalArgumentException("Exept"));
    }

    @PostMapping
    public ResponseEntity<PaymentRequestRs> create(
            @Valid @RequestBody PaymentRequestRq rq) {
        PaymentRequestRs saved = PaymentRequestRs.from(
                paymentRequestService.createPaymentRequest(
                        70L,
                        rq.receiverId(),
                        rq.amount(),
                        rq.description(),
                        LocalDate.now().plusDays(12))
        );
        return ResponseEntity.created(
                URI.create("/api/payment-request/" + saved.id())
        ).body(saved);
    }

    @PutMapping("/{id}")
    public PaymentRequestRs update(
            @Valid @PathVariable Long id, @RequestBody PaymentRequestForm form) {
        return paymentRequestService.updatePaymentRequest(id, form).map(PaymentRequestRs::from)
                .orElseThrow(() -> new IllegalArgumentException("Exception"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!paymentRequestService.delete(id)) throw new IllegalArgumentException("Exception");
        return ResponseEntity.noContent().build();
    }

}
