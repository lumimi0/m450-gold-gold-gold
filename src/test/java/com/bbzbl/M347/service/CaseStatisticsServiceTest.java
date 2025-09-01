package com.bbzbl.M347.service;

import com.bbzbl.M347.dto.CaseStatistics;
import com.bbzbl.M347.dto.RarityDistribution;
import com.bbzbl.M347.model.Inventory;
import com.bbzbl.M347.model.Item;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Ziel: Service Klasse, die Case Statistiken berechnet:
 * - Gesamtzahl der geöffneten Cases
 * - Seltenheitsgrad Verteilung
 * - Durchschnittlicher Wert pro Opening
 * - Glückssträhnen
 * - Kosten-Wert-Vergleich
 */
@ExtendWith(MockitoExtension.class)
class CaseStatisticsServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    // Service wird erst später implementiert
    @InjectMocks
    private CaseStatisticsService caseStatisticsService;

    private static final Long TEST_USER_ID = 1L;
    private static final BigDecimal CASE_COST = new BigDecimal("2.50");

    private List<Inventory> testInventory;

    @BeforeEach
    void setUp() {
        Item commonItem1 = new Item(1L, "AK-47 | Redline", Rarity.GEWÖHNLICH, new BigDecimal("15.50"));
        Item commonItem2 = new Item(2L, "M4A4 | Howl", Rarity.GEWÖHNLICH, new BigDecimal("8.75"));
        Item rareItem = new Item(3L, "AWP | Lightning Strike", Rarity.SELTEN, new BigDecimal("25.00"));
        Item epicItem = new Item(4L, "AK-47 | Fire Serpent", Rarity.EPISCH, new BigDecimal("150.00"));
        Item legendaryItem = new Item(5L, "Karambit | Doppler", Rarity.LEGENDÄR, new BigDecimal("500.00"));

        LocalDateTime baseTime = LocalDateTime.of(2024, 12, 1, 10, 0, 0);

        testInventory = Arrays.asList(
                new Inventory(1L, TEST_USER_ID, commonItem1, baseTime),
                new Inventory(2L, TEST_USER_ID, rareItem, baseTime.plusMinutes(5)),
                new Inventory(3L, TEST_USER_ID, epicItem, baseTime.plusMinutes(10)),
                new Inventory(4L, TEST_USER_ID, legendaryItem, baseTime.plusMinutes(15)),
                new Inventory(5L, TEST_USER_ID, commonItem2, baseTime.plusMinutes(20))
        );
    }

    // Statistiken berechnen
    @Test
    void calculateUserStatistics_ValidUser_ReturnsCompleteStatistics() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(testInventory);

        CaseStatistics result = caseStatisticsService.calculateUserStatistics(TEST_USER_ID);

        assertNotNull(result, "CaseStatistics sollte nicht null sein");
        assertEquals(5, result.getTotalCasesOpened(), "5 Cases wurden geöffnet");
        assertEquals(new BigDecimal("139.85"), result.getAverageItemValue(), "Durchschnittswert sollte stimmen");
        assertNotNull(result.getRarityDistribution(), "RarityDistribution sollte gesetzt sein");
        assertTrue(result.getTotalItemsValue().compareTo(BigDecimal.ZERO) > 0, "Gesamtwert sollte > 0 sein");

        verify(inventoryRepository, times(1)).findByUserIdOrderByObtainedAtDesc(TEST_USER_ID);
    }

    // Seltenheits Verteilung berechnen
    @Test
    void calculateRarityDistribution_WithMixedItems_ReturnsCorrectDistribution() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(testInventory);

        RarityDistribution result = caseStatisticsService.calculateRarityDistribution(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(2, result.getCommonCount(), "2 gewöhnliche Items");
        assertEquals(1, result.getRareCount(), "1 seltenes Item");
        assertEquals(1, result.getEpicCount(), "1 episches Item");
        assertEquals(1, result.getLegendaryCount(), "1 legendäres Item");

        // Prozentuale Verteilung
        assertEquals(40.0, result.getCommonPercentage(), 0.1, "40% gewöhnlich");
        assertEquals(20.0, result.getRarePercentage(), 0.1, "20% selten");
        assertEquals(20.0, result.getEpicPercentage(), 0.1, "20% episch");
        assertEquals(20.0, result.getLegendaryPercentage(), 0.1, "20% legendär");
    }

    // Glückssträhne
    @Test
    void calculateLongestLuckyStreak_WithConsecutiveRareItems_ReturnsCorrectStreak() {
        // Inventar mit mehreren seltenten Items
        Item epic1 = new Item(1L, "Epic 1", Rarity.EPISCH, new BigDecimal("100.00"));
        Item legendary1 = new Item(2L, "Legendary 1", Rarity.LEGENDÄR, new BigDecimal("200.00"));
        Item epic2 = new Item(3L, "Epic 2", Rarity.EPISCH, new BigDecimal("150.00"));
        Item common = new Item(4L, "Common", Rarity.GEWÖHNLICH, new BigDecimal("5.00"));

        LocalDateTime baseTime = LocalDateTime.of(2024, 12, 1, 10, 0, 0);
        List<Inventory> streakInventory = Arrays.asList(
                new Inventory(1L, TEST_USER_ID, epic1, baseTime),
                new Inventory(2L, TEST_USER_ID, legendary1, baseTime.plusMinutes(5)),
                new Inventory(3L, TEST_USER_ID, epic2, baseTime.plusMinutes(10)),
                new Inventory(4L, TEST_USER_ID, common, baseTime.plusMinutes(15))
        );

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(streakInventory);

        int longestStreak = caseStatisticsService.calculateLongestLuckyStreak(TEST_USER_ID);

        assertEquals(3, longestStreak, "Längste Glückssträhne sollte 3 sein (Epic+Legendary+Epic)");
    }

    // Return on Investment
    @Test
    void calculateROI_WithProfitableItems_ReturnsPositiveROI() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(testInventory);

        BigDecimal roi = caseStatisticsService.calculateROI(TEST_USER_ID, CASE_COST);

        assertNotNull(roi);
        assertTrue(roi.compareTo(BigDecimal.ZERO) > 0, "ROI sollte positiv sein");
        // Erwarteter ROI: (Gesamtwert Items - Gesamtkosten Cases) / Gesamtkosten Cases * 100
        // (699.25 - 12.50) / 12.50 * 100 = 5494%
        assertEquals(new BigDecimal("5494.0"), roi, "ROI sollte 5494% sein");
    }

    // Negativ-Tests
    // Leeres Inventar
    @Test
    void calculateUserStatistics_EmptyInventory_ReturnsZeroStatistics() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(Collections.emptyList());

        CaseStatistics result = caseStatisticsService.calculateUserStatistics(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(0, result.getTotalCasesOpened());
        assertEquals(BigDecimal.ZERO, result.getAverageItemValue());
        assertEquals(BigDecimal.ZERO, result.getTotalItemsValue());
        assertNotNull(result.getRarityDistribution());
    }

    // Ungültiger User
    @Test
    void calculateUserStatistics_InvalidUser_ThrowsException() {
        Long invalidUserId = -1L;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> caseStatisticsService.calculateUserStatistics(invalidUserId));

        assertEquals("User ID must be positive", exception.getMessage());
        verify(inventoryRepository, never()).findByUserIdOrderByObtainedAtDesc(anyLong());
    }

    // Null User ID
    @Test
    void calculateUserStatistics_NullUserId_ThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> caseStatisticsService.calculateUserStatistics(null));

        assertEquals("User ID cannot be null", exception.getMessage());
    }

    // DB Fehler
    @Test
    void calculateUserStatistics_DatabaseError_ThrowsException() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> caseStatisticsService.calculateUserStatistics(TEST_USER_ID));

        assertTrue(exception.getMessage().contains("Database connection failed"));
    }

    // Boundary-Value-Tests
    // Nur ein Item
    @Test
    void calculateUserStatistics_SingleItem_ReturnsCorrectStatistics() {
        List<Inventory> singleItemInventory = Arrays.asList(testInventory.get(0));
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(singleItemInventory);

        CaseStatistics result = caseStatisticsService.calculateUserStatistics(TEST_USER_ID);

        assertEquals(1, result.getTotalCasesOpened());
        assertEquals(new BigDecimal("15.50"), result.getAverageItemValue());
        assertEquals(0, caseStatisticsService.calculateLongestLuckyStreak(TEST_USER_ID));
    }

    // Nur gewöhnliche Items
    @Test
    void calculateLongestLuckyStreak_OnlyCommonItems_ReturnsZero() {
        Item common1 = new Item(1L, "Common 1", Rarity.GEWÖHNLICH, new BigDecimal("5.00"));
        Item common2 = new Item(2L, "Common 2", Rarity.GEWÖHNLICH, new BigDecimal("7.50"));

        LocalDateTime baseTime = LocalDateTime.of(2024, 12, 1, 10, 0, 0);
        List<Inventory> commonOnlyInventory = Arrays.asList(
                new Inventory(1L, TEST_USER_ID, common1, baseTime),
                new Inventory(2L, TEST_USER_ID, common2, baseTime.plusMinutes(5))
        );

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(commonOnlyInventory);

        int streak = caseStatisticsService.calculateLongestLuckyStreak(TEST_USER_ID);

        assertEquals(0, streak, "Keine Glückssträhne bei nur gewöhnlichen Items");
    }

    // ROI Verlust
    @Test
    void calculateROI_WithLowValueItems_ReturnsNegativeROI() {
        Item lowValue1 = new Item(1L, "Low Value 1", Rarity.GEWÖHNLICH, new BigDecimal("0.50"));
        Item lowValue2 = new Item(2L, "Low Value 2", Rarity.GEWÖHNLICH, new BigDecimal("0.75"));

        LocalDateTime baseTime = LocalDateTime.of(2024, 12, 1, 10, 0, 0);
        List<Inventory> lowValueInventory = Arrays.asList(
                new Inventory(1L, TEST_USER_ID, lowValue1, baseTime),
                new Inventory(2L, TEST_USER_ID, lowValue2, baseTime.plusMinutes(5))
        );

        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(lowValueInventory);

        BigDecimal roi = caseStatisticsService.calculateROI(TEST_USER_ID, CASE_COST);

        assertTrue(roi.compareTo(BigDecimal.ZERO) < 0, "ROI sollte negativ sein bei Verlust");
        // Erwarteter ROI: (1.25 - 5.00) / 5.00 * 100 = -75%
        assertEquals(new BigDecimal("-75.0"), roi);
    }

    // Zero Cost Cases (Edge Case)
    @Test
    void calculateROI_ZeroCostCases_ThrowsException() {
        when(inventoryRepository.findByUserIdOrderByObtainedAtDesc(TEST_USER_ID))
                .thenReturn(testInventory);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> caseStatisticsService.calculateROI(TEST_USER_ID, BigDecimal.ZERO));

        assertEquals("Case cost must be greater than zero", exception.getMessage());
    }
}