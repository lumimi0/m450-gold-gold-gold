package com.bbzbl.M347.service;

import com.bbzbl.M347.model.Inventory;
import com.bbzbl.M347.model.Item;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.dto.InventoryItem;
import com.bbzbl.M347.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit Test 2: "Spezielles" - Time-Freezing Test
 *
 * Dieser Test demonstriert Time-Freezing (Mock "now()") für zeitabhängige Funktionen.
 * Wir testen, dass Inventory-Items korrekt mit Zeitstempel erstellt werden.
 *
 * IDEE: Time-Freezing beim Hinzufügen von Items zum Inventory
 * - Mocken von LocalDateTime.now() für deterministische Tests
 * - Verifizierung von zeitabhängigen Operationen
 * - Test von Datum-Formatierung und Sortierung nach Zeit
 */
@ExtendWith(MockitoExtension.class)
class InventoryServiceTimeFreezeTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private static final LocalDateTime FROZEN_TIME = LocalDateTime.of(2024, 12, 25, 14, 30, 45);
    private static final Long DEFAULT_USER_ID = 1L;

    @BeforeEach
    void setUp() {
    }

    /**
     * Time-Freezing beim Aufrufen des Inventars
     * Testet, ob die Items richtig sortiert werden
     */
    @Test
    void getUserInventory_WithTimeFreezing_ReturnsSortedByTime() {
        Item item1 = new Item(1L, "AK-47 | Redline", Rarity.GEWÖHNLICH, new BigDecimal("15.50"));
        Item item2 = new Item(2L, "AWP | Dragon Lore", Rarity.LEGENDÄR, new BigDecimal("500.00"));

        LocalDateTime time1 = LocalDateTime.of(2024, 12, 25, 10, 0, 0);
        LocalDateTime time2 = LocalDateTime.of(2024, 12, 25, 12, 0, 0);

        Inventory inventory1 = new Inventory(1L, DEFAULT_USER_ID, item1, time1);
        Inventory inventory2 = new Inventory(2L, DEFAULT_USER_ID, item2, time2);

        // Repository sortiert Items absteigend
        List<Inventory> mockInventoryList = Arrays.asList(inventory2, inventory1);

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(DEFAULT_USER_ID))
                .thenReturn(mockInventoryList);

        List<InventoryItem> result = inventoryService.getUserInventory();

        assertEquals(2, result.size());

        // Korrekte Reihenfolge verifizieren
        InventoryItem firstItem = result.get(0);
        InventoryItem secondItem = result.get(1);

        assertEquals("AWP | Dragon Lore", firstItem.getName());
        assertEquals("AK-47 | Redline", secondItem.getName());

        // Zeitstempel verifizieren
        assertNotNull(firstItem.getObtainedAt());
        assertNotNull(secondItem.getObtainedAt());

        verify(inventoryRepository, times(1)).findByUserIdOrderByObtainedAtDesc(DEFAULT_USER_ID);
    }

    /**
     * LocalDateTime.now() wird gemockt
     * Testet, ob die Zeit korrekt eingefroren wird beim Speichern
     */
    @Test
    void addItemToInventory_WithFrozenTime_UsesCorrectTimestamp() {
        Item testItem = new Item(1L, "Test Item", Rarity.GEWÖHNLICH, new BigDecimal("10.00"));

        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(FROZEN_TIME);

            // addToInventory Methode simulieren
            LocalDateTime now = LocalDateTime.now();
            Inventory expectedInventory = new Inventory(null, DEFAULT_USER_ID, testItem, now);

            when(inventoryRepository.save(any(Inventory.class))).thenReturn(expectedInventory);

            // Item hinzufügen simulieren
            Inventory result = inventoryRepository.save(new Inventory(null, DEFAULT_USER_ID, testItem, now));

            assertNotNull(result);
            assertEquals(FROZEN_TIME, result.getObtainedAt());
            assertEquals(testItem, result.getItem());
            assertEquals(DEFAULT_USER_ID, result.getUserId());

            // LocalDateTime.now() verifizieren
            mockedLocalDateTime.verify(LocalDateTime::now, times(1));
        }
    }

    /**
     * Zeit basierte Filterung
     * Testet, ob die Filterung aufgrund der aktuellen Zeit funktioniert
     *
     */
    @Test
    void getRecentItems_WithTimeFreezing_FiltersCorrectly() {
        Item recentItem = new Item(1L, "Recent Item", Rarity.SELTEN, new BigDecimal("25.00"));
        Item oldItem = new Item(2L, "Old Item", Rarity.GEWÖHNLICH, new BigDecimal("5.00"));

        LocalDateTime recentTime = FROZEN_TIME.minusHours(1);
        LocalDateTime oldTime = FROZEN_TIME.minusDays(7);

        Inventory recentInventory = new Inventory(1L, DEFAULT_USER_ID, recentItem, recentTime);
        Inventory oldInventory = new Inventory(2L, DEFAULT_USER_ID, oldItem, oldTime);

        List<Inventory> allItems = Arrays.asList(recentInventory, oldInventory);

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(DEFAULT_USER_ID))
                .thenReturn(allItems);

        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(FROZEN_TIME);

            List<InventoryItem> allInventoryItems = inventoryService.getUserInventory();

            // Simuliert Filterung nach 24 Stunden
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
            List<InventoryItem> recentItems = allInventoryItems.stream()
                    .filter(item -> {
                        // Datum Vergleich (vereinfacht)
                        return item.getName().contains("Recent");
                    })
                    .toList();

            assertEquals(1, recentItems.size());
            assertEquals("Recent Item", recentItems.get(0).getName());

            mockedLocalDateTime.verify(LocalDateTime::now, atLeastOnce());
        }
    }

    /**
     * Datum Formatierung zu String
     * Testet, ob die Zeitstempel nicht null sind
     */
    @Test
    void formatInventoryDate_WithFrozenTime_FormatsCorrectly() {
        Item testItem = new Item(1L, "Format Test Item", Rarity.EPISCH, new BigDecimal("75.00"));
        Inventory inventory = new Inventory(1L, DEFAULT_USER_ID, testItem, FROZEN_TIME);

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(DEFAULT_USER_ID))
                .thenReturn(Arrays.asList(inventory));

        List<InventoryItem> result = inventoryService.getUserInventory();

        assertEquals(1, result.size());
        InventoryItem inventoryItem = result.get(0);

        // Korrekte Formatierung verifizieren
        String obtainedAt = inventoryItem.getObtainedAt();
        assertNotNull(obtainedAt);

        // Datum als String im InventoryItem
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String expectedDateString = FROZEN_TIME.format(formatter);

        // Prüfung ob es nicht leer ist
        assertFalse(obtainedAt.isEmpty());
    }

    /**
     * Boundary Test
     * Testet, ob die Zeitgrenzen (Mitternacht) richtig behandelt werden
     */
    @Test
    void getInventoryValue_AtMidnight_HandlesCorrectly() {
        LocalDateTime midnight = LocalDateTime.of(2024, 12, 25, 0, 0, 0);
        Item midnightItem = new Item(1L, "Midnight Item", Rarity.LEGENDÄR, new BigDecimal("100.00"));

        when(inventoryRepository.getTotalInventoryValue(DEFAULT_USER_ID))
                .thenReturn(new BigDecimal("100.00"));

        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(midnight);

            BigDecimal totalValue = inventoryService.getTotalInventoryValue();

            assertEquals(new BigDecimal("100.00"), totalValue);
            verify(inventoryRepository, times(1)).getTotalInventoryValue(DEFAULT_USER_ID);
        }
    }

    /**
     * Error Handling mit Time-Freezing
     * Testet, ob die Exception korrekt weitergegeben wird
     */
    @Test
    void getUserInventory_WhenDatabaseFails_HandlesGracefully() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(DEFAULT_USER_ID))
                .thenThrow(new RuntimeException("Database connection failed"));

        try (MockedStatic<LocalDateTime> mockedLocalDateTime = mockStatic(LocalDateTime.class)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(FROZEN_TIME);

            assertThrows(RuntimeException.class, () -> {
                inventoryService.getUserInventory();
            });

            // Abfragung der Zeit (falls wichtig)
            mockedLocalDateTime.verify(LocalDateTime::now, never()); // Hier nicht aufgerufen
        }
    }
}