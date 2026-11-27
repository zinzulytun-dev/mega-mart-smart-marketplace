package com.megamart.springboot.service;

import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.ProductRepository;
import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // =====================================================
    // USER
    // =====================================================

    // Get user by email
    public User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }


    // =====================================================
    // PUBLIC PROFILE
    // =====================================================

    // Get another user's public profile
    public User getPublicProfile(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }


    // =====================================================
    // PRODUCTS / POSTS
    // =====================================================

 // =========================
 // Get active products posted by logged-in user
 // =========================
 public List<Product> getUserPosts(User user) {

     return productRepository.findActiveByUser(user);
 }


 // =========================
 // Get active products for public profile
 // =========================
 // Deleted products do NOT appear
 public List<Product> getPublicProfilePosts(User user) {

     return productRepository.findActiveByUser(user);
 }


 // =========================
 // Number of ACTIVE posts
 // =========================
 public long getPostCount(User user) {

     return productRepository
             .findActiveByUser(user)
             .size();
 }


    // =====================================================
    // ORDERS
    // =====================================================

    // Get number of orders
    public long getOrderCount(User user) {

        return orderRepository.countByUser(user);
    }


    // Get recent orders
    public List<Order> getRecentOrders(User user) {

        return orderRepository
                .findTop5ByUserOrderByOrderDateDesc(user);
    }


    // =====================================================
    // EXPENSE
    // =====================================================

    // Get total expense
    public BigDecimal getTotalExpense(User user) {

        return orderRepository.getTotalExpense(user);
    }


    // Get expense for a specific month
    public BigDecimal getMonthlyExpense(
            User user,
            YearMonth month) {

        LocalDateTime startDate =
                month.atDay(1).atStartOfDay();

        LocalDateTime endDate =
                month.plusMonths(1)
                        .atDay(1)
                        .atStartOfDay();

        return orderRepository.getMonthlyExpense(
                user,
                startDate,
                endDate
        );
    }


    // Get monthly expense by category
    public List<Object[]> getMonthlyExpenseByCategory(
            User user,
            YearMonth month) {

        LocalDateTime startDate =
                month.atDay(1).atStartOfDay();

        LocalDateTime endDate =
                month.plusMonths(1)
                        .atDay(1)
                        .atStartOfDay();

        return orderRepository.getMonthlyExpenseByCategory(
                user,
                startDate,
                endDate
        );
    }


    // =====================================================
    // UPDATE EMAIL
    // =====================================================

    public void updateEmail(
            User user,
            String newEmail) {

        if (newEmail == null || newEmail.isBlank()) {

            throw new RuntimeException(
                    "Email cannot be empty."
            );
        }

        if (!newEmail.equals(user.getEmail())
                && userRepository.existsByEmail(newEmail)) {

            throw new RuntimeException(
                    "Email is already in use."
            );
        }

        user.setEmail(newEmail);

        userRepository.save(user);
    }


    // =====================================================
    // UPDATE PHONE
    // =====================================================

    public void updatePhone(
            User user,
            String newPhone) {

        if (newPhone == null || newPhone.isBlank()) {

            throw new RuntimeException(
                    "Phone number cannot be empty."
            );
        }

        if (!newPhone.equals(user.getPhone())
                && userRepository.existsByPhone(newPhone)) {

            throw new RuntimeException(
                    "Phone number is already in use."
            );
        }

        user.setPhone(newPhone);

        userRepository.save(user);
    }


    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    public void changePassword(
            User user,
            String currentPassword,
            String newPassword,
            String confirmPassword) {


        // Check current password
        if (currentPassword == null
                || !passwordEncoder.matches(
                        currentPassword,
                        user.getPassword())) {

            throw new RuntimeException(
                    "Current password is incorrect."
            );
        }


        // Check new password
        if (newPassword == null
                || newPassword.isBlank()) {

            throw new RuntimeException(
                    "New password cannot be empty."
            );
        }


        // Confirm password
        if (confirmPassword == null
                || !newPassword.equals(confirmPassword)) {

            throw new RuntimeException(
                    "New passwords do not match."
            );
        }


        // Password length
        if (newPassword.length() < 8) {

            throw new RuntimeException(
                    "Password must be at least 8 characters."
            );
        }


        // Uppercase
        if (!newPassword.matches(".*[A-Z].*")) {

            throw new RuntimeException(
                    "Password must contain at least one uppercase letter."
            );
        }


        // Lowercase
        if (!newPassword.matches(".*[a-z].*")) {

            throw new RuntimeException(
                    "Password must contain at least one lowercase letter."
            );
        }


        // Number
        if (!newPassword.matches(".*\\d.*")) {

            throw new RuntimeException(
                    "Password must contain at least one number."
            );
        }


        // Prevent same password
        if (passwordEncoder.matches(
                newPassword,
                user.getPassword())) {

            throw new RuntimeException(
                    "New password must be different from the current password."
            );
        }


        // Encrypt
        user.setPassword(
                passwordEncoder.encode(newPassword)
        );


        // Save
        userRepository.save(user);
    }


    // =====================================================
    // UPDATE PROFILE PHOTO
    // =====================================================

    public void updateProfilePhoto(
            User user,
            MultipartFile image) throws IOException {


        // Check file
        if (image == null || image.isEmpty()) {

            throw new RuntimeException(
                    "Please select a profile photo."
            );
        }


        // Check image type
        String contentType =
                image.getContentType();

        if (contentType == null
                || !contentType.startsWith("image/")) {

            throw new RuntimeException(
                    "Only image files are allowed."
            );
        }


        // Create upload directory
        Path uploadPath =
                Paths.get("uploads/profiles");


        if (!Files.exists(uploadPath)) {

            Files.createDirectories(uploadPath);
        }


        // Generate filename
        String originalFileName =
                image.getOriginalFilename();

        String fileName =
                System.currentTimeMillis()
                        + "_"
                        + originalFileName;


        // Save image
        Path filePath =
                uploadPath.resolve(fileName);


        Files.copy(
                image.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );


        // Save path
        user.setProfilePhoto(
                "/uploads/profiles/" + fileName
        );


        userRepository.save(user);
    }
}