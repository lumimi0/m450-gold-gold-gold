package com.bbzbl.M347.service;

import com.bbzbl.M347.model.Case;
import com.bbzbl.M347.model.Item;
import com.bbzbl.M347.model.Inventory;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.repository.CaseRepository;
import com.bbzbl.M347.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class CaseService {

    @Autowired
    private CaseRepository caseRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    private static final Long DEFAULT_USER_ID = 1L;
    private final Random random = new Random();

    public List<Case> getAllCases() {
        return caseRepository.findAll();
    }

    public Case getCaseById(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Case not found with id: " + id));
    }

    public Optional<Case> findCaseById(Long id) {
        return caseRepository.findById(id);
    }

    public Item openCase(Long caseId) {
        Case caseEntity = caseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("Case not found with id: " + caseId));

        // 1. Logischer Pfad - Nullcheck
        if (caseEntity.getItems() == null || caseEntity.getItems().isEmpty()) {
            throw new RuntimeException("No items available in case with id: " + caseId);
        }

        double randomValue = random.nextDouble();
        Rarity targetRarity;

        if (randomValue < 0.6) { // 2. logischer Pfad - Seltenheit Gewöhnlich
            targetRarity = Rarity.GEWÖHNLICH;
        } else if (randomValue < 0.8) { // 3. logischer Pfad - Seltenheit Selten
            targetRarity = Rarity.SELTEN;
        } else if (randomValue < 0.95) { // 4. logischer Pfad - Seltenheit Episch
            targetRarity = Rarity.EPISCH;
        } else { // 5. logischer Pfad - Seltenheit Legendär
            targetRarity = Rarity.LEGENDÄR;
        }

        List<Item> possibleItems = caseEntity.getItems().stream()
                .filter(item -> item.getRarity() == targetRarity)
                .collect(Collectors.toList());

        // 6. logischer Pfad - Keine Items einer Rarity vorhanden
        if (possibleItems.isEmpty()) {
            possibleItems = caseEntity.getItems();
        }

        Item selectedItem = possibleItems.get(random.nextInt(possibleItems.size()));

        // 7. logischer pfad - Items dem Inventar hinzufügen
        if (selectedItem != null) {
            Inventory inventoryEntry = new Inventory();
            inventoryEntry.setUserId(DEFAULT_USER_ID);
            inventoryEntry.setItem(selectedItem);
            inventoryEntry.setObtainedAt(LocalDateTime.now());

            inventoryRepository.save(inventoryEntry);
        }

        return selectedItem;
    }
}

// Exception Klasse für besseres Error Handling
class CaseNotFoundException extends RuntimeException {
    public CaseNotFoundException(String message) {
        super(message);
    }
}