package com.axnovaxx.emicalculator.model;

import java.util.ArrayList;
import java.util.List;

public class AmortizationSchedule {
    private List<AmortizationItem> schedule;
    private double totalPrincipal;
    private double totalInterest;
    private double totalPayment;
    private int totalMonths;

    public AmortizationSchedule(double principal, double annualRate, int months, double monthlyEmi) {
        this.schedule = new ArrayList<>();
        this.totalPrincipal = principal;
        this.totalPayment = monthlyEmi * months;
        this.totalInterest = totalPayment - totalPrincipal;
        this.totalMonths = months;
        generateSchedule(principal, annualRate, months, monthlyEmi);
    }

    private void generateSchedule(double principal, double annualRate, int months, double monthlyEmi) {
        double monthlyRate = annualRate / (12 * 100);
        double remainingPrincipal = principal;

        for (int month = 1; month <= months; month++) {
            double interestPayment = remainingPrincipal * monthlyRate;
            double principalPayment = monthlyEmi - interestPayment;
            remainingPrincipal -= principalPayment;

            // Handle rounding errors for last payment
            if (month == months) {
                principalPayment += remainingPrincipal;
                remainingPrincipal = 0;
            }

            AmortizationItem item = new AmortizationItem(
                month,
                monthlyEmi,
                principalPayment,
                interestPayment,
                remainingPrincipal
            );

            schedule.add(item);
        }
    }

    public List<AmortizationItem> getSchedule() {
        return schedule;
    }

    public double getTotalPrincipal() {
        return totalPrincipal;
    }

    public double getTotalInterest() {
        return totalInterest;
    }

    public double getTotalPayment() {
        return totalPayment;
    }

    public int getTotalMonths() {
        return totalMonths;
    }

    // Get yearly summary
    public List<YearlySummary> getYearlySummary() {
        List<YearlySummary> yearlySummaries = new ArrayList<>();
        int currentYear = 1;
        double yearlyPrincipal = 0;
        double yearlyInterest = 0;
        double yearlyPayment = 0;

        for (AmortizationItem item : schedule) {
            yearlyPrincipal += item.getPrincipalPayment();
            yearlyInterest += item.getInterestPayment();
            yearlyPayment += item.getEmiPayment();

            if (item.getMonth() % 12 == 0 || item.getMonth() == totalMonths) {
                yearlySummaries.add(new YearlySummary(
                    currentYear,
                    item.getMonth(),
                    yearlyPayment,
                    yearlyPrincipal,
                    yearlyInterest
                ));
                currentYear++;
                yearlyPrincipal = 0;
                yearlyInterest = 0;
                yearlyPayment = 0;
            }
        }

        return yearlySummaries;
    }

    public static class AmortizationItem {
        private int month;
        private double emiPayment;
        private double principalPayment;
        private double interestPayment;
        private double remainingPrincipal;

        public AmortizationItem(int month, double emiPayment, double principalPayment, 
                              double interestPayment, double remainingPrincipal) {
            this.month = month;
            this.emiPayment = emiPayment;
            this.principalPayment = principalPayment;
            this.interestPayment = interestPayment;
            this.remainingPrincipal = remainingPrincipal;
        }

        // Getters
        public int getMonth() { return month; }
        public double getEmiPayment() { return emiPayment; }
        public double getPrincipalPayment() { return principalPayment; }
        public double getInterestPayment() { return interestPayment; }
        public double getRemainingPrincipal() { return remainingPrincipal; }

        public String getFormattedEmiPayment() { return String.format("%.2f", emiPayment); }
        public String getFormattedPrincipalPayment() { return String.format("%.2f", principalPayment); }
        public String getFormattedInterestPayment() { return String.format("%.2f", interestPayment); }
        public String getFormattedRemainingPrincipal() { return String.format("%.2f", remainingPrincipal); }
    }

    public static class YearlySummary {
        private int year;
        private int endMonth;
        private double totalPayment;
        private double totalPrincipal;
        private double totalInterest;

        public YearlySummary(int year, int endMonth, double totalPayment, 
                           double totalPrincipal, double totalInterest) {
            this.year = year;
            this.endMonth = endMonth;
            this.totalPayment = totalPayment;
            this.totalPrincipal = totalPrincipal;
            this.totalInterest = totalInterest;
        }

        // Getters
        public int getYear() { return year; }
        public int getEndMonth() { return endMonth; }
        public double getTotalPayment() { return totalPayment; }
        public double getTotalPrincipal() { return totalPrincipal; }
        public double getTotalInterest() { return totalInterest; }

        public String getFormattedTotalPayment() { return String.format("%.2f", totalPayment); }
        public String getFormattedTotalPrincipal() { return String.format("%.2f", totalPrincipal); }
        public String getFormattedTotalInterest() { return String.format("%.2f", totalInterest); }
    }
}
