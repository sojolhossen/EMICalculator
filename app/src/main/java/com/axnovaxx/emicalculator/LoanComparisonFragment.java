package com.axnovaxx.emicalculator;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.cardview.widget.CardView;
import java.text.DecimalFormat;

public class LoanComparisonFragment extends Fragment {
    
    private EditText etLoan1Amount, etLoan1Rate, etLoan1Tenure;
    private EditText etLoan2Amount, etLoan2Rate, etLoan2Tenure;
    private TextView tvLoan1Emi, tvLoan1Total, tvLoan1Interest;
    private TextView tvLoan2Emi, tvLoan2Total, tvLoan2Interest;
    private CardView cvLoan1, cvLoan2;
    
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
    private String currencySymbol = "৳";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_loan_comparison, container, false);

        initViews(view);
        setupClickListeners(view);

        return view;
    }

    private void initViews(View view) {
        if (view == null) return;
        
        // Loan 1 inputs
        etLoan1Amount = view.findViewById(R.id.etLoan1Amount);
        etLoan1Rate = view.findViewById(R.id.etLoan1Rate);
        etLoan1Tenure = view.findViewById(R.id.etLoan1Tenure);
        
        // Loan 2 inputs
        etLoan2Amount = view.findViewById(R.id.etLoan2Amount);
        etLoan2Rate = view.findViewById(R.id.etLoan2Rate);
        etLoan2Tenure = view.findViewById(R.id.etLoan2Tenure);
        
        // Loan 1 results
        tvLoan1Emi = view.findViewById(R.id.tvLoan1Emi);
        tvLoan1Total = view.findViewById(R.id.tvLoan1Total);
        tvLoan1Interest = view.findViewById(R.id.tvLoan1Interest);
        
        // Loan 2 results
        tvLoan2Emi = view.findViewById(R.id.tvLoan2Emi);
        tvLoan2Total = view.findViewById(R.id.tvLoan2Total);
        tvLoan2Interest = view.findViewById(R.id.tvLoan2Interest);
        
        // Cards
        cvLoan1 = view.findViewById(R.id.cvLoan1);
        cvLoan2 = view.findViewById(R.id.cvLoan2);
    }

    private void setupClickListeners(View view) {
        if (view == null) return;
        
        Button btnCompare = view.findViewById(R.id.btnCompare);
        Button btnReset = view.findViewById(R.id.btnReset);
        
        if (btnCompare != null) {
            btnCompare.setOnClickListener(v -> compareLoans());
        }
        
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                if (etLoan1Amount != null) etLoan1Amount.setText("");
                if (etLoan1Rate != null) etLoan1Rate.setText("");
                if (etLoan1Tenure != null) etLoan1Tenure.setText("");
                if (etLoan2Amount != null) etLoan2Amount.setText("");
                if (etLoan2Rate != null) etLoan2Rate.setText("");
                if (etLoan2Tenure != null) etLoan2Tenure.setText("");
                clearResults();
            });
        }
    }

    private void compareLoans() {
        String sAmount1 = etLoan1Amount.getText().toString();
        String sRate1 = etLoan1Rate.getText().toString();
        String sTenure1 = etLoan1Tenure.getText().toString();
        
        String sAmount2 = etLoan2Amount.getText().toString();
        String sRate2 = etLoan2Rate.getText().toString();
        String sTenure2 = etLoan2Tenure.getText().toString();
        
        if (sAmount1.isEmpty() || sRate1.isEmpty() || sTenure1.isEmpty() ||
            sAmount2.isEmpty() || sRate2.isEmpty() || sTenure2.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields for both loans", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Calculate Loan 1
        double p1 = Double.parseDouble(sAmount1);
        double r1 = Double.parseDouble(sRate1) / (12 * 100);
        int t1 = Integer.parseInt(sTenure1);
        double emi1 = (p1 * r1 * Math.pow(1 + r1, t1)) / (Math.pow(1 + r1, t1) - 1);
        double total1 = emi1 * t1;
        double interest1 = total1 - p1;
        
        // Calculate Loan 2
        double p2 = Double.parseDouble(sAmount2);
        double r2 = Double.parseDouble(sRate2) / (12 * 100);
        int t2 = Integer.parseInt(sTenure2);
        double emi2 = (p2 * r2 * Math.pow(1 + r2, t2)) / (Math.pow(1 + r2, t2) - 1);
        double total2 = emi2 * t2;
        double interest2 = total2 - p2;
        
        // Display results
        displayLoanResults(tvLoan1Emi, tvLoan1Total, tvLoan1Interest, emi1, total1, interest1);
        displayLoanResults(tvLoan2Emi, tvLoan2Total, tvLoan2Interest, emi2, total2, interest2);
        
        // Show comparison
        showComparisonResult(emi1, total1, interest1, emi2, total2, interest2);
    }

    private void displayLoanResults(TextView tvEmi, TextView tvTotal, TextView tvInterest, 
                                double emi, double total, double interest) {
        tvEmi.setText(currencySymbol + " " + currencyFormat.format(emi));
        tvTotal.setText(currencySymbol + " " + currencyFormat.format(total));
        tvInterest.setText(currencySymbol + " " + currencyFormat.format(interest));
    }

    private void showComparisonResult(double emi1, double total1, double interest1,
                                 double emi2, double total2, double interest2) {
        // Create dialog
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_loan_comparison);
        
        // Get dialog views
        TextView tvDialogEmi = dialog.findViewById(R.id.tvDialogEmi);
        TextView tvDialogInterest = dialog.findViewById(R.id.tvDialogInterest);
        TextView tvDialogRecommendation = dialog.findViewById(R.id.tvDialogRecommendation);
        TextView tvDialogDetails = dialog.findViewById(R.id.tvDialogDetails);
        Button btnDialogOk = dialog.findViewById(R.id.btnDialogOk);
        
        // Compare EMI
        String emiText;
        String recommendation;
        String details = "";
        
        if (emi1 < emi2) {
            emiText = "Loan 1 has lower EMI\n" + currencySymbol + " " + currencyFormat.format(emi1) + " vs " + currencySymbol + " " + currencyFormat.format(emi2);
            highlightBetterLoan(cvLoan1, cvLoan2);
            details += "✓ Loan 1 EMI is " + currencySymbol + " " + currencyFormat.format(emi2 - emi1) + " less per month\n";
        } else if (emi2 < emi1) {
            emiText = "Loan 2 has lower EMI\n" + currencySymbol + " " + currencyFormat.format(emi2) + " vs " + currencySymbol + " " + currencyFormat.format(emi1);
            highlightBetterLoan(cvLoan2, cvLoan1);
            details += "✓ Loan 2 EMI is " + currencySymbol + " " + currencyFormat.format(emi1 - emi2) + " less per month\n";
        } else {
            emiText = "Both loans have same EMI\n" + currencySymbol + " " + currencyFormat.format(emi1);
        }
        
        // Compare Total Interest
        double interestDiff = Math.abs(interest1 - interest2);
        String interestText;
        
        if (interest1 < interest2) {
            interestText = "Loan 1 saves " + currencySymbol + " " + currencyFormat.format(interestDiff);
            details += "✓ Loan 1 saves " + currencySymbol + " " + currencyFormat.format(interestDiff) + " in total interest\n";
            if (emi1 >= emi2) {
                highlightBetterLoan(cvLoan1, cvLoan2);
            }
        } else if (interest2 < interest1) {
            interestText = "Loan 2 saves " + currencySymbol + " " + currencyFormat.format(interestDiff);
            details += "✓ Loan 2 saves " + currencySymbol + " " + currencyFormat.format(interestDiff) + " in total interest\n";
            if (emi2 >= emi1) {
                highlightBetterLoan(cvLoan2, cvLoan1);
            }
        } else {
            interestText = "Both have same interest cost";
            details += "✓ Both loans have identical total interest\n";
        }
        
        // Recommendation
        if (emi1 < emi2 && interest1 < interest2) {
            recommendation = "Loan 1 is the Better Choice";
            details += "\n🏆 Loan 1 wins in both lower EMI and total interest!";
        } else if (emi2 < emi1 && interest2 < interest1) {
            recommendation = "Loan 2 is the Better Choice";
            details += "\n🏆 Loan 2 wins in both lower EMI and total interest!";
        } else if (emi1 < emi2) {
            recommendation = "Loan 1 has Lower EMI";
            details += "\n💡 Consider if lower monthly payments matter more than total cost";
        } else if (emi2 < emi1) {
            recommendation = "Loan 2 has Lower EMI";
            details += "\n💡 Consider if lower monthly payments matter more than total cost";
        } else {
            recommendation = "Both Loans are Similar";
            details += "\n💡 Consider other factors like processing fees, prepayment options, etc.";
        }
        
        // Set texts with animation
        if (tvDialogEmi != null) {
            tvDialogEmi.setText("Monthly EMI");
            // Animate EMI values
            animateDialogText(tvDialogEmi, emi1, emi2, "EMI", 800);
        }
        if (tvDialogInterest != null) {
            tvDialogInterest.setText("Interest Savings");
            // Animate interest savings
            animateDialogText(tvDialogInterest, 0, interestDiff, "Interest", 1000);
        }
        if (tvDialogRecommendation != null) tvDialogRecommendation.setText(recommendation);
        if (tvDialogDetails != null) tvDialogDetails.setText(details);
        
        // Set OK button click listener
        if (btnDialogOk != null) {
            btnDialogOk.setOnClickListener(v -> dialog.dismiss());
        }
        
        // Show dialog
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        dialog.show();
    }

    private void highlightBetterLoan(CardView betterLoan, CardView otherLoan) {
        betterLoan.setCardBackgroundColor(getResources().getColor(R.color.recommendation_card_bg, requireContext().getTheme()));
        otherLoan.setCardBackgroundColor(getResources().getColor(R.color.settings_card_background, requireContext().getTheme()));
    }

    private void animateDialogText(TextView textView, double value1, double value2, String type, long duration) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            double currentValue1 = value1 * fraction;
            double currentValue2 = value2 * fraction;

            String text;
            if (type.equals("EMI")) {
                if (value1 < value2) {
                    text = "Loan 1 has lower EMI\n" + currencySymbol + " " + currencyFormat.format(currentValue1) +
                           " vs " + currencySymbol + " " + currencyFormat.format(currentValue2);
                } else if (value2 < value1) {
                    text = "Loan 2 has lower EMI\n" + currencySymbol + " " + currencyFormat.format(currentValue2) +
                           " vs " + currencySymbol + " " + currencyFormat.format(currentValue1);
                } else {
                    text = "Both loans have same EMI\n" + currencySymbol + " " + currencyFormat.format(currentValue1);
                }
            } else {
                text = "Saves " + currencySymbol + " " + currencyFormat.format(currentValue2);
            }
            textView.setText(text);
        });
        animator.start();
    }

    private void clearResults() {
        if (tvLoan1Emi != null) tvLoan1Emi.setText("৳ 0.00");
        if (tvLoan1Total != null) tvLoan1Total.setText("৳ 0.00");
        if (tvLoan1Interest != null) tvLoan1Interest.setText("৳ 0.00");
        if (tvLoan2Emi != null) tvLoan2Emi.setText("৳ 0.00");
        if (tvLoan2Total != null) tvLoan2Total.setText("৳ 0.00");
        if (tvLoan2Interest != null) tvLoan2Interest.setText("৳ 0.00");
        int cardBackgroundColor = getResources().getColor(R.color.settings_card_background, requireContext().getTheme());
        if (cvLoan1 != null) cvLoan1.setCardBackgroundColor(cardBackgroundColor);
        if (cvLoan2 != null) cvLoan2.setCardBackgroundColor(cardBackgroundColor);
    }
}
