package com.kenza.nutritrack.service;

public class DailyStats {
    private Double totalCalories;
    private Double totalProteins;
    private Double totalCarbs;
    private Double totalFats;
    private Integer mealCount;

    public Double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(Double totalCalories) { this.totalCalories = totalCalories; }

    public Double getTotalProteins() { return totalProteins; }
    public void setTotalProteins(Double totalProteins) { this.totalProteins = totalProteins; }

    public Double getTotalCarbs() { return totalCarbs; }
    public void setTotalCarbs(Double totalCarbs) { this.totalCarbs = totalCarbs; }

    public Double getTotalFats() { return totalFats; }
    public void setTotalFats(Double totalFats) { this.totalFats = totalFats; }

    public Integer getMealCount() { return mealCount; }
    public void setMealCount(Integer mealCount) { this.mealCount = mealCount; }
}
