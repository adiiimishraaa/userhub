package com.example.userhubui.controller;

import com.example.userhubui.model.User;
import com.example.userhubui.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // Added for passing error messages
import org.springframework.web.bind.annotation.*;
import java.util.Optional; // Added for findByEmail

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    public UserController(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("user", new User()); // Add an empty user object for the form
        return "index";
    }

    @PostMapping("/users")
    public String addUser(@ModelAttribute User user, Model model) { // Added Model parameter
        // Check for duplicate email before saving
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            // If a user with this email already exists, add an error message and return to the form
            model.addAttribute("errorMessage", "User with this email already exists!");
            model.addAttribute("users", userRepository.findAll()); // Re-add existing users to display them
            return "index"; // Return to the index page to show the error
        }

        // Hash the password before saving
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/";
    }

    @PostMapping("/users/update")
    public String updateUser(@ModelAttribute User user, Model model) { // Added Model parameter
        // When updating, check for duplicate email but allow the original user to keep their email
        Optional<User> existingUserByEmail = userRepository.findByEmail(user.getEmail());
        if (existingUserByEmail.isPresent() && !existingUserByEmail.get().getId().equals(user.getId())) {
            model.addAttribute("errorMessage", "Another user with this email already exists!");
            model.addAttribute("users", userRepository.findAll());
            return "index";
        }

        // Fetch the existing user to retain the old password if a new one isn't provided
        userRepository.findById(user.getId()).ifPresent(existingUser -> {
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                // New password provided, hash it
                user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
            } else {
                // No new password, retain the old one
                user.setPassword(existingUser.getPassword());
            }
        });

        userRepository.save(user);
        return "redirect:/";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable String id) {
        userRepository.deleteById(id);
        return "redirect:/";
    }
}