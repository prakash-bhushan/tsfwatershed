package com.tatasteel.tsfwatershed.Model;

public class CropDetail {
    private int id;   // <-- add this
    private int seasonId, categoryId, cropId;
    private double area, production, productivity, marketRate, totalIncome, cost, netIncome;

    // ID getter & setter
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    // Setters
    public void setSeasonId(int seasonId) { this.seasonId = seasonId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setCropId(int cropId) { this.cropId = cropId; }
    public void setArea(double area) { this.area = area; }
    public void setProduction(double production) { this.production = production; }
    public void setProductivity(double productivity) { this.productivity = productivity; }
    public void setMarketRate(double marketRate) { this.marketRate = marketRate; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }
    public void setCost(double cost) { this.cost = cost; }
    public void setNetIncome(double netIncome) { this.netIncome = netIncome; }

    // Getters
    public int getSeasonId() { return seasonId; }
    public int getCategoryId() { return categoryId; }
    public int getCropId() { return cropId; }
    public double getArea() { return area; }
    public double getProduction() { return production; }
    public double getProductivity() { return productivity; }
    public double getMarketRate() { return marketRate; }
    public double getTotalIncome() { return totalIncome; }
    public double getCost() { return cost; }
    public double getNetIncome() { return netIncome; }
}
