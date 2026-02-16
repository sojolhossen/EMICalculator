package com.axnovaxx.emicalculator;

import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.axnovaxx.emicalculator.model.AmortizationSchedule;
import java.text.DecimalFormat;
import java.util.List;

public class AmortizationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private List<?> items; // Can be AmortizationItem or YearlySummary
    private String currencySymbol;
    private boolean isMonthlyView;
    
    private static final int TYPE_MONTHLY = 1;
    private static final int TYPE_YEARLY = 2;
    private static final int TYPE_HEADER = 3;

    public AmortizationAdapter(List<?> items, String currencySymbol, boolean isMonthlyView) {
        this.items = items;
        this.currencySymbol = currencySymbol;
        this.isMonthlyView = isMonthlyView;
    }

    @Override
    public int getItemViewType(int position) {
        if (isMonthlyView) {
            return TYPE_MONTHLY;
        } else {
            return TYPE_YEARLY;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        if (viewType == TYPE_MONTHLY) {
            View view = inflater.inflate(R.layout.item_amortization_monthly, parent, false);
            return new MonthlyViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_amortization_yearly, parent, false);
            return new YearlyViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (isMonthlyView) {
            AmortizationSchedule.AmortizationItem item = 
                (AmortizationSchedule.AmortizationItem) items.get(position);
            ((MonthlyViewHolder) holder).bind(item, currencySymbol);
        } else {
            AmortizationSchedule.YearlySummary item = 
                (AmortizationSchedule.YearlySummary) items.get(position);
            ((YearlyViewHolder) holder).bind(item, currencySymbol);
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class MonthlyViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonth, tvPrincipal, tvInterest, tvBalance;
        private DecimalFormat formatter = new DecimalFormat("#,##0.00");

        MonthlyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonth = itemView.findViewById(R.id.tvMonth);
            tvPrincipal = itemView.findViewById(R.id.tvPrincipal);
            tvInterest = itemView.findViewById(R.id.tvInterest);
            tvBalance = itemView.findViewById(R.id.tvBalance);
        }

        void bind(AmortizationSchedule.AmortizationItem item, String currencySymbol) {
            tvMonth.setText(String.valueOf(item.getMonth()));
            
            // Animate Principal
            animateTextView(tvPrincipal, item.getPrincipalPayment());
            // Animate Interest
            animateTextView(tvInterest, item.getInterestPayment());
            // Animate Balance
            animateTextView(tvBalance, item.getRemainingPrincipal());
        }
        
        private void animateTextView(TextView textView, double targetValue) {
            ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetValue);
            animator.setDuration(800);
            animator.setStartDelay(getAdapterPosition() * 50); // Stagger animation based on position
            animator.addUpdateListener(animation -> {
                float animatedValue = (float) animation.getAnimatedValue();
                textView.setText(formatter.format(animatedValue));
            });
            animator.start();
        }
    }

    static class YearlyViewHolder extends RecyclerView.ViewHolder {
        TextView tvYear, tvMonths, tvTotalPayment, tvTotalPrincipal, tvTotalInterest;
        private DecimalFormat formatter = new DecimalFormat("#,##0.00");

        YearlyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvYear = itemView.findViewById(R.id.tvYear);
            tvMonths = itemView.findViewById(R.id.tvMonths);
            tvTotalPayment = itemView.findViewById(R.id.tvTotalPayment);
            tvTotalPrincipal = itemView.findViewById(R.id.tvTotalPrincipal);
            tvTotalInterest = itemView.findViewById(R.id.tvTotalInterest);
        }

        void bind(AmortizationSchedule.YearlySummary item, String currencySymbol) {
            tvYear.setText("Year " + item.getYear());
            tvMonths.setText("(Months 1-" + item.getEndMonth() + ")");
            
            // Animate values
            animateTextView(tvTotalPayment, item.getTotalPayment(), currencySymbol);
            animateTextView(tvTotalPrincipal, item.getTotalPrincipal(), currencySymbol);
            animateTextView(tvTotalInterest, item.getTotalInterest(), currencySymbol);
        }
        
        private void animateTextView(TextView textView, double targetValue, String currencySymbol) {
            ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetValue);
            animator.setDuration(800);
            animator.setStartDelay(getAdapterPosition() * 50); // Stagger animation based on position
            animator.addUpdateListener(animation -> {
                float animatedValue = (float) animation.getAnimatedValue();
                textView.setText(currencySymbol + " " + formatter.format(animatedValue));
            });
            animator.start();
        }
    }
}
