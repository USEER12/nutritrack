package com.kenza.nutritrack.service;

public class NutritionalAnalysis {
    private String name;
    private Double calories;
    private Double proteins;
    private Double carbohydrates;
    private Double fats;
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getCalories() { return calories; }
    public void setCalories(Double calories) { this.calories = calories; }

    public Double getProteins() { return proteins; }
    public void setProteins(Double proteins) { this.proteins = proteins; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }

    public Double getFats() { return fats; }
    public void setFats(Double fats) { this.fats = fats; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
