// src/main/java/com/sliit/pharmacy/observer/InventoryObserver.java
package com.sliit.pharmacy.observer;

import com.sliit.pharmacy.model.Medicine;

public interface InventoryObserver {
    void update(Medicine medicine);
}