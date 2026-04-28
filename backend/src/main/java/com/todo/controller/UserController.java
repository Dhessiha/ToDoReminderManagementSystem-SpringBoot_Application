package com.todo.controller;

import com.todo.model.User;
import com.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // POST /api/users/register
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        try {
            String fullName = (String) body.getOrDefault("fullName", "");
            String username = (String) body.getOrDefault("username", "");
            String password = (String) body.getOrDefault("password", "");
            String confirmPassword = (String) body.getOrDefault("confirmPassword", "");
            String email = (String) body.getOrDefault("email", "");
            String phone = (String) body.getOrDefault("phone", "");
            String gender = (String) body.getOrDefault("gender", "");
            int age = ((Number) body.getOrDefault("age", 0)).intValue();
            String preferredLanguage = (String) body.getOrDefault("preferredLanguage", "English");

            Map<String, Object> result = userService.register(
                fullName, username, password, confirmPassword,
                email, phone, gender, age, preferredLanguage
            );
            boolean success = (boolean) result.get("success");
            return success ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    // POST /api/users/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.getOrDefault("username", "");
            String password = (String) body.getOrDefault("password", "");
            Map<String, Object> result = userService.login(username, password);
            boolean success = (boolean) result.get("success");
            return success ? ResponseEntity.ok(result) : ResponseEntity.status(401).body(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/users  (admin)
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}
