package com.axnovaxx.emicalculator;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ১. স্ট্যাটাস বার এবং নেভিগেশন বার ফিক্স করার আধুনিক কোড
        Window window = getWindow();
        // স্ট্যাটাস বার সাদা রাখা এবং আইকন ডার্ক করা
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        window.setStatusBarColor(Color.WHITE);

        // নিচের নেভিগেশন বার ফিক্স করা (সাদা বাটন সমস্যা দূর করতে)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // এটি নেভিগেশন বারের আইকনকে ডার্ক করবে যেন সাদা ব্যাকগ্রাউন্ডে দেখা যায়
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            window.setNavigationBarColor(Color.WHITE);
        }

        setContentView(R.layout.activity_result);

        // Animate content cards with staggered entrance
        animateContentCards();

        // ২. সব ভিউ আইডি দিয়ে খুঁজে বের করা
        TextView tvEmi = findViewById(R.id.tvEmiResult);
        TextView tvPrincipal = findViewById(R.id.tvPrincipalRes);
        TextView tvIntRate = findViewById(R.id.tvInterestRes);
        TextView tvTenure = findViewById(R.id.tvTenureRes);
        TextView tvTotalInt = findViewById(R.id.tvTotalInt);
        TextView tvFee = findViewById(R.id.tvFeeResult);
        TextView tvTotalPay = findViewById(R.id.tvTotalPay);

        PieChart pieChart = findViewById(R.id.pieChart);
        Button btnBack = findViewById(R.id.btnBack);

        // ৩. Intent থেকে সব ডেটা রিসিভ করা
        String emi = getIntent().getStringExtra("EMI_RESULT");
        String principal = getIntent().getStringExtra("PRINCIPAL_VAL");
        String intRate = getIntent().getStringExtra("INTEREST_RATE");
        String tenure = getIntent().getStringExtra("TENURE_VAL");
        String totalInt = getIntent().getStringExtra("TOTAL_INTEREST");
        String fee = getIntent().getStringExtra("PROCESSING_FEE");
        String totalPay = getIntent().getStringExtra("TOTAL_PAYMENT");

        float principalRaw = getIntent().getFloatExtra("PRINCIPAL_RAW", 0f);
        float interestRaw = getIntent().getFloatExtra("INTEREST_RAW", 0f);
        float feeRaw = getIntent().getFloatExtra("FEE_RAW", 0f);
        float emiRaw = getIntent().getFloatExtra("EMI_RAW", 0f);
        float totalPayRaw = getIntent().getFloatExtra("TOTAL_PAYMENT_RAW", 0f);

        // ৪. টেক্সট ভিউগুলোতে ডেটা সেট করা with animation
        animateCurrencyTextView(tvEmi, emiRaw, 1000);
        animateCurrencyTextView(tvPrincipal, principalRaw, 800);
        tvIntRate.setText(intRate);
        tvTenure.setText(tenure);
        animateCurrencyTextView(tvTotalInt, interestRaw, 1200);
        animateCurrencyTextView(tvFee, feeRaw, 1000);
        animateCurrencyTextView(tvTotalPay, totalPayRaw, 1400);
        
        // Set Interest Rate Badge
        TextView tvInterestRateBadge = findViewById(R.id.tvInterestRateBadge);
        if (tvInterestRateBadge != null && intRate != null) {
            tvInterestRateBadge.setText(intRate + " Interest Rate");
        }

        // ৫. পাই চার্ট সেটআপ - Extract interest rate percentage
        String interestRateValue = intRate != null ? intRate.replace("%", "").trim() : "0";
        setupEnhancedPieChart(pieChart, principalRaw, interestRaw, feeRaw, interestRateValue);

        // ৬. ব্যাক বাটন
        btnBack.setOnClickListener(v -> finish());
    }

    private void animateContentCards() {
        androidx.cardview.widget.CardView cardEmi = findViewById(R.id.cardEmiResult);
        androidx.cardview.widget.CardView cardPie = findViewById(R.id.cardPieChart);
        androidx.cardview.widget.CardView cardDetails = findViewById(R.id.cardLoanDetails);
        
        if (cardEmi != null) {
            cardEmi.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(100)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        }
        
        if (cardPie != null) {
            cardPie.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(300)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        }
        
        if (cardDetails != null) {
            cardDetails.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(500)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        }
    }

    private void setupEnhancedPieChart(PieChart pieChart, float principal, float interest, float fee, String interestRate) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        
        // Add entries with labels
        entries.add(new PieEntry(principal, "Principal"));
        entries.add(new PieEntry(interest, "Interest"));
        if (fee > 0) {
            entries.add(new PieEntry(fee, "Processing Fee"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        
        // Enhanced color scheme with better visibility
        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#2196F3")); // Blue - Principal
        colors.add(Color.parseColor("#FF5722")); // Orange/Red - Interest
        if (fee > 0) {
            colors.add(Color.parseColor("#4CAF50")); // Green - Processing Fee
        }
        dataSet.setColors(colors);

        // Enable percentage values
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(11f);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));
        
        // Add slice spacing for better visibility
        dataSet.setSliceSpace(3f);
        
        // Enable selection
        dataSet.setHighlightEnabled(true);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);

        // Enhanced pie chart configuration
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(110);
        
        // Center text with interest rate
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Interest Rate\n" + interestRate + "%");
        pieChart.setCenterTextSize(12f);
        pieChart.setCenterTextColor(Color.parseColor("#034EA2"));
        
        // Entry labels
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(10f);
        
        // Enable legend with better positioning
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        pieChart.getLegend().setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        pieChart.getLegend().setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        pieChart.getLegend().setDrawInside(false);
        pieChart.getLegend().setTextSize(11f);
        pieChart.getLegend().setFormSize(10f);
        pieChart.getLegend().setXEntrySpace(10f);
        
        // Rotation and animation
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.animateY(1200);
        
        // Update layout
        pieChart.invalidate();
    }

    private void animateCurrencyTextView(TextView textView, double targetValue, long duration) {
        DecimalFormat formatter = new DecimalFormat("#,##0.00");
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetValue);
        animator.setDuration(duration);
        animator.addUpdateListener(animation -> {
            float animatedValue = (float) animation.getAnimatedValue();
            textView.setText("৳ " + formatter.format(animatedValue));
        });
        animator.start();
    }
}