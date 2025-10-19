// src/main/java/com/sliit/pharmacy/observer/ExpiryAlert.java
package com.sliit.pharmacy.observer;

import com.sliit.pharmacy.model.Medicine;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class ExpiryAlert implements InventoryObserver {
    @Override
    public void update(Medicine medicine) {
        if (medicine.getExpiryDate() != null) {
            long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), medicine.getExpiryDate());
            if (daysUntilExpiry <= 30 && daysUntilExpiry >= 0) {
                System.out.println("⚠️ EXPIRY ALERT: " + medicine.getName() +
                        " expires in " + daysUntilExpiry + " days!");
            }
        }
    }
}