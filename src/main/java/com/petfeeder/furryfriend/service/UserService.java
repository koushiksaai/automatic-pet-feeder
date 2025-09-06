package com.petfeeder.furryfriend.service;

import com.petfeeder.furryfriend.model.User;
import com.petfeeder.furryfriend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(User user) throws Exception {
        // Check if username already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new Exception("Username '" + user.getUsername() + "' already exists.");
        }
        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new Exception("Email '" + user.getEmail() + "' is already registered.");
        }

        // Securely hash the plain-text password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save the user (with pet details included) to the database
        return userRepository.save(user);
    }

    public boolean isUsernameAvailable(String username) {
        // Returns true if no user is found with that username
        return userRepository.findByUsername(username).isEmpty();
    }
}