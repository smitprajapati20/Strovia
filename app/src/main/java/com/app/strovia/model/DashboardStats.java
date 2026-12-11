package com.app.strovia.model;

/** The numbers on the dashboard cards. Matches the Firestore doc users/{uid}/stats/summary */
public class DashboardStats {

    private int totalProducts;
    private int lowStockCount;
    private int outOfStockCount;
    private int categoryCount;
    private double inventoryValue;

    // Firestore needs an EMPTY constructor. All values start at 0.
    public DashboardStats() {
    }

    public int getTotalProducts() { return totalProducts; }
    public void setTotalProducts(int totalProducts) { this.totalProducts = totalProducts; }

    public int getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(int lowStockCount) { this.lowStockCount = lowStockCount; }

    public int getOutOfStockCount() { return outOfStockCount; }
    public void setOutOfStockCount(int outOfStockCount) { this.outOfStockCount = outOfStockCount; }

    public int getCategoryCount() { return categoryCount; }
    public void setCategoryCount(int categoryCount) { this.categoryCount = categoryCount; }

    public double getInventoryValue() { return inventoryValue; }
    public void setInventoryValue(double inventoryValue) { this.inventoryValue = inventoryValue; }
}