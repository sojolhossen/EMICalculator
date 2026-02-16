package com.axnovaxx.emicalculator;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ১. SplashScreen ইনস্টল (সবার আগে)
        SplashScreen.installSplashScreen(this);

        // ২. Apply dark mode theme before setContentView
        SharedPreferences pref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean isDarkMode = pref.getBoolean("dark_mode_enabled", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        // ৩. Edge-to-Edge এনাবল করা
        EdgeToEdge.enable(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // ৪. WindowInsets ফিক্স (পুরো মেইন লেআউটকে টার্গেট করতে হবে)
        // তোর XML-এ রুট লেআউটের আইডি যদি 'main' থাকে তবে নিচের লাইনটি কাজ করবে
        // MainActivity.java এর ভেতরে এই অংশটুকু পরিবর্তন কর
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            // নিচে 0 দেওয়ার ফলে নেভিগেশন বার আবার একদম ফোনের নিচের বাটনের সাথে লেগে থাকবে
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);

            return insets;
        });

        // ৫. ডিফল্ট ফ্র্যাগমেন্ট লোড (FinWise Pro: EMI Calculator এর জন্য)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new EmiFragment())
                    .commit();
        }

        // ৬. বটম নেভিগেশন লজিক
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_emi) {
                selectedFragment = new EmiFragment();
            } else if (id == R.id.nav_amount) {
                // Amount to Word ফিচারের জন্য
                selectedFragment = new AmountFragment();
            } else if (id == R.id.nav_compare) {
                // Loan Comparison ফিচারের জন্য
                selectedFragment = new LoanComparisonFragment();
            } else if (id == R.id.nav_settings) {
                // Settings এবং Feedback ফিচারের জন্য
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }
}