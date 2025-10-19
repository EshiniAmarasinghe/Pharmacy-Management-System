// src/main/java/com/sliit/pharmacy/observer/LowStockAlert.java
package com.sliit.pharmacy.observer;

import com.sliit.pharmacy.model.Medicine;
import org.springframework.stereotype.Component;

@Component
public class LowStockAlert implements InventoryObserver {
    @Override
    public void update(Medicine medicine) {
        if (medicine.getQuantity() != null &&
                medicine.getLowStockThreshold() != null &&
                medicine.getQuantity() <= medicine.getLowStockThreshold()) {
            System.out.println("🚨 LOW STOCK ALERT: " + medicine.getName() +
                    " has only " + medicine.getQuantity() + " units left!");
            // In real app: send email, log, or show in dashboard
        }
    }
}