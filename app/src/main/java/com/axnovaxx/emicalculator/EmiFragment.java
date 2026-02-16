package com.axnovaxx.emicalculator;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.axnovaxx.emicalculator.database.EmiCalculation;
import com.axnovaxx.emicalculator.database.AppDatabase;
import java.util.concurrent.Executors;

public class EmiFragment extends Fragment {

    private EditText etAmount, etInterest, etTenure, etFee;
    private RadioGroup toggleGroup;
    private AppDatabase database;

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_emi, container, false);

        // Initialize database
        database = AppDatabase.getInstance(requireContext());

        etAmount = view.findViewById(R.id.etAmount);
        etInterest = view.findViewById(R.id.etInterest);
        etTenure = view.findViewById(R.id.etTenure);
        etFee = view.findViewById(R.id.etFee);
        toggleGroup = view.findViewById(R.id.toggleGroup);

        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        Button btnReset = view.findViewById(R.id.btnReset);

        btnCalculate.setOnClickListener(v -> calculateEMI());

        btnReset.setOnClickListener(v -> {
            etAmount.setText("");
            etInterest.setText("");
            etTenure.setText("");
            etFee.setText("");
        });

        return view;
    }

    // SharedPreferences থেকে সেভ করা কারেন্সি সিম্বল নিয়ে আসার মেথড
    private String getCurrencySymbol() {
        SharedPreferences pref = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        // ডিফল্ট হিসেবে '৳' সেট করা আছে
        return pref.getString("selected_currency", "৳");
    }

    private void calculateEMI() {
        String sAmount = etAmount.getText().toString();
        String sInterest = etInterest.getText().toString();
        String sTenure = etTenure.getText().toString();
        String sFee = etFee.getText().toString();

        if (sAmount.isEmpty() || sInterest.isEmpty() || sTenure.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double p = Double.parseDouble(sAmount);
        double r = Double.parseDouble(sInterest) / (12 * 100);
        double t = Double.parseDouble(sTenure);

        String tenureType = "months";
        if (toggleGroup.getCheckedRadioButtonId() == R.id.btnYear) {
            t = t * 12;
            tenureType = "years";
        }

        double emi = (p * r * Math.pow(1 + r, t)) / (Math.pow(1 + r, t) - 1);
        double totalInterest = (emi * t) - p;
        double feePercent = sFee.isEmpty() ? 0 : Double.parseDouble(sFee);
        double processingFee = (p * feePercent) / 100;
        double totalPayment = (emi * t) + processingFee;

        // Save to database
        saveCalculationToDatabase(p, Double.parseDouble(sInterest), (int)t, feePercent, emi, totalInterest, totalPayment, tenureType);

        // বর্তমান কারেন্সি সিম্বল সংগ্রহ করা
        String symbol = getCurrencySymbol();

        Intent intent = new Intent(getActivity(), ResultActivity.class);

        // এখানে হার্ডকোডেড '৳' এর বদলে symbol ব্যবহার করা হয়েছে
        intent.putExtra("EMI_RESULT", String.format("%s %.2f", symbol, emi));
        intent.putExtra("TOTAL_INTEREST", String.format("%s %.2f", symbol, totalInterest));
        intent.putExtra("PROCESSING_FEE", String.format("%s %.2f", symbol, processingFee));
        intent.putExtra("TOTAL_PAYMENT", String.format("%s %.2f", symbol, totalPayment));

        intent.putExtra("PRINCIPAL_VAL", String.format("%s %.2f", symbol, p));
        intent.putExtra("INTEREST_RATE", sInterest + "%");
        intent.putExtra("TENURE_VAL", (int)Double.parseDouble(sTenure) +
                (toggleGroup.getCheckedRadioButtonId() == R.id.btnYear ? " Years" : " Months"));

        intent.putExtra("PRINCIPAL_RAW", (float) p);
        intent.putExtra("INTEREST_RAW", (float) totalInterest);
        intent.putExtra("FEE_RAW", (float) processingFee);
        intent.putExtra("EMI_RAW", (float) emi);
        intent.putExtra("TOTAL_PAYMENT_RAW", (float) totalPayment);

        startActivity(intent);
    }

    private void saveCalculationToDatabase(double principal, double interestRate, int tenureMonths, 
                                      double processingFee, double monthlyEmi, double totalInterest, 
                                      double totalPayment, String tenureType) {
        EmiCalculation calculation = new EmiCalculation(
            "EMI Calculation - " + System.currentTimeMillis(),
            principal,
            interestRate,
            tenureMonths,
            processingFee,
            monthlyEmi,
            totalInterest,
            totalPayment,
            System.currentTimeMillis(),
            tenureType
        );

        // Also save to history
        com.axnovaxx.emicalculator.database.CalculationHistory history = 
            new com.axnovaxx.emicalculator.database.CalculationHistory(
                principal,
                interestRate,
                tenureMonths,
                monthlyEmi,
                totalInterest,
                totalPayment,
                System.currentTimeMillis(),
                tenureType,
                getCurrencySymbol()
        );

        Executors.newSingleThreadExecutor().execute(() -> {
            database.emiCalculationDao().insert(calculation);
            database.calculationHistoryDao().insert(history);
        });
    }
}