package com.axnovaxx.emicalculator.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "emi_calculations")
public class EmiCalculation {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "custom_name")
    private String customName;

    @ColumnInfo(name = "principal_amount")
    private double principalAmount;

    @ColumnInfo(name = "interest_rate")
    private double interestRate;

    @ColumnInfo(name = "tenure_months")
    private int tenureMonths;

    @ColumnInfo(name = "processing_fee")
    private double processingFee;

    @ColumnInfo(name = "monthly_emi")
    private double monthlyEmi;

    @ColumnInfo(name = "total_interest")
    private double totalInterest;

    @ColumnInfo(name = "total_payment")
    private double totalPayment;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "tenure_type")
    private String tenureType; // "years" or "months"

    // Constructors
    public EmiCalculation() {}

    public EmiCalculation(String customName, double principalAmount, double interestRate, 
                        int tenureMonths, double processingFee, double monthlyEmi, 
                        double totalInterest, double totalPayment, long createdAt, String tenureType) {
        this.customName = customName;
        this.principalAmount = principalAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.processingFee = processingFee;
        this.monthlyEmi = monthlyEmi;
        this.totalInterest = totalInterest;
        this.totalPayment = totalPayment;
        this.createdAt = createdAt;
        this.tenureType = tenureType;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }

    public double getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(double principalAmount) { this.principalAmount = principalAmount; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public int getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }

    public double getProcessingFee() { return processingFee; }
    public void setProcessingFee(double processingFee) { this.processingFee = processingFee; }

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

    // Helper method to get formatted tenure display
    public String getFormattedTenure() {
        if ("years".equals(tenureType)) {
            return (tenureMonths / 12) + " Years";
        } else {
            return tenureMonths + " Months";
        }
    }
}
