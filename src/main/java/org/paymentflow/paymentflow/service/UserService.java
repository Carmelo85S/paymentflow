package org.paymentflow.paymentflow.service;

import org.paymentflow.paymentflow.form.UserFormRegister;
import org.paymentflow.paymentflow.model.AuthProvider;
import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.paymentflow.paymentflow.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public List<User> findAllUsersByRole(UserRole role) {
        return userRepository.findAllUserByRole(role);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByMail(String email) {
        return userRepository.findByEmail(email);
    }

    public Long getUserIdByEmail(String email) {
        return findByMail(email)
                .orElseThrow(() ->
                        new IllegalStateException("User not found"))
                .getId();
    }

    public User register (UserFormRegister userFormRegister){
        if(userRepository.findByEmail(userFormRegister.getEmail()).isPresent()){
            throw new IllegalArgumentException(" Email already registered");
        }

        if(!userFormRegister.getPassword().equals(userFormRegister.getConfirmPassword())){
            throw new IllegalArgumentException(" Password does not match");
        }

        String passwordHash = passwordEncoder.encode(userFormRegister.getPassword());

        User user = new User(
                userFormRegister.getName(),
                userFormRegister.getLastName(),
                userFormRegister.getEmail(),
                UserRole.USER,
                AuthProvider.LOCAL
        );
        user.setPasswordHash(passwordHash);

        return userRepository.save(user);
    }


    public boolean authenticateUser (String email, String password){
        Optional<User> userOptional = userRepository.findByEmail(email);
        if(userOptional.isEmpty()){
            return false;
        }

        User user = userOptional.get();
        if(user.getPasswordHash() == null){
            return false;
        }

        return passwordEncoder.matches(password, user.getPasswordHash());
    }

}