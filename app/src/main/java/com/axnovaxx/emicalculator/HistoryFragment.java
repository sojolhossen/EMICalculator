package com.axnovaxx.emicalculator;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.axnovaxx.emicalculator.database.AppDatabase;
import com.axnovaxx.emicalculator.database.CalculationHistory;
import com.axnovaxx.emicalculator.database.CalculationHistoryDao;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryFragment extends Fragment implements HistoryAdapter.OnHistoryClickListener {
    
    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private LinearLayout emptyState;
    private MaterialButton btnClearAll;
    private CalculationHistoryDao historyDao;
    private ExecutorService executorService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        
        initViews(view);
        setupDatabase();
        loadHistory();
        
        return view;
    }
    
    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewHistory);
        emptyState = view.findViewById(R.id.emptyState);
        btnClearAll = view.findViewById(R.id.btnClearAll);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter(null, this);
        recyclerView.setAdapter(adapter);
        
        btnClearAll.setOnClickListener(v -> clearAllHistory());
    }
    
    private void setupDatabase() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        historyDao = db.calculationHistoryDao();
        executorService = Executors.newSingleThreadExecutor();
    }
    
    private void loadHistory() {
        executorService.execute(() -> {
            List<CalculationHistory> historyList = historyDao.getAllHistory();
            requireActivity().runOnUiThread(() -> {
                adapter.updateList(historyList);
                updateEmptyState(historyList.isEmpty());
            });
        });
    }
    
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            btnClearAll.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            btnClearAll.setVisibility(View.VISIBLE);
        }
    }
    
    private void clearAllHistory() {
        executorService.execute(() -> {
            historyDao.deleteAll();
            requireActivity().runOnUiThread(() -> {
                adapter.updateList(null);
                updateEmptyState(true);
                Toast.makeText(getContext(), "All history cleared", Toast.LENGTH_SHORT).show();
            });
        });
    }
    
    @Override
    public void onDeleteClick(CalculationHistory history, int position) {
        executorService.execute(() -> {
            historyDao.delete(history);
            requireActivity().runOnUiThread(() -> {
                adapter.removeItem(position);
                if (adapter.getItemCount() == 0) {
                    updateEmptyState(true);
                }
                Toast.makeText(getContext(), "Deleted successfully", Toast.LENGTH_SHORT).show();
            });
        });
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
