package com.megamart.springboot.service;


import com.megamart.springboot.entity.User;
import com.megamart.springboot.entity.Role;
import com.megamart.springboot.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class UserService {


    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;



    // Constructor Injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ){

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

    }



    // Find user by email
    public User findByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElse(null);

    }




    // Register new user
    public User registerUser(User user) {

        // Email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists.");
        }
        
        if (user.getPhone() != null
                && userRepository.existsByPhone(user.getPhone())) {

            throw new RuntimeException(
                    "Phone number already exists."
            );
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.setRole(Role.USER);
        user.setAccountLocked(false);
        user.setEmailVerified(false);
        user.setFailedAttempts(0);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }
    
    public User loginUser(String emailOrPhone, String password) {


        User user = null;


        // Search by email or phone
        if(emailOrPhone.contains("@")) {

            user = userRepository.findByEmail(emailOrPhone)
                    .orElse(null);

        }
        else {

            user = userRepository.findByPhone(emailOrPhone)
                    .orElse(null);

        }



        // User not found
        if(user == null) {

            return null;

        }



        // Check account lock
        if(user.isAccountLocked()) {

            return null;

        }



        // Check password
        if(passwordEncoder.matches(
                password,
                user.getPassword()
        )) {


            // Reset failed attempts
            user.setFailedAttempts(0);

            userRepository.save(user);


            return user;

        }


        else {


            // Wrong password
            int attempts = user.getFailedAttempts() + 1;


            user.setFailedAttempts(attempts);



            // Lock after 3 attempts
            if(attempts >= 3) {

                user.setAccountLocked(true);

            }


            userRepository.save(user);


            return null;

        }

    }
    
    public boolean isAccountLocked(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return user.isAccountLocked();
    }
    public User saveUser(User user) {

        return userRepository.save(user);
    }


}