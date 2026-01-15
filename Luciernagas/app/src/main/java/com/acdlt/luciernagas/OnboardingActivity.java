package com.acdlt.luciernagas;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private OnboardingAdapter adapter;
    private Button btnEmpezar;

    // Variables para el auto-avance
    private Handler handler;
    private Runnable runnable;
    private final long DELAY_MS = 3000; // 3 segundos
    private final int NUM_PAGES = 3; // Número de páginas

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        btnEmpezar = findViewById(R.id.btnEmpezar);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem(R.drawable.luciernaga1, getString(R.string.itemTitle1), getString(R.string.itemDescription1)));
        items.add(new OnboardingItem(R.drawable.luciernaga2, getString(R.string.itemTitle2), getString(R.string.itemDescription2)));
        items.add(new OnboardingItem(R.drawable.luciernaga3, getString(R.string.itemTitle3), getString(R.string.itemDescription3)));

        adapter = new OnboardingAdapter(items);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {}).attach();

        btnEmpezar.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Configuración del auto-avance
        handler = new Handler(Looper.getMainLooper());
        runnable = () -> {
            int currentItem = viewPager.getCurrentItem();
            int nextItem = (currentItem + 1) % NUM_PAGES;
            viewPager.setCurrentItem(nextItem, true);
            handler.postDelayed(runnable, DELAY_MS);
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(runnable, DELAY_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable); // Asegúrate de detener el Runnable cuando la actividad se destruye
    }
}