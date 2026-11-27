package com.example.nutriscan;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        Intent intent = getIntent();
        String productName = intent.getStringExtra("PRODUCT_NAME");
        String rating = intent.getStringExtra("HEALTH_RATING");
        String summary = intent.getStringExtra("RATING_SUMMARY");
        String personalizedAdvice = intent.getStringExtra("PERSONALIZED_ADVICE");
        String harmfulIngredients = intent.getStringExtra("HARMFUL_INGREDIENTS");
        String alternative = intent.getStringExtra("HEALTHIER_ALTERNATIVE");
        String ingredientsEn = intent.getStringExtra("INGREDIENTS_EN");
        String ingredientsHi = intent.getStringExtra("INGREDIENTS_HI");
        String ingredientsMr = intent.getStringExtra("INGREDIENTS_MR");

        TextView tvProductName = findViewById(R.id.tv_product_name);
        TextView tvRating = findViewById(R.id.tv_rating);
        TextView tvRatingSummary = findViewById(R.id.tv_rating_summary);
        TextView tvPersonalizedAdvice = findViewById(R.id.tv_personalized_advice);
        TextView tvHarmfulIngredients = findViewById(R.id.tv_harmful_ingredients);
        TextView tvHealthierAlternative = findViewById(R.id.tv_healthier_alternative);

        LinearLayout llRatingContainer = findViewById(R.id.ll_rating_container);
        LinearLayout llHarmfulContainer = findViewById(R.id.ll_harmful_ingredients_container);
        LinearLayout llAlternativeContainer = findViewById(R.id.ll_healthier_alternative_container);

        tvProductName.setText("Scan Results for \"" + productName + "\"");
        tvRating.setText(rating);
        tvRatingSummary.setText(summary);
        tvPersonalizedAdvice.setText(personalizedAdvice);

        if (rating != null) {
            if (rating.equalsIgnoreCase("RED")) {
                llRatingContainer.setBackgroundColor(Color.parseColor("#EF5350"));
            } else if (rating.equalsIgnoreCase("ORANGE")) {
                llRatingContainer.setBackgroundColor(Color.parseColor("#FFA500"));
            } else if (rating.equalsIgnoreCase("GREEN")) {
                llRatingContainer.setBackgroundColor(Color.parseColor("#66BB6A"));
            } else {
                llRatingContainer.setBackgroundColor(Color.parseColor("#66BB6A")); // Default to green
            }
        }

        if (harmfulIngredients != null && !harmfulIngredients.isEmpty()) {
            tvHarmfulIngredients.setText(harmfulIngredients);
            llHarmfulContainer.setVisibility(View.VISIBLE);
        } else {
            llHarmfulContainer.setVisibility(View.GONE);
        }

        if (alternative != null && !alternative.isEmpty()) {
            tvHealthierAlternative.setText(alternative);
            llAlternativeContainer.setVisibility(View.VISIBLE);
        } else {
            llAlternativeContainer.setVisibility(View.GONE);
        }

        ViewPager2 viewPager = findViewById(R.id.view_pager);
        TabLayout tabLayout = findViewById(R.id.tab_layout);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        adapter.addFragment(IngredientFragment.newInstance(ingredientsEn), "English");
        adapter.addFragment(IngredientFragment.newInstance(ingredientsHi), "Hindi");
        adapter.addFragment(IngredientFragment.newInstance(ingredientsMr), "Marathi");
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(adapter.getPageTitle(position))
        ).attach();
    }

    private static class ViewPagerAdapter extends FragmentStateAdapter {
        private final java.util.List<Fragment> fragmentList = new java.util.ArrayList<>();
        private final java.util.List<String> fragmentTitleList = new java.util.ArrayList<>();

        public ViewPagerAdapter(@NonNull AppCompatActivity activity) {
            super(activity);
        }

        public void addFragment(Fragment fragment, String title) {
            fragmentList.add(fragment);
            fragmentTitleList.add(title);
        }

        public CharSequence getPageTitle(int position) {
            return fragmentTitleList.get(position);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return fragmentList.get(position);
        }

        @Override
        public int getItemCount() {
            return fragmentList.size();
        }
    }
}
