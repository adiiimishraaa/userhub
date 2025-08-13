package com.example.userhubui;

import com.example.userhubui.model.User;
import com.example.userhubui.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    public UserRestController(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    // ✅ GET all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // ✅ POST create user
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            return ResponseEntity.badRequest().body("Error: User with this email already exists!");
        }
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userRepository.save(user));
    }

    // ✅ PUT update user
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody User user) {
        Optional<User> existingUserWithEmail = userRepository.findByEmail(user.getEmail());
        if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId().equals(id)) {
            return ResponseEntity.badRequest().body("Error: Another user with this email already exists!");
        }

        Optional<User> userToUpdate = userRepository.findById(id);
        if (userToUpdate.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: User not found.");
        }

        User existing = userToUpdate.get();
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existing.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        }

        return ResponseEntity.ok(userRepository.save(existing));
    }

    // ✅ GET user by ID — FIXED version
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.badRequest().body("Error: User not found.");
        }
    }

    // ✅ BULK UPLOAD users from JSON
    @PostMapping("/bulk")
    public ResponseEntity<?> bulkUploadUsers(@RequestBody List<User> users) {
        for (User user : users) {
            user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        }
        return ResponseEntity.ok(userRepository.saveAll(users));
    }

    // ✅ PUT update user by email
    @PutMapping("/email/{email}")
    public ResponseEntity<?> updateUserByEmail(@PathVariable String email, @RequestBody User user) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: User not found.");
        }

        User existing = existingUser.get();
        existing.setName(user.getName());
        existing.setEmail(user.getEmail()); // allow email change if needed
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existing.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        }

        return ResponseEntity.ok(userRepository.save(existing));
    }

    // ✅ DELETE user
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.badRequest().body("Error: User not found.");
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted successfully");
    }
}
