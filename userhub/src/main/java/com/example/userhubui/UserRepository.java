package com.example.userhubui.repository;

import com.example.userhubui.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional; // Import Optional

public interface UserRepository extends MongoRepository<User, String> {
    // This method will allow you to find a user by their email address
    Optional<User> findByEmail(String email);
}
