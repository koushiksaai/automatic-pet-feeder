package com.petfeeder.furryfriend.repository;

import com.petfeeder.furryfriend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    // **FIX**: Added the missing findByEmail method
    Optional<User> findByEmail(String email);

    // This method is for the login functionality
    Optional<User> findByUsernameOrEmail(String username, String email);
}
