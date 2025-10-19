// src/main/java/com/sliit/pharmacy/service/FeedbackService.java
package com.sliit.pharmacy.service;

import com.sliit.pharmacy.model.Feedback;
import com.sliit.pharmacy.model.User;
import com.sliit.pharmacy.repository.FeedbackRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserService userService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           UserService userService) {
        this.feedbackRepository = feedbackRepository;
        this.userService = userService;
    }

    // Save feedback (customer)
    public Feedback saveFeedback(Feedback feedback, String customerEmail) {
        User customer = userService.findUserByEmail(customerEmail);
        feedback.setCustomer(customer);
        return feedbackRepository.save(feedback);
    }

    // Get all feedback for a medicine
    public List<Feedback> getFeedbackByMedicine(Long medicineId) {
        return feedbackRepository.findByMedicineId(medicineId);
    }

    // Get all feedback by a customer
    public List<Feedback> getFeedbackByCustomer(String email) {
        User customer = userService.findUserByEmail(email);
        return feedbackRepository.findByCustomerId(customer.getId());
    }

    // Get average rating for a medicine
    public double getAverageRating(Long medicineId) {
        return feedbackRepository.getAverageRatingByMedicineId(medicineId)
                .orElse(0.0); // default to 0 if no feedback
    }

    // Update feedback (customer)
    public void updateFeedback(Long id, int rating, String comment, String email) {
        Feedback fb = feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found"));
        if (!fb.getCustomer().getEmail().equals(email)) {
            throw new RuntimeException("Not authorized to update this feedback");
        }
        fb.setRating(rating);
        fb.setComment(comment);
        feedbackRepository.save(fb);
    }

    // Delete feedback (customer)
    public void deleteFeedbackByIdAndCustomer(Long id, String email) {
        Feedback fb = feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found"));
        if (!fb.getCustomer().getEmail().equals(email)) {
            throw new RuntimeException("Not authorized to delete this feedback");
        }
        feedbackRepository.delete(fb);
    }

    // Delete feedback by ID (admin)
    public void deleteFeedbackById(Long id) {
        feedbackRepository.deleteById(id);
    }

    // Admin: get all feedback
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    // Get feedback by ID
    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found"));
    }
}
