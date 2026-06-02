package com.sliit.pharmacy.observer;

import com.sliit.pharmacy.model.Medicine;

public interface InventoryObserver {
    void update(Medicine medicine);
}