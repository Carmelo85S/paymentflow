package org.paymentflow.paymentflow.test;

import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.awt.*;

@Component
public class Test implements CommandLineRunner {
    private final UserRepository userRepository;

    public Test(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        User user = new User("Carmelo Salis", "Salis", "carmelo.salis85@gmail.com", UserRole.ADMIN);
        userRepository.save(user);
    }
}
