package com.axnovaxx.emicalculator;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // ১. ডার্ক মোড টগল
        Switch darkModeSwitch = view.findViewById(R.id.darkModeSwitch);
        SharedPreferences pref = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean isDarkMode = pref.getBoolean("dark_mode_enabled", false);
        darkModeSwitch.setChecked(isDarkMode);
        
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            pref.edit().putBoolean("dark_mode_enabled", isChecked).apply();
            
            // Apply theme change immediately
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            
            Toast.makeText(getContext(), isChecked ? "Dark mode enabled" : "Dark mode disabled", Toast.LENGTH_SHORT).show();
            
            // Restart activity to apply theme change
            if (getActivity() != null) {
                getActivity().recreate();
            }
        });

        // ২. কারেন্সি চেঞ্জ বাটন
        view.findViewById(R.id.btnCurrency).setOnClickListener(v -> showCurrencyDialog());

        // ৩. শেয়ার অ্যাপ
        view.findViewById(R.id.btnShare).setOnClickListener(v -> shareApp());

        // ৪. রেট আস
        view.findViewById(R.id.btnRate).setOnClickListener(v -> rateApp());

        // ৪. প্রাইভেসি পলিসি
        view.findViewById(R.id.btnPrivacy).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/finwise-pro-emi-calculator/home"));
            startActivity(browserIntent);
        });

        // ৫. হেল্প ও ফিডব্যাক (ইমেইল লজিক অ্যাড করা হয়েছে)
        View btnHelp = view.findViewById(R.id.btnHelp);
        if (btnHelp != null) {
            btnHelp.setOnClickListener(v -> sendFeedback());
        }

        // ৬. অ্যামোর্টাইজেশন সিডিউল
        view.findViewById(R.id.btnAmortizationSchedule).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AmortizationScheduleActivity.class);
            startActivity(intent);
        });

        // ৭. History - Calculation History
        view.findViewById(R.id.btnHistory).setOnClickListener(v -> {
            // Navigate to HistoryFragment
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new HistoryFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    // ইমেইল পাঠানোর মেথড
    private void sendFeedback() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:")); // শুধু ইমেইল অ্যাপ ওপেন হবে
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"mostofadevcenter@gmail.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, "Feedback for EMI Calculator");

        try {
            startActivity(Intent.createChooser(intent, "Send email via..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(getContext(), "There are no email clients installed.", Toast.LENGTH_SHORT).show();
        }
    }

    // কারেন্সি সিলেক্ট করার ডায়ালগ
    private void showCurrencyDialog() {
        String[] currencies = {"Taka (৳)", "USD ($)", "INR (₹)", "CAD ($)", "AUD ($)"};
        String[] symbols = {"৳", "$", "₹", "$", "$"};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Select Currency");
        builder.setItems(currencies, (dialog, which) -> {
            SharedPreferences pref = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            pref.edit().putString("selected_currency", symbols[which]).apply();

            Toast.makeText(getContext(), "Currency changed to " + currencies[which], Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    // শেয়ার লজিক
    private void shareApp() {
        String packageName = requireActivity().getPackageName();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, "Calculate your EMI easily with this app: https://play.google.com/store/apps/details?id=" + packageName);
        startActivity(Intent.createChooser(intent, "Share via"));
    }

    // রেটিং লজিক
    private void rateApp() {
        String packageName = requireActivity().getPackageName();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
        }
    }
}