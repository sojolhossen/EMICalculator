package com.axnovaxx.emicalculator.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "amount_calculations")
public class AmountCalculation {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "custom_name")
    private String customName;

    @ColumnInfo(name = "amount")
    private long amount;

    @ColumnInfo(name = "country")
    private String country;

    @ColumnInfo(name = "words_result")
    private String wordsResult;

    @ColumnInfo(name = "currency_format")
    private String currencyFormat; // "international" or "bangladeshi"

    @ColumnInfo(name = "created_at")
    private long createdAt;

    // Constructors
    public AmountCalculation() {}

    public AmountCalculation(String customName, long amount, String country, 
                          String wordsResult, String currencyFormat, long createdAt) {
        this.customName = customName;
        this.amount = amount;
        this.country = country;
        this.wordsResult = wordsResult;
        this.currencyFormat = currencyFormat;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getWordsResult() { return wordsResult; }
    public void setWordsResult(String wordsResult) { this.wordsResult = wordsResult; }

    public String getCurrencyFormat() { return currencyFormat; }
    public void setCurrencyFormat(String currencyFormat) { this.currencyFormat = currencyFormat; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    // Helper method to get formatted amount display
    public String getFormattedAmount() {
        if ("bangladeshi".equals(currencyFormat)) {
            return formatBangladeshiAmount(amount);
        } else {
            return formatInternationalAmount(amount);
        }
    }

    private String formatBangladeshiAmount(long amount) {
        if (amount >= 10000000) { // Crore
            return String.format("%.2f Cr", amount / 10000000.0);
        } else if (amount >= 100000) { // Lakh
            return String.format("%.2f L", amount / 100000.0);
        } else {
            return String.format("%,d", amount);
        }
    }

    private String formatInternationalAmount(long amount) {
        if (amount >= 1000000000) { // Billion
            return String.format("%.2f B", amount / 1000000000.0);
        } else if (amount >= 1000000) { // Million
            return String.format("%.2f M", amount / 1000000.0);
        } else {
            return String.format("%,d", amount);
        }
    }
}
