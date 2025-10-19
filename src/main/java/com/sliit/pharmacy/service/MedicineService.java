// src/main/java/com/sliit/pharmacy/service/MedicineService.java
package com.sliit.pharmacy.service;

import com.sliit.pharmacy.model.Medicine;
import com.sliit.pharmacy.observer.InventoryObserver;
import com.sliit.pharmacy.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final List<InventoryObserver> observers = new ArrayList<>();

    // Inject observers via constructor
    @Autowired
    public MedicineService(MedicineRepository medicineRepository,
                           com.sliit.pharmacy.observer.LowStockAlert lowStockAlert,
                           com.sliit.pharmacy.observer.ExpiryAlert expiryAlert) {
        this.medicineRepository = medicineRepository;
        this.observers.add(lowStockAlert);
        this.observers.add(expiryAlert);
    }

    // Notify all observers
    private void notifyObservers(Medicine medicine) {
        for (InventoryObserver observer : observers) {
            observer.update(medicine);
        }
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine getMedicineById(Long id) {
        return medicineRepository.findById(id).orElse(null);
    }

    public Medicine saveMedicine(Medicine medicine) {
        Medicine saved = medicineRepository.save(medicine);
        notifyObservers(saved); // 🔔 Trigger alerts.html
        return saved;
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public List<Medicine> searchMedicines(String keyword) {
        return medicineRepository.findByNameContainingIgnoreCase(keyword);
    }

    /**
     * Update stock and trigger inventory alerts.html.
     * Used when orders are placed or cancelled.
     */
    public void updateStock(Long medicineId, int newQuantity) {
        Medicine medicine = getMedicineById(medicineId);
        if (medicine != null) {
            medicine.setQuantity(newQuantity);
            notifyObservers(medicine); // 🔔 Check after stock change
            medicineRepository.save(medicine);
        }
    }
}