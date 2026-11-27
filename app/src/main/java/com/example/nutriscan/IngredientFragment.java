package com.example.nutriscan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class IngredientFragment extends Fragment {

    private static final String ARG_INGREDIENTS = "ingredients";

    public static IngredientFragment newInstance(String ingredients) {
        IngredientFragment fragment = new IngredientFragment();
        Bundle args = new Bundle();
        args.putString(ARG_INGREDIENTS, ingredients);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ingredient, container, false);
        TextView tvIngredients = view.findViewById(R.id.tv_ingredients);
        if (getArguments() != null) {
            tvIngredients.setText(getArguments().getString(ARG_INGREDIENTS));
        }
        return view;
    }
}
