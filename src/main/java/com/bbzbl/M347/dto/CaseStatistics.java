package com.bbzbl.M347.dto;

import java.math.BigDecimal;

public class CaseStatistics {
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

    public int getTotalCasesOpened() {
        return totalCasesOpened;
    }

    public BigDecimal getAverageItemValue() {
        return averageItemValue;
    }

    public BigDecimal getTotalItemsValue() {
        return totalItemsValue;
    }

    public RarityDistribution getRarityDistribution() {
        return rarityDistribution;
    }

    public int getLongestLuckyStreak() {
        return longestLuckyStreak;
    }

    public void setTotalCasesOpened(int totalCasesOpened) {
        this.totalCasesOpened = totalCasesOpened;
    }

    public void setAverageItemValue(BigDecimal averageItemValue) {
        this.averageItemValue = averageItemValue;
    }

    public void setTotalItemsValue(BigDecimal totalItemsValue) {
        this.totalItemsValue = totalItemsValue;
    }

    public void setRarityDistribution(RarityDistribution rarityDistribution) {
        this.rarityDistribution = rarityDistribution;
    }

    public void setLongestLuckyStreak(int longestLuckyStreak) {
        this.longestLuckyStreak = longestLuckyStreak;
    }

    @Override
    public String toString() {
        return "CaseStatistics{" +
                "totalCasesOpened=" + totalCasesOpened +
                ", averageItemValue=" + averageItemValue +
                ", totalItemsValue=" + totalItemsValue +
                ", rarityDistribution=" + rarityDistribution +
                ", longestLuckyStreak=" + longestLuckyStreak +
                '}';
    }
}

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

    public int getCommonCount() {
        return commonCount;
    }

    public void setCommonCount(int commonCount) {
        this.commonCount = commonCount;
    }

    public int getRareCount() {
        return rareCount;
    }

    public void setRareCount(int rareCount) {
        this.rareCount = rareCount;
    }

    public int getEpicCount() {
        return epicCount;
    }

    public void setEpicCount(int epicCount) {
        this.epicCount = epicCount;
    }

    public int getLegendaryCount() {
        return legendaryCount;
    }

    public void setLegendaryCount(int legendaryCount) {
        this.legendaryCount = legendaryCount;
    }

    public double getCommonPercentage() {
        return commonPercentage;
    }

    public void setCommonPercentage(double commonPercentage) {
        this.commonPercentage = commonPercentage;
    }

    public double getRarePercentage() {
        return rarePercentage;
    }

    public void setRarePercentage(double rarePercentage) {
        this.rarePercentage = rarePercentage;
    }

    public double getEpicPercentage() {
        return epicPercentage;
    }

    public void setEpicPercentage(double epicPercentage) {
        this.epicPercentage = epicPercentage;
    }

    public double getLegendaryPercentage() {
        return legendaryPercentage;
    }

    public void setLegendaryPercentage(double legendaryPercentage) {
        this.legendaryPercentage = legendaryPercentage;
    }

    @Override
    public String toString() {
        return "RarityDistribution{" +
                "commonCount=" + commonCount +
                ", rareCount=" + rareCount +
                ", epicCount=" + epicCount +
                ", legendaryCount=" + legendaryCount +
                ", commonPercentage=" + commonPercentage +
                ", rarePercentage=" + rarePercentage +
                ", epicPercentage=" + epicPercentage +
                ", legendaryPercentage=" + legendaryPercentage +
                '}';
    }
}