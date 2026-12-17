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
            User admin = userRepository.findByEmail("carmelo.salis85@gmail.com")
                    .orElseThrow(() -> new RuntimeException("Admin not found"));

            User thomas = userRepository.findByEmail("thomas.martin@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Thomas", "Martin", "thomas.martin@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User sophie = userRepository.findByEmail("sophie.wilson@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Sophie", "Wilson", "sophie.wilson@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User james = userRepository.findByEmail("james.taylor@gmail.com").orElseGet(() -> userRepository.save(
                    new User("James", "Taylor", "james.taylor@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User olivia = userRepository.findByEmail("olivia.thompson@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Olivia", "Thompson", "olivia.thompson@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User daniel = userRepository.findByEmail("daniel.white@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Daniel", "White", "daniel.white@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User amelia = userRepository.findByEmail("amelia.harris@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Amelia", "Harris", "amelia.harris@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User henry = userRepository.findByEmail("henry.clark@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Henry", "Clark", "henry.clark@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User charlotte = userRepository.findByEmail("charlotte.lewis@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Charlotte", "Lewis", "charlotte.lewis@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User jack = userRepository.findByEmail("jack.walker@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Jack", "Walker", "jack.walker@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User grace = userRepository.findByEmail("grace.hall@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Grace", "Hall", "grace.hall@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User lucas = userRepository.findByEmail("lucas.allen@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Lucas", "Allen", "lucas.allen@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User mia = userRepository.findByEmail("mia.young@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Mia", "Young", "mia.young@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User ethan = userRepository.findByEmail("ethan.king@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Ethan", "King", "ethan.king@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User ella = userRepository.findByEmail("ella.wright@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Ella", "Wright", "ella.wright@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User benjamin = userRepository.findByEmail("benjamin.scott@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Benjamin", "Scott", "benjamin.scott@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User lily = userRepository.findByEmail("lily.green@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Lily", "Green", "lily.green@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User samuel = userRepository.findByEmail("samuel.adams@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Samuel", "Adams", "samuel.adams@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User chloe = userRepository.findByEmail("chloe.baker@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Chloe", "Baker", "chloe.baker@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User ryan = userRepository.findByEmail("ryan.mitchell@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Ryan", "Mitchell", "ryan.mitchell@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            User zoe = userRepository.findByEmail("zoe.carter@gmail.com").orElseGet(() -> userRepository.save(
                    new User("Zoe", "Carter", "zoe.carter@gmail.com", UserRole.USER, AuthProvider.LOCAL)
            ));

            System.out.println("TOTAL USERS: " + userRepository.count());

            if (paymentRequestRepository.count() == 0) {

                List<User> receivers = List.of(
                        thomas, sophie, james, olivia, daniel,
                        amelia, henry, charlotte, jack, grace,
                        lucas, mia, ethan, ella, benjamin,
                        lily, samuel, chloe, ryan, zoe
                );

                List<String> descriptions = List.of(
                        "Monthly subscription",
                        "Service payment",
                        "Product purchase",
                        "Annual subscription",
                        "Maintenance service",
                        "Consulting service",
                        "Software license",
                        "Support service",
                        "Project payment",
                        "Additional service"
                );

                List<PaymentRequest> requests = new java.util.ArrayList<>();

                for (int i = 0; i < 30; i++) {

                    User receiver = receivers.get(i % receivers.size());

                    BigDecimal amount = new BigDecimal(
                            String.format(java.util.Locale.US, "%.2f", 50 + (i * 37.5))
                    );

                    String description = descriptions.get(i % descriptions.size());

                    LocalDate dueDate = LocalDate.now().plusDays((i % 20) + 1);

                    PaymentRequest request = new PaymentRequest(
                            admin,
                            receiver,
                            amount,
                            description,
                            dueDate
                    );

                    requests.add(request);
                }

                paymentRequestRepository.saveAll(requests);
            }

        };
    }
}
