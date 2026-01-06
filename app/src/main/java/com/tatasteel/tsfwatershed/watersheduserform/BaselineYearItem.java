package com.tatasteel.tsfwatershed.watersheduserform;

public class BaselineYearItem {
    private String displayName; // e.g., "2025-26"
    private int yearId;         // e.g., 1, 2, 3, 4, 5

    public BaselineYearItem(String displayName, int yearId) {
        this.displayName = displayName;
        this.yearId = yearId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getYearId() {
        return yearId;
    }

    @Override
    public String toString() {
        return displayName; // This is shown in the Spinner
    }
}

