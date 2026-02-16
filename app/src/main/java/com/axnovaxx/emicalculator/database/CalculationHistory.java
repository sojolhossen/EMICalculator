package com.axnovaxx.emicalculator.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "calculation_history")
public class CalculationHistory {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "principal_amount")
    private double principalAmount;

    @ColumnInfo(name = "interest_rate")
    private double interestRate;

    @ColumnInfo(name = "tenure_months")
    private int tenureMonths;

    @ColumnInfo(name = "monthly_emi")
    private double monthlyEmi;

    @ColumnInfo(name = "total_interest")
    private double totalInterest;

    @ColumnInfo(name = "total_payment")
    private double totalPayment;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "tenure_type")
    private String tenureType;

    @ColumnInfo(name = "currency_symbol")
    private String currencySymbol;

    // Constructors
    public CalculationHistory() {}

    public CalculationHistory(double principalAmount, double interestRate, 
                            int tenureMonths, double monthlyEmi, 
                            double totalInterest, double totalPayment, 
                            long createdAt, String tenureType, String currencySymbol) {
        this.principalAmount = principalAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.monthlyEmi = monthlyEmi;
        this.totalInterest = totalInterest;
        this.totalPayment = totalPayment;
        this.createdAt = createdAt;
        this.tenureType = tenureType;
        this.currencySymbol = currencySymbol;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(double principalAmount) { this.principalAmount = principalAmount; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public int getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }

    public double getMonthlyEmi() { return monthlyEmi; }
    public void setMonthlyEmi(double monthlyEmi) { this.monthlyEmi = monthlyEmi; }

    public double getTotalInterest() { return totalInterest; }
    public void setTotalInterest(double totalInterest) { this.totalInterest = totalInterest; }

    public double getTotalPayment() { return totalPayment; }
    public void setTotalPayment(double totalPayment) { this.totalPayment = totalPayment; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getTenureType() { return tenureType; }
    public void setTenureType(String tenureType) { this.tenureType = tenureType; }

    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }

    // Helper method to get formatted tenure display
    public String getFormattedTenure() {
        if ("years".equals(tenureType)) {
            int years = tenureMonths / 12;
            return years + (years == 1 ? " Year" : " Years");
        } else {
            return tenureMonths + (tenureMonths == 1 ? " Month" : " Months");
        }
    }
}
