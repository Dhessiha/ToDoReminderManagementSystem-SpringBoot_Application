package com.todo.service;

import com.todo.model.User;
import com.todo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> register(String fullName, String username, String password,
                                         String confirmPassword, String email, String phone,
                                         String gender, int age, String preferredLanguage) {

        if (!password.equals(confirmPassword)) {
            return Map.of("success", false, "message", "Passwords do not match");
        }
        if (userRepository.existsByUsername(username)) {
            return Map.of("success", false, "message", "Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            return Map.of("success", false, "message", "Email already registered");
        }

        User user = new User(fullName, username, password, email, phone, gender, age, preferredLanguage);
        User saved = userRepository.save(user);

        return Map.of(
            "success", true,
            "message", "Registration Successful!",
            "userId", "U" + saved.getId(),
            "accountStatus", saved.getAccountStatus()
        );
    }

    public Map<String, Object> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameAndPassword(username, password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return Map.of(
                "success", true,
                "message", "Login Successful!",
                "userId", user.getId(),
                "fullName", user.getFullName(),
                "username", user.getUsername()
            );
        }
        return Map.of("success", false, "message", "Invalid credentials");
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
