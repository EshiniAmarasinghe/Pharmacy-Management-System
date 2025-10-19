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

    // === Existing Dashboard (Home) ===
    @GetMapping
    public String inventoryDashboard(Model model) {
        List<Medicine> allMedicines = medicineService.getAllMedicines();

        // Null-safe filtering for inventory status
        List<Medicine> lowStockItems = allMedicines.stream()
                .filter(m -> {
                    String status = m.getInventoryStatus();
                    return "Low Stock".equals(status) || "Out of Stock".equals(status);
                })
                .collect(Collectors.toList());

        // Null-safe filtering for expiry status
        List<Medicine> expiringSoon = allMedicines.stream()
                .filter(m -> "Expiring Soon".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        List<Medicine> expiredItems = allMedicines.stream()
                .filter(m -> "Expired".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        model.addAttribute("totalMedicines", allMedicines.size());
        model.addAttribute("lowStockCount", lowStockItems.size());
        model.addAttribute("expiringCount", expiringSoon.size());
        model.addAttribute("expiredCount", expiredItems.size());
        model.addAttribute("lowStockItems", lowStockItems);
        model.addAttribute("expiringSoon", expiringSoon);
        model.addAttribute("expiredItems", expiredItems);

        return "inventory/dashboard";
    }

    // === NEW: Dedicated Alerts Page (for Observer Pattern Demo) ===
    @GetMapping("/alerts")
    public String showInventoryAlerts(Model model) {
        List<Medicine> allMedicines = medicineService.getAllMedicines();

        // Null-safe filtering using your existing status methods
        List<Medicine> lowStock = allMedicines.stream()
                .filter(m -> {
                    String status = m.getInventoryStatus();
                    return "Low Stock".equals(status) || "Out of Stock".equals(status);
                })
                .collect(Collectors.toList());

        List<Medicine> expiringSoon = allMedicines.stream()
                .filter(m -> "Expiring Soon".equals(m.getExpiryStatus()))
                .collect(Collectors.toList());

        model.addAttribute("lowStock", lowStock);
        model.addAttribute("expiringSoon", expiringSoon);

        return "inventory/alerts"; // Must match: templates/inventory/alerts.html
    }
}