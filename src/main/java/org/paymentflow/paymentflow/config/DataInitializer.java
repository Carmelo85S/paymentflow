package org.paymentflow.paymentflow.config;

import org.paymentflow.paymentflow.model.AuthProvider;
import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.PaymentRequestRepository;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(UserRepository userRepository, PaymentRequestRepository paymentRequestRepository){
        return args -> {
            User admin = userRepository.findByEmail("carmelo.admin@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Carmelo", "Salis", "carmelo.admin@gmail.com", UserRole.ADMIN, AuthProvider.LOCAL)
            ));

            User gianni = userRepository.findByEmail("gianni.user@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Gianni", "Salis", "gianni.user@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User anna = userRepository.findByEmail("anna.user@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Anna", "Fois", "anna.user@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User admin1 = userRepository.findByEmail("angelica.user@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Angelica", "Salis", "angelica.user@gmail.com", UserRole.ADMIN, AuthProvider.GOOGLE)
            ));

            User isabella = userRepository.findByEmail("isabella.love@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Isabella", "Salis", "isabella.love@gmail.com", UserRole.USER, AuthProvider.GITHUB)
            ));
            User alexander = userRepository.findByEmail("alexander.love@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Alexander", "Salis", "alexander.love@gmail.com", UserRole.USER, AuthProvider.GITHUB)
            ));

            if(paymentRequestRepository.count() == 0){
                PaymentRequest request1 = new PaymentRequest(admin, gianni, new BigDecimal(430.00), "Test payment1", LocalDate.now().plusDays(7));
                PaymentRequest request2 = new PaymentRequest(admin1, alexander, new BigDecimal(30.00), "Test paymen2", LocalDate.now().plusDays(7));
                PaymentRequest request3 = new PaymentRequest(admin, isabella, new BigDecimal(40.00), "Test payment3", LocalDate.now().plusDays(7));
                PaymentRequest request4 = new PaymentRequest(admin, anna, new BigDecimal(260.00), "Test payment4", LocalDate.now().plusDays(7));

                paymentRequestRepository.saveAll(List.of(request1, request2, request3, request4));
            }

        };
    }
}
