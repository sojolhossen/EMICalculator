package com.axnovaxx.emicalculator;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.axnovaxx.emicalculator.model.AmortizationSchedule;
import com.axnovaxx.emicalculator.database.AppDatabase;
import com.axnovaxx.emicalculator.database.EmiCalculation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AmortizationScheduleActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private AmortizationAdapter adapter;
    private TextView tvTotalPayment, tvTotalPrincipal, tvTotalInterest;
    private ProgressBar progressBar;
    
    private AmortizationSchedule amortizationSchedule;
    private String currencySymbol = "৳";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amortization_schedule);

        // Initialize views first
        initViews();

        // Get data from intent
        double principal = getIntent().getDoubleExtra("PRINCIPAL", 0);
        double annualRate = getIntent().getDoubleExtra("INTEREST_RATE", 0);
        int months = getIntent().getIntExtra("MONTHS", 0);
        double monthlyEmi = getIntent().getDoubleExtra("MONTHLY_EMI", 0);
        currencySymbol = getIntent().getStringExtra("CURRENCY_SYMBOL");
        if (currencySymbol == null) currencySymbol = "৳";

        // Check if data is provided via intent
        if (principal != 0 && annualRate != 0 && months != 0 && monthlyEmi != 0) {
            // Generate amortization schedule from intent data
            generateSchedule(principal, annualRate, months, monthlyEmi);
        } else {
            // Try to load from database
            loadFromDatabase();
        }
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewAmortization);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        tvTotalPrincipal = findViewById(R.id.tvTotalPrincipal);
        tvTotalInterest = findViewById(R.id.tvTotalInterest);
        progressBar = findViewById(R.id.progressBar);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Setup back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        // Setup floating action button
        FloatingActionButton fabNewSchedule = findViewById(R.id.fabNewSchedule);
        fabNewSchedule.setOnClickListener(v -> showNewScheduleDialog());
    }

    private void generateSchedule(double principal, double annualRate, int months, double monthlyEmi) {
        progressBar.setVisibility(View.VISIBLE);
        
        Log.d("AmortizationSchedule", "Generating schedule: P=" + principal + ", R=" + annualRate + ", M=" + months + ", EMI=" + monthlyEmi);
        
        // Generate schedule in background thread
        new Thread(() -> {
            try {
                amortizationSchedule = new AmortizationSchedule(principal, annualRate, months, monthlyEmi);
                Log.d("AmortizationSchedule", "Schedule generated successfully. Items: " + amortizationSchedule.getSchedule().size());
                
                // Save to database
                saveToDatabase(principal, annualRate, months, monthlyEmi);
                
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    
                    // Update summary cards
                    updateSummaryCards();
                    
                    // Show amortization schedule
                    showAmortizationSchedule();
                });
            } catch (Exception e) {
                Log.e("AmortizationSchedule", "Error generating schedule", e);
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    // Show error message
                    tvTotalPayment.setText("Error generating schedule");
                    tvTotalPayment.setTextColor(android.graphics.Color.RED);
                });
            }
        }).start();
    }

    private void updateSummaryCards() {
        // Animate summary card values with count-up animation
        animateTextView(tvTotalPrincipal, 0, amortizationSchedule.getTotalPrincipal(), currencySymbol, 1000);
        animateTextView(tvTotalPayment, 0, amortizationSchedule.getTotalPayment(), currencySymbol, 1200);
        animateTextView(tvTotalInterest, 0, amortizationSchedule.getTotalInterest(), currencySymbol, 1400);
    }
    
    private void animateTextView(TextView textView, double startValue, double endValue, String currencySymbol, long duration) {
        DecimalFormat formatter = new DecimalFormat("#,##0.00");
        ValueAnimator animator = ValueAnimator.ofFloat((float) startValue, (float) endValue);
        animator.setDuration(duration);
        animator.addUpdateListener(animation -> {
            float animatedValue = (float) animation.getAnimatedValue();
            textView.setText(currencySymbol + " " + formatter.format(animatedValue));
        });
        animator.start();
    }

    private void loadFromDatabase() {
        progressBar.setVisibility(View.VISIBLE);
        
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(this);
                // Get the most recent calculation (limit 1)
                List<EmiCalculation> recentCalculations = database.emiCalculationDao().getRecentCalculations(1);
                EmiCalculation recentCalculation = recentCalculations.isEmpty() ? null : recentCalculations.get(0);
                
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    
                    if (recentCalculation != null) {
                        // Load data from database
                        double principal = recentCalculation.getPrincipalAmount();
                        double rate = recentCalculation.getInterestRate();
                        int months = recentCalculation.getTenureMonths();
                        double monthlyEmi = recentCalculation.getMonthlyEmi();
                        
                        Log.d("AmortizationSchedule", "Loaded from database: P=" + principal + ", R=" + rate + ", M=" + months);
                        
                        // Generate and display schedule
                        generateSchedule(principal, rate, months, monthlyEmi);
                    } else {
                        // No data in database, show empty state
                        showEmptyState();
                    }
                });
            } catch (Exception e) {
                Log.e("AmortizationSchedule", "Error loading from database", e);
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    showEmptyState();
                });
            }
        }).start();
    }

    private void saveToDatabase(double principal, double annualRate, int months, double monthlyEmi) {
        try {
            AppDatabase database = AppDatabase.getInstance(this);
            EmiCalculation calculation = new EmiCalculation();
            calculation.setPrincipalAmount(principal);
            calculation.setInterestRate(annualRate);
            calculation.setTenureMonths(months);
            calculation.setMonthlyEmi(monthlyEmi);
            calculation.setTotalPayment(monthlyEmi * months);
            calculation.setTotalInterest((monthlyEmi * months) - principal);
            calculation.setCreatedAt(System.currentTimeMillis());
            calculation.setTenureType("months");
            calculation.setCustomName("Amortization Schedule");
            
            // Save directly (already in background thread from generateSchedule)
            long id = database.emiCalculationDao().insert(calculation);
            Log.d("AmortizationSchedule", "Saved to database with ID: " + id);
            
        } catch (Exception e) {
            Log.e("AmortizationSchedule", "Error saving to database: " + e.getMessage(), e);
        }
    }

    private void showAmortizationSchedule() {
        if (amortizationSchedule != null) {
            adapter = new AmortizationAdapter(amortizationSchedule.getSchedule(), currencySymbol, true);
            recyclerView.setAdapter(adapter);
        }
    }

    private void showNewScheduleDialog() {
        // Create custom dialog
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_new_schedule);
        
        // Set dialog width to match parent with margins
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        
        // Find views
        EditText etPrincipal = dialog.findViewById(R.id.etPrincipal);
        EditText etRate = dialog.findViewById(R.id.etRate);
        EditText etMonths = dialog.findViewById(R.id.etMonths);
        EditText etEmi = dialog.findViewById(R.id.etEmi);
        Button btnGenerate = dialog.findViewById(R.id.btnGenerate);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        
        // Set current values if available
        if (amortizationSchedule != null) {
            etPrincipal.setText(String.valueOf((long) amortizationSchedule.getTotalPrincipal()));
            etRate.setText("9.5");
            etMonths.setText("120");
            etEmi.setText(""); // Clear EMI field to show it will be calculated
        }
        
        // Generate button click
        btnGenerate.setOnClickListener(v -> {
            String principalStr = etPrincipal.getText().toString();
            String rateStr = etRate.getText().toString();
            String monthsStr = etMonths.getText().toString();
            String emiStr = etEmi.getText().toString();

            if (!principalStr.isEmpty() && !rateStr.isEmpty() && !monthsStr.isEmpty()) {
                double principal = Double.parseDouble(principalStr);
                double rate = Double.parseDouble(rateStr);
                int months = Integer.parseInt(monthsStr);
                
                double emi;
                if (emiStr.isEmpty()) {
                    // Calculate EMI automatically
                    double monthlyRate = rate / 12 / 100;
                    emi = principal * monthlyRate * Math.pow(1 + monthlyRate, months) / (Math.pow(1 + monthlyRate, months) - 1);
                } else {
                    emi = Double.parseDouble(emiStr);
                }

                generateSchedule(principal, rate, months, emi);
            }
            dialog.dismiss();
        });
        
        // Cancel button click
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    private void showEmptyState() {
        // Clear summary cards
        tvTotalPayment.setText("৳ 0.00");
        tvTotalPrincipal.setText("৳ 0.00");
        tvTotalInterest.setText("৳ 0.00");
        
        // Create a simple adapter for empty state
        androidx.recyclerview.widget.ListAdapter<String, androidx.recyclerview.widget.RecyclerView.ViewHolder> adapter = 
            new androidx.recyclerview.widget.ListAdapter<String, androidx.recyclerview.widget.RecyclerView.ViewHolder>(
                new androidx.recyclerview.widget.DiffUtil.ItemCallback<String>() {
                    @Override
                    public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
                        return oldItem.equals(newItem);
                    }
                    
                    @Override
                    public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
                        return oldItem.equals(newItem);
                    }
                }) {
                
                @NonNull
                @Override
                public androidx.recyclerview.widget.RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                    View emptyView = getLayoutInflater().inflate(R.layout.empty_state_layout, parent, false);
                    return new androidx.recyclerview.widget.RecyclerView.ViewHolder(emptyView) {};
                }
                
                @Override
                public void onBindViewHolder(@NonNull androidx.recyclerview.widget.RecyclerView.ViewHolder holder, int position) {
                    // Empty - layout already contains the message
                }
                
                @Override
                public int getItemCount() {
                    return 1;
                }
            };
        
        recyclerView.setAdapter(adapter);
    }
}
