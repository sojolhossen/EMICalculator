package com.axnovaxx.emicalculator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AmountFragment extends Fragment {

    private EditText etAmountInput;
    private TextView tvWordResult;
    private String selectedCountry = "Bangladesh";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_amount, container, false);

        // ভিউ ইনিশিয়ালাইজেশন
        etAmountInput = view.findViewById(R.id.etAmountInput);
        tvWordResult = view.findViewById(R.id.tvWordResult);
        Spinner spinnerCountry = view.findViewById(R.id.spinnerCountry);
        ImageView ivCopy = view.findViewById(R.id.ivCopy);

        // ১. স্পিনার সেটআপ (Bangladesh এবং অন্যান্য)
        String[] countries = {"Bangladesh", "USA", "Canada", "Australia", "UK"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, countries);
        spinnerCountry.setAdapter(adapter);

        spinnerCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCountry = countries[position];
                updateResult(); // কান্ট্রি চেঞ্জ হলে সাথে সাথে রেজাল্ট আপডেট হবে
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ২. রিয়েল-টাইম টাইপিং আপডেট
        etAmountInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateResult();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // ৩. কপি বাটন লজিক
        ivCopy.setOnClickListener(v -> {
            String text = tvWordResult.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Amount in Words", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(getContext(), "Copied to clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        // ৪. ক্লিয়ার বাটন
        view.findViewById(R.id.btnClear).setOnClickListener(v -> etAmountInput.setText(""));

        return view;
    }

    // ৫. মেইন লজিক: কান্ট্রি অনুযায়ী কারেন্সি এবং ফরম্যাট চেঞ্জ
    private void updateResult() {
        String s = etAmountInput.getText().toString();

        // কান্ট্রি অনুযায়ী কারেন্সি নাম সিলেক্ট করা
        String currency = switch (selectedCountry) {
            case "USA", "Canada", "Australia" -> " Dollars Only";
            case "UK" -> " Pounds Only";
            default -> " Taka Only";
        };

        if (!s.isEmpty()) {
            try {
                long amount = Long.parseLong(s);

                // বাংলাদেশ হলে লাখ/কোটি ফরম্যাট, বাকিদের জন্য মিলিয়ন/বিলিয়ন ফরম্যাট
                String result = (selectedCountry.equals("Bangladesh"))
                        ? convertToIndianWords(amount)
                        : convertToInternationalWords(amount);

                tvWordResult.setText(result + currency);
            } catch (Exception e) {
                tvWordResult.setText("Amount too large");
            }
        } else {
            tvWordResult.setText("Zero" + currency);
        }
    }

    // ৬. স্থানীয় ফরম্যাট (Lakh, Crore) - Bangladesh এর জন্য
    private String convertToIndianWords(long n) {
        if (n == 0) return "";
        String[] units = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        if (n < 20) return units[(int) n];
        if (n < 100) return tens[(int) (n / 10)] + (n % 10 != 0 ? " " + units[(int) (n % 10)] : "");
        if (n < 1000) return units[(int) (n / 100)] + " Hundred" + (n % 100 != 0 ? " " + convertToIndianWords(n % 100) : "");
        if (n < 100000) return convertToIndianWords(n / 1000) + " Thousand" + (n % 1000 != 0 ? " " + convertToIndianWords(n % 1000) : "");
        if (n < 10000000) return convertToIndianWords(n / 100000) + " Lakh" + (n % 100000 != 0 ? " " + convertToIndianWords(n % 100000) : "");
        return convertToIndianWords(n / 10000000) + " Crore" + (n % 10000000 != 0 ? " " + convertToIndianWords(n % 10000000) : "");
    }

    // ৭. আন্তর্জাতিক ফরম্যাট (Million, Billion) - অন্যদের জন্য
    private String convertToInternationalWords(long n) {
        if (n == 0) return "";
        String[] units = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        if (n < 20) return units[(int) n];
        if (n < 100) return tens[(int) (n / 10)] + (n % 10 != 0 ? " " + units[(int) (n % 10)] : "");
        if (n < 1000) return units[(int) (n / 100)] + " Hundred" + (n % 100 != 0 ? " " + convertToInternationalWords(n % 100) : "");
        if (n < 1000000) return convertToInternationalWords(n / 1000) + " Thousand" + (n % 1000 != 0 ? " " + convertToInternationalWords(n % 1000) : "");
        if (n < 1000000000) return convertToInternationalWords(n / 1000000) + " Million" + (n % 1000000 != 0 ? " " + convertToInternationalWords(n % 1000000) : "");
        return convertToInternationalWords(n / 1000000000) + " Billion" + (n % 1000000000 != 0 ? " " + convertToInternationalWords(n % 1000000000) : "");
    }
}