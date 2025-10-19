package com.sliit.pharmacy.controller;

import com.sliit.pharmacy.model.Feedback;
import com.sliit.pharmacy.model.Medicine;
import com.sliit.pharmacy.service.FeedbackService;
import com.sliit.pharmacy.service.MedicineService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final MedicineService medicineService;

    public FeedbackController(FeedbackService feedbackService, MedicineService medicineService) {
        this.feedbackService = feedbackService;
        this.medicineService = medicineService;
    }

    // Show feedback form for a medicine
    @GetMapping("/add/{medicineId}")
    public String showFeedbackForm(@PathVariable Long medicineId, Model model) {
        Medicine medicine = medicineService.getMedicineById(medicineId);
        model.addAttribute("medicine", medicine);
        model.addAttribute("feedback", new Feedback());
        return "feedback/add";
    }

    // Handle feedback submission (Customer)
    @PostMapping("/add")
    public String submitFeedback(@ModelAttribute Feedback feedback,
                                 Authentication auth,
                                 @RequestParam Long medicineId,
                                 RedirectAttributes redirectAttributes) {
        Medicine medicine = medicineService.getMedicineById(medicineId);
        feedback.setMedicine(medicine);
        feedbackService.saveFeedback(feedback, auth.getName());
        redirectAttributes.addFlashAttribute("message", "Feedback submitted successfully.");
        return "redirect:/feedback/medicine/" + medicineId;
    }

    // View all feedback for a medicine
    @GetMapping("/medicine/{medicineId}")
    public String viewMedicineFeedback(@PathVariable Long medicineId, Authentication auth, Model model) {
        Medicine medicine = medicineService.getMedicineById(medicineId);
        model.addAttribute("medicine", medicine);
        model.addAttribute("feedbackList", feedbackService.getFeedbackByMedicine(medicineId));
        model.addAttribute("averageRating", feedbackService.getAverageRating(medicineId));
        model.addAttribute("currentUserEmail", auth != null ? auth.getName() : null);
        return "feedback/medicine";
    }

    // Update own feedback (Customer)
    @PostMapping("/update/{id}")
    public String updateFeedback(@PathVariable Long id,
                                 @RequestParam int rating,
                                 @RequestParam String comment,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            feedbackService.updateFeedback(id, rating, comment, auth.getName());
            redirectAttributes.addFlashAttribute("message", "Feedback updated successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        Feedback fb = feedbackService.getFeedbackById(id);
        return "redirect:/feedback/medicine/" + fb.getMedicine().getId();
    }

    // Delete own feedback (Customer)
    @PostMapping("/delete/{id}")
    public String deleteFeedback(@PathVariable Long id,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            Feedback fb = feedbackService.getFeedbackById(id);
            feedbackService.deleteFeedbackByIdAndCustomer(id, auth.getName());
            redirectAttributes.addFlashAttribute("message", "Feedback deleted successfully.");
            return "redirect:/feedback/medicine/" + fb.getMedicine().getId();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/store";
        }
    }

    // Admin: Delete any feedback
    @PostMapping("/admin/delete/{id}")
    public String deleteFeedbackByAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            feedbackService.deleteFeedbackById(id);
            redirectAttributes.addFlashAttribute("message", "Feedback deleted by admin.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/feedback";
    }

    // Admin: View all feedback
    @GetMapping("/admin")
    public String listAllFeedback(Model model) {
        model.addAttribute("feedbackList", feedbackService.getAllFeedback());
        return "admin/feedback/list";
    }
}
