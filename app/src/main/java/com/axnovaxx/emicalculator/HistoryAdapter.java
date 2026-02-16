package com.axnovaxx.emicalculator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.axnovaxx.emicalculator.database.CalculationHistory;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
    
    private List<CalculationHistory> historyList;
    private OnHistoryClickListener listener;
    private DecimalFormat formatter = new DecimalFormat("#,##0.00");
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    
    public interface OnHistoryClickListener {
        void onDeleteClick(CalculationHistory history, int position);
    }
    
    public HistoryAdapter(List<CalculationHistory> historyList, OnHistoryClickListener listener) {
        this.historyList = historyList != null ? historyList : new ArrayList<>();
        this.listener = listener;
    }
    
    public void updateList(List<CalculationHistory> newList) {
        this.historyList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public void removeItem(int position) {
        if (position >= 0 && position < historyList.size()) {
            historyList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, historyList.size() - position);
        }
    }
    
    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        CalculationHistory history = historyList.get(position);
        holder.bind(history);
    }
    
    @Override
    public int getItemCount() {
        return historyList.size();
    }
    
    class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvEmiAmount, tvPrincipal, tvInterestRate, tvDuration;
        
        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvEmiAmount = itemView.findViewById(R.id.tvEmiAmount);
            tvPrincipal = itemView.findViewById(R.id.tvPrincipal);
            tvInterestRate = itemView.findViewById(R.id.tvInterestRate);
            tvDuration = itemView.findViewById(R.id.tvDuration);
        }
        
        void bind(CalculationHistory history) {
            String currency = history.getCurrencySymbol() != null ? history.getCurrencySymbol() : "৳";
            
            // Date
            tvDate.setText(dateFormat.format(new Date(history.getCreatedAt())));
            
            // EMI Amount
            tvEmiAmount.setText(currency + " " + formatter.format(history.getMonthlyEmi()));
            
            // Principal
            tvPrincipal.setText(currency + " " + formatter.format(history.getPrincipalAmount()));
            
            // Interest Rate
            tvInterestRate.setText(history.getInterestRate() + "%");
            
            // Duration
            tvDuration.setText(history.getFormattedTenure());
        }
    }
}
