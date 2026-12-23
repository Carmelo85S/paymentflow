package org.paymentflow.paymentflow.repository;

import org.paymentflow.paymentflow.model.User;
import org.paymentflow.paymentflow.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    List<User> findAllUserByRole(UserRole role);
}
