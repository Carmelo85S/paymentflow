package org.paymentflow.paymentflow.service;

import org.paymentflow.paymentflow.model.Payment;
import org.paymentflow.paymentflow.model.PaymentType;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

   /* private final List<Payment> transactions = List.of(
            new Payment(
                    new BigDecimal("9000000.00"),
                    PaymentType.PAYMENT,
                    new User(
                            "Carmelo",
                            "Salis",
                            "carmelo.salis85@gmail.com",
                            UserRole.USER
                    )
            ),
            new Payment(
                    new BigDecimal("9000000.00"),
                    PaymentType.PAYMENT,
                    new User(
                            "Alexander",
                            "Salis",
                            "alex.salis22@gmail.com",
                            UserRole.USER
                    )
            ),
            new Payment(
                    new BigDecimal("50000.00"),
                    PaymentType.PAYMENT,
                    new User(
                            "Angelica",
                            "Salis",
                            "angelica.salis90@gmail.com",
                            UserRole.USER
                    )
            ),
            new Payment(
                    new BigDecimal("12000.00"),
                    PaymentType.PAYMENT,
                    new User(
                            "Isabella",
                            "Salis",
                            "isaella.salis20@gmail.com",
                            UserRole.USER
                    )
            )
    );

    public List<Payment> findAll() {
        return transactions;
    }

    public Optional<Payment> findByPaymentId(String paymentId) {

        transactions.forEach(payment ->
                System.out.println(payment.getPaymentId())
        );

        return transactions.stream()
                .filter(payment -> payment.getPaymentId().equals(paymentId))
                .findFirst();
    }

    public Optional<Payment> findById(String paymentId) //ONLY FOR TEST, USE Long id
     {
        return transactions.stream().filter(payment -> payment.getPaymentId().equals(paymentId)).findFirst();

                //payment.getId().equals(id)).findFirst();
    }

    */
}


