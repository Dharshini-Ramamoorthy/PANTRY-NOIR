package com.pantrynoir.pantry.entity;

public enum ExpiryPreset {
    TODAY(0),
    TWO_DAYS(2),
    FIVE_DAYS(5),
    ONE_WEEK(7);

    private final int daysToAdd;

    ExpiryPreset(int daysToAdd) {
        this.daysToAdd = daysToAdd;
    }

    public int getDaysToAdd() {
        return daysToAdd;
    }
}
