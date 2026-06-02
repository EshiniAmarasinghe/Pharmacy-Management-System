// src/main/java/com/sliit/pharmacy/controller/InventoryController.java
package com.sliit.pharmacy.controller;

import com.sliit.pharmacy.model.Medicine;
import com.sliit.pharmacy.service.MedicineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/inventory") // Base path for all inventory endpoints
public class InventoryController {

    private final MedicineService medicineService;

    public InventoryController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    // === Updated Dashboard (Separate Low Stock and Out of Stock) ===
    @GetMapping
    public String inventoryDashboard(Model model) {
        List<Medicine> allMedicines = medicineService.getAllMedicines();

        // ✅ Separate LOW STOCK (quantity > 0) and OUT OF STOCK (quantity = 0)
        List<Medicine> lowStockItems = allMedicines.stream()
                .filter(m -> "Low Stock".equals(m.getInventoryStatus()))
                .collect(Collectors.toList());

        List<Medicine> outOfStockItems = allMedicines.stream()
                .filter(m -> "Out of Stock".equals(m.getInventoryStatus()))
                .collect(Collectors.toList());

        // Expiry alerts
        List<Medicine> expiringSoon = allMedicines.stream()
                .filter(m -> "Expiring Soon".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        List<Medicine> expiredItems = allMedicines.stream()
                .filter(m -> "Expired".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        // Add attributes to model
        model.addAttribute("totalMedicines", allMedicines.size());
        model.addAttribute("lowStockCount", lowStockItems.size());
        model.addAttribute("outOfStockCount", outOfStockItems.size()); // ✅ New
        model.addAttribute("expiringCount", expiringSoon.size());
        model.addAttribute("expiredCount", expiredItems.size());
        model.addAttribute("lowStockItems", lowStockItems);
        model.addAttribute("outOfStockItems", outOfStockItems); // ✅ New
        model.addAttribute("expiringSoon", expiringSoon);
        model.addAttribute("expiredItems", expiredItems);

        return "inventory/dashboard";
    }

    // === Updated Alerts Page (Separate Low Stock and Out of Stock) ===
    @GetMapping("/alerts")
    public String showInventoryAlerts(Model model) {
        List<Medicine> allMedicines = medicineService.getAllMedicines();

        List<Medicine> lowStock = allMedicines.stream()
                .filter(m -> "Low Stock".equals(m.getInventoryStatus()))
                .collect(Collectors.toList());

        List<Medicine> outOfStock = allMedicines.stream()
                .filter(m -> "Out of Stock".equals(m.getInventoryStatus()))
                .collect(Collectors.toList());

        List<Medicine> expiringSoon = allMedicines.stream()
                .filter(m -> "Expiring Soon".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        model.addAttribute("lowStock", lowStock);
        model.addAttribute("outOfStock", outOfStock);
        model.addAttribute("expiringSoon", expiringSoon);

        return "inventory/alerts";
    }
}