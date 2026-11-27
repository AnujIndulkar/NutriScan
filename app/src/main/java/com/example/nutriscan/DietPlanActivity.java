package com.example.nutriscan;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DietPlanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diet_plan);

        TextView tvDietPlan = findViewById(R.id.tv_diet_plan);
        String planType = getIntent().getStringExtra("PLAN_TYPE");

        if (planType != null) {
            tvDietPlan.setText(planType + " Diet Plan Coming Soon!");
        }
    }
}
