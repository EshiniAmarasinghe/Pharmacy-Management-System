package com.sliit.pharmacy.controller;

import com.sliit.pharmacy.model.User;
import com.sliit.pharmacy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    // -------------------- CUSTOMER PROFILE --------------------

    // View profile
    @GetMapping("/profile")
    public String viewProfile(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findUserByEmail(email);
        model.addAttribute("user", user);
        return "profile/view";
    }

    // Edit profile form
    @GetMapping("/profile/edit")
    public String editProfileForm(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findUserByEmail(email);
        model.addAttribute("user", user);
        return "profile/edit";
    }

    // Update profile
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User updatedUser,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        String email = authentication.getName();
        User currentUser = userService.findUserByEmail(email);

        // Update basic details
        currentUser.setFirstName(updatedUser.getFirstName());
        currentUser.setLastName(updatedUser.getLastName());
        currentUser.setPhoneNumber(updatedUser.getPhoneNumber());
        currentUser.setAddress(updatedUser.getAddress());
        currentUser.setDiscountType(updatedUser.getDiscountType());

        userService.saveUser(currentUser);
        redirectAttributes.addFlashAttribute("message", "Profile updated successfully.");
        return "redirect:/profile";
    }

    // Delete own profile (Customer)
    @PostMapping("/profile/delete")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public String deleteOwnProfile(@AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {

        String email = userDetails.getUsername();
        userService.deleteUserByEmail(email);

        // Logout after deletion
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        redirectAttributes.addFlashAttribute("message", "Your account has been deleted successfully.");
        return "redirect:/auth/login?deleted";
    }

    // -------------------- ADMIN CUSTOMER MANAGEMENT --------------------

    // List all customers
    @GetMapping("/admin/customers")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_PHARMACIST', 'ROLE_MANAGER')")
    public String listAllCustomers(Model model) {
        model.addAttribute("customers", userService.getAllUsers());
        return "admin/customers/list";
    }

    // Delete any customer (AJAX / Axios)
    @DeleteMapping("/admin/customers/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @ResponseBody
    public ResponseEntity<String> deleteCustomerByAdmin(@PathVariable Long id) {
        try {
            userService.deleteUserById(id);
            return ResponseEntity.ok("Customer deleted successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error deleting customer: " + e.getMessage());
        }
    }
}