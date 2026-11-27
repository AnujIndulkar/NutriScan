package com.example.nutriscan;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "NutriScanPrefs";
    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";
    private static final String KEY_MEDICAL_HISTORY = "medical_history";

    private EditText etName, etAge, etMedicalHistory;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        etName = findViewById(R.id.et_profile_name);
        etAge = findViewById(R.id.et_profile_age);
        etMedicalHistory = findViewById(R.id.et_medical_history);

        Button btnSave = findViewById(R.id.btn_save_profile);
        Button btnDailyPlan = findViewById(R.id.btn_daily_plan);
        Button btnWeeklyPlan = findViewById(R.id.btn_weekly_plan);
        Button btnMonthlyPlan = findViewById(R.id.btn_monthly_plan);

        loadUserData();

        btnSave.setOnClickListener(v -> saveUserData());

        btnDailyPlan.setOnClickListener(v -> openDietPlan("Daily"));
        btnWeeklyPlan.setOnClickListener(v -> openDietPlan("Weekly"));
        btnMonthlyPlan.setOnClickListener(v -> openDietPlan("Monthly"));
    }

    private void loadUserData() {
        etName.setText(sharedPreferences.getString(KEY_NAME, ""));
        etAge.setText(sharedPreferences.getString(KEY_AGE, ""));
        etMedicalHistory.setText(sharedPreferences.getString(KEY_MEDICAL_HISTORY, ""));
    }

    private void saveUserData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_NAME, etName.getText().toString().trim());
        editor.putString(KEY_AGE, etAge.getText().toString().trim());
        editor.putString(KEY_MEDICAL_HISTORY, etMedicalHistory.getText().toString().trim());
        editor.apply();
        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
    }

    private void openDietPlan(String planType) {
        Intent intent = new Intent(ProfileActivity.this, DietPlanActivity.class);
        intent.putExtra("PLAN_TYPE", planType);
        startActivity(intent);
    }
}
