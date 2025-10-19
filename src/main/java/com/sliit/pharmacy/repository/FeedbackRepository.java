package com.sliit.pharmacy.repository;

import com.sliit.pharmacy.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByMedicineId(Long medicineId);
    List<Feedback> findByCustomerId(Long customerId);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.medicine.id = :medicineId")
    Optional<Double> getAverageRatingByMedicineId(@Param("medicineId") Long medicineId);
}
