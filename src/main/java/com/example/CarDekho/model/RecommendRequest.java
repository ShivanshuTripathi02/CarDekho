package com.example.CarDekho.model;


public class RecommendRequest {

    private double budgetMin;
    private double budgetMax;
    private String useCase;       // city | family | highway | offroad | eco_conscious
    private String fuelPreference; // Petrol | Diesel | Electric | Hybrid | CNG | any
    private int minSeats;
    private boolean needsSunroof;
    private boolean needsAutomatic;
    private int minSafetyRating;  // 0-5

    public double getBudgetMin() { return budgetMin; }
    public void setBudgetMin(double budgetMin) { this.budgetMin = budgetMin; }

    public double getBudgetMax() { return budgetMax; }
    public void setBudgetMax(double budgetMax) { this.budgetMax = budgetMax; }

    public String getUseCase() { return useCase; }
    public void setUseCase(String useCase) { this.useCase = useCase; }

    public String getFuelPreference() { return fuelPreference; }
    public void setFuelPreference(String fuelPreference) { this.fuelPreference = fuelPreference; }

    public int getMinSeats() { return minSeats; }
    public void setMinSeats(int minSeats) { this.minSeats = minSeats; }

    public boolean isNeedsSunroof() { return needsSunroof; }
    public void setNeedsSunroof(boolean needsSunroof) { this.needsSunroof = needsSunroof; }

    public boolean isNeedsAutomatic() { return needsAutomatic; }
    public void setNeedsAutomatic(boolean needsAutomatic) { this.needsAutomatic = needsAutomatic; }

    public int getMinSafetyRating() { return minSafetyRating; }
    public void setMinSafetyRating(int minSafetyRating) { this.minSafetyRating = minSafetyRating; }
}