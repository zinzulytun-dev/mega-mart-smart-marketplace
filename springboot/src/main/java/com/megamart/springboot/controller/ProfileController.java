package com.megamart.springboot.controller;

import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.service.ProductService;
import com.megamart.springboot.service.ProfileService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    private final ProductService productService;

    public ProfileController(
            ProfileService profileService,
            ProductService productService) {

        this.profileService = profileService;
        this.productService = productService;
    }

    // =========================
    // Show Profile
    // =========================
    @GetMapping
    public String profile(
            Authentication authentication,
            Model model) {

        // Get logged-in user's email
        String email = authentication.getName();

        // Get logged-in user
        User user = profileService.getUserByEmail(email);

        // Get user's posts
        List<Product> posts =
                profileService.getUserPosts(user);

        // Get profile statistics
        long postCount =
                profileService.getPostCount(user);

        long orderCount =
                profileService.getOrderCount(user);

        var totalExpense =
                profileService.getTotalExpense(user);

        var monthlyExpense =
                profileService.getMonthlyExpense(
                        user,
                        YearMonth.now()
                );
     // Get recent orders
     var recentOrders =
             profileService.getRecentOrders(user);


     // Get this month's expense by category
     var monthlyExpenseByCategory =
             profileService.getMonthlyExpenseByCategory(
                     user,
                     YearMonth.now()
             );


     // Current month
     String currentMonth =
             YearMonth.now()
                     .getMonth()
                     .toString();


        // Send data to profile page
        model.addAttribute("user", user);
        model.addAttribute("posts", posts);
        model.addAttribute("postCount", postCount);
        model.addAttribute("orderCount", orderCount);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("monthlyExpense", monthlyExpense);
        model.addAttribute(
                "recentOrders",
                recentOrders
        );

        model.addAttribute(
                "monthlyExpenseByCategory",
                monthlyExpenseByCategory
        );

        model.addAttribute(
                "currentMonth",
                currentMonth
        );


        return "profile";
    }

 // =========================
 // View Another User Profile
 // =========================
 @GetMapping("/user/{id}")
 public String viewUserProfile(
         @PathVariable("id") Long userId,
         Authentication authentication,
         Model model) {

     // Get the clicked user's profile
     User profileUser =
             profileService.getPublicProfile(userId);

     // Get products posted by this user
     List<Product> posts =
             profileService.getPublicProfilePosts(profileUser);

     // Send profile data to page
     model.addAttribute(
             "profileUser",
             profileUser
     );

     model.addAttribute(
             "posts",
             posts
     );

     return "profile-view";
 }

    // =========================
    // Update Email
    // =========================
    @PostMapping("/settings/email")
    public String updateEmail(
            @RequestParam("email") String newEmail,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            String currentEmail =
                    authentication.getName();

            User user =
                    profileService.getUserByEmail(
                            currentEmail
                    );

            profileService.updateEmail(
                    user,
                    newEmail
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Email updated successfully."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/profile";
    }


    // =========================
    // Update Phone
    // =========================
    @PostMapping("/settings/phone")
    public String updatePhone(
            @RequestParam("phone") String newPhone,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            String email =
                    authentication.getName();

            User user =
                    profileService.getUserByEmail(
                            email
                    );

            profileService.updatePhone(
                    user,
                    newPhone
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Phone number updated successfully."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/profile";
    }


    // =========================
    // Change Password
    // =========================
    @PostMapping("/settings/password")
    public String changePassword(
            @RequestParam("currentPassword")
            String currentPassword,

            @RequestParam("newPassword")
            String newPassword,

            @RequestParam("confirmPassword")
            String confirmPassword,

            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            String email =
                    authentication.getName();

            User user =
                    profileService.getUserByEmail(
                            email
                    );

            profileService.changePassword(
                    user,
                    currentPassword,
                    newPassword,
                    confirmPassword
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Password changed successfully."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/profile";
    }
    		// =========================
    		// Update Profile Photo
    		// =========================
    		@PostMapping("/settings/photo")
    		public String updateProfilePhoto(
    		        @RequestParam("profilePhoto")
    		        MultipartFile image,

    		        Authentication authentication,
    		        RedirectAttributes redirectAttributes) {

    		    try {

    		        String email =
    		                authentication.getName();

    		        User user =
    		                profileService.getUserByEmail(email);

    		        profileService.updateProfilePhoto(
    		                user,
    		                image
    		        );

    		        redirectAttributes.addFlashAttribute(
    		                "success",
    		                "Profile photo updated successfully."
    		        );

    		    } catch (IOException | RuntimeException e) {

    		        redirectAttributes.addFlashAttribute(
    		                "error",
    		                e.getMessage()
    		        );
    		    }

    		    return "redirect:/profile";
    		}
    		// =========================
    		// Show Profile Settings
    		// =========================
    		@GetMapping("/settings")
    		public String profileSettings(
    		        Authentication authentication,
    		        Model model) {

    		    String email = authentication.getName();

    		    User user =
    		            profileService.getUserByEmail(email);

    		    model.addAttribute("user", user);

    		    return "profile-settings";
    		}
    		
    		// =========================
    		// Delete Own Product
    		// =========================
    		@PostMapping("/delete-product/{id}")
    		public String deleteProduct(
    		        @PathVariable("id") Long productId,
    		        Authentication authentication,
    		        RedirectAttributes redirectAttributes) {

    		    try {

    		        // Get logged-in user
    		        String email = authentication.getName();

    		        User user =
    		                profileService.getUserByEmail(email);

    		        // Find product
    		        Product product =
    		                productService.getProductById(productId);

    		        // Product does not exist
    		        if (product == null) {

    		            redirectAttributes.addFlashAttribute(
    		                    "error",
    		                    "Product not found."
    		            );

    		            return "redirect:/profile";
    		        }

    		        // Security check:
    		        // Only the product owner can delete it
    		        if (!product.getUser().getId().equals(user.getId())) {

    		            redirectAttributes.addFlashAttribute(
    		                    "error",
    		                    "You are not allowed to delete this product."
    		            );

    		            return "redirect:/profile";
    		        }

    		        // Delete product
    		        productService.deleteProduct(productId);

    		        redirectAttributes.addFlashAttribute(
    		                "success",
    		                "Product deleted successfully."
    		        );

    		    } catch (RuntimeException e) {

    		        redirectAttributes.addFlashAttribute(
    		                "error",
    		                "Unable to delete this product."
    		        );
    		    }

    		    return "redirect:/profile";
    		}
    		

}
