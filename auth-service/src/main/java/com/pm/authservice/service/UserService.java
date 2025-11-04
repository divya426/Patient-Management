package com.pm.authservice.service;

import com.pm.authservice.model.User;
import com.pm.authservice.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
public class UserService {

    private final UserRepository userRepository;


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository; }



    public Optional<User> findByEmail(String email) {

         return userRepository.findByEmail(email);
        // Implementation to find user by email
    }
}
