package com.bbzbl.M347.service;

import com.bbzbl.M347.dto.CaseStatistics;
import com.bbzbl.M347.dto.RarityDistribution;
import com.bbzbl.M347.model.Inventory;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Implemenation CaseStatisticsService nach TDD
 */
@Service
public class CaseStatisticsService {

    @Autowired
    private InventoryRepository inventoryRepository;

    // Berechnung von Statistiken
    public CaseStatistics calculateUserStatistics(Long userId) {
        // Validierung User ID
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }

        List<Inventory> inventory = inventoryRepository.findByUserIdOrderByObtainedAtDesc(userId);

        // Leeres Inventar
        if (inventory.isEmpty()) {
            return new CaseStatistics(
                0,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new RarityDistribution(0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0),
                0
            );
        }

        int totalCases = inventory.size();
        BigDecimal totalValue = BigDecimal.ZERO;

        // Gesamtwert berechnen
        for (Inventory item : inventory) {
            totalValue = totalValue.add(item.getItem().getValue());
        }

        // ABSICHTLICHER FEHLER: Division durch 0 möglich wenn totalCases = 0
        // Aber wir haben bereits oben geprüft dass inventory nicht leer ist
        BigDecimal averageValue = totalValue.divide(
            BigDecimal.valueOf(totalCases),
            2,
            RoundingMode.HALF_UP
        );

        RarityDistribution rarityDist = calculateRarityDistribution(userId);
        int longestStreak = calculateLongestLuckyStreak(userId);

        return new CaseStatistics(
            totalCases,
            averageValue,
            totalValue,
            rarityDist,
            longestStreak
        );
    }

    // Rarity Distribution
    public RarityDistribution calculateRarityDistribution(Long userId) {
        List<Inventory> inventory = inventoryRepository.findByUserIdOrderByObtainedAtDesc(userId);

        int commonCount = 0;
        int rareCount = 0;
        int epicCount = 0;
        int legendaryCount = 0;

        // Items nach Seltenheit zählen
        for (Inventory item : inventory) {
            switch (item.getItem().getRarity()) {
                case GEWÖHNLICH:
                    commonCount++;
                    break;
                case SELTEN:
                    rareCount++;
                    break;
                case EPISCH:
                    epicCount++;
                    break;
                case LEGENDÄR:
                    legendaryCount++;
                    break;
            }
        }

        int total = inventory.size();

        double commonPercentage = total > 0 ? (commonCount * 100.0) / total : 0.0;
        double rarePercentage = total > 0 ? (rareCount * 100.0) / total : 0.0;
        double epicPercentage = total > 0 ? (epicCount * 100.0) / total : 0.0;
        double legendaryPercentage = total > 0 ? (legendaryCount * 100.0) / total : 0.0;

        return new RarityDistribution(
            commonCount,
            rareCount,
            epicCount,
            legendaryCount,
            commonPercentage,
            rarePercentage,
            epicPercentage,
            legendaryPercentage
        );
    }

    /**
     * Glückssträhne (Episch/Legendär)
     */
    public int calculateLongestLuckyStreak(Long userId) {
        List<Inventory> inventory = inventoryRepository.findByUserIdOrderByObtainedAtDesc(userId);

        int longestStreak = 0;
        int currentStreak = 0;

        for (int i = inventory.size() - 1; i >= 0; i--) {
            Inventory item = inventory.get(i);

            // Seltenheitscheck
            if (item.getItem().getRarity() == Rarity.EPISCH ||
                item.getItem().getRarity() == Rarity.LEGENDÄR) {
                currentStreak++;

                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak;
                }
            } else {
                currentStreak = 0;
            }
        }

        return longestStreak;
    }

    /**
     * ROI Berechnung (in Prozent)
     *
     * ABSICHTLICHER FEHLER: Falsche ROI-Formel für Demo-Zwecke
     * Korrekt wäre: ((Gesamtwert - Gesamtkosten) / Gesamtkosten) * 100
     * Fehler: Wir verwenden falsche Multiplikation
     */
    public BigDecimal calculateROI(Long userId, BigDecimal caseCost) {
        if (caseCost == null || caseCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Case cost must be greater than zero");
        }

        List<Inventory> inventory = inventoryRepository.findByUserIdOrderByObtainedAtDesc(userId);

        if (inventory.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalItemValue = BigDecimal.ZERO;
        for (Inventory item : inventory) {
            totalItemValue = totalItemValue.add(item.getItem().getValue());
        }

        BigDecimal totalCaseCost = caseCost.multiply(BigDecimal.valueOf(inventory.size()));

        // ABSICHTLICHER FEHLER: Falsche ROI-Berechnung
        // Korrekt: ((totalItemValue - totalCaseCost) / totalCaseCost) * 100
        // Fehler: Wir vergessen die Klammern und verwenden falsche Reihenfolge
        BigDecimal roi = totalItemValue.subtract(totalCaseCost)
            .divide(totalCaseCost, 2, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(1000)); // FEHLER: 1000 statt 100!

        return roi;
    }
}

// DTO Klassen die für die Tests benötigt werden:

/**
 * DTO für Case Statistiken
 */
class CaseStatistics {
    private int totalCasesOpened;
    private BigDecimal averageItemValue;
    private BigDecimal totalItemsValue;
    private RarityDistribution rarityDistribution;
    private int longestLuckyStreak;

    public CaseStatistics(int totalCasesOpened, BigDecimal averageItemValue,
                         BigDecimal totalItemsValue, RarityDistribution rarityDistribution,
                         int longestLuckyStreak) {
        this.totalCasesOpened = totalCasesOpened;
        this.averageItemValue = averageItemValue;
        this.totalItemsValue = totalItemsValue;
        this.rarityDistribution = rarityDistribution;
        this.longestLuckyStreak = longestLuckyStreak;
    }

    // Getters
    public int getTotalCasesOpened() { return totalCasesOpened; }
    public BigDecimal getAverageItemValue() { return averageItemValue; }
    public BigDecimal getTotalItemsValue() { return totalItemsValue; }
    public RarityDistribution getRarityDistribution() { return rarityDistribution; }
    public int getLongestLuckyStreak() { return longestLuckyStreak; }
}

/**
 * DTO für Seltenheitsgrad-Verteilung
 */
class RarityDistribution {
    private int commonCount;
    private int rareCount;
    private int epicCount;
    private int legendaryCount;
    private double commonPercentage;
    private double rarePercentage;
    private double epicPercentage;
    private double legendaryPercentage;

    public RarityDistribution(int commonCount, int rareCount, int epicCount, int legendaryCount,
                             double commonPercentage, double rarePercentage,
                             double epicPercentage, double legendaryPercentage) {
        this.commonCount = commonCount;
        this.rareCount = rareCount;
        this.epicCount = epicCount;
        this.legendaryCount = legendaryCount;
        this.commonPercentage = commonPercentage;
        this.rarePercentage = rarePercentage;
        this.epicPercentage = epicPercentage;
        this.legendaryPercentage = legendaryPercentage;
    }

    // Getters
    public int getCommonCount() { return commonCount; }
    public int getRareCount() { return rareCount; }
    public int getEpicCount() { return epicCount; }
    public int getLegendaryCount() { return legendaryCount; }
    public double getCommonPercentage() { return commonPercentage; }
    public double getRarePercentage() { return rarePercentage; }
    public double getEpicPercentage() { return epicPercentage; }
    public double getLegendaryPercentage() { return legendaryPercentage; }
}