package com.example.newscoringsystem;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import com.google.android.material.button.MaterialButton;

public class HeaderNavigationHelper {

    public static void setupHeader(Activity currentActivity, View headerView, int activePageIndex) {
        MaterialButton navDataAtlet = headerView.findViewById(R.id.navDataAtlet);
        MaterialButton navUndian = headerView.findViewById(R.id.navUndian);
        MaterialButton navCarta = headerView.findViewById(R.id.navCarta);
        MaterialButton navJadual = headerView.findViewById(R.id.navJadual);
        MaterialButton navArena = headerView.findViewById(R.id.navArena);
        MaterialButton navLaporan = headerView.findViewById(R.id.navLaporan);

        MaterialButton[] buttons = {navDataAtlet, navUndian, navCarta, navJadual, navArena, navLaporan};

        // Highlight active page button in Gold (#FFD700)
        for (int i = 0; i < buttons.length; i++) {
            if (i == activePageIndex) {
                buttons[i].setTextColor(Color.parseColor("#FFD700"));
            } else {
                buttons[i].setTextColor(Color.parseColor("#A0A0A0"));
            }
        }

        // Direct random navigation listeners
        navDataAtlet.setOnClickListener(v -> navigateTo(currentActivity, SekretariatTandingActivity.class, activePageIndex, 0));
        navUndian.setOnClickListener(v -> navigateTo(currentActivity, UndianTandingActivity.class, activePageIndex, 1));
        navCarta.setOnClickListener(v -> navigateTo(currentActivity, CartaTandingActivity.class, activePageIndex, 2));
        navJadual.setOnClickListener(v -> navigateTo(currentActivity, TandingJadualActivity.class, activePageIndex, 3));
        navArena.setOnClickListener(v -> navigateTo(currentActivity, TandingArenaActivity.class, activePageIndex, 4));
        navLaporan.setOnClickListener(v -> navigateTo(currentActivity, TandingLaporanActivity.class, activePageIndex, 5));
    }

    private static void navigateTo(Activity currentActivity, Class<?> targetClass, int currentIndex, int targetIndex) {
        if (currentIndex != targetIndex) {
            Intent intent = new Intent(currentActivity, targetClass);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            currentActivity.startActivity(intent);
            currentActivity.overridePendingTransition(0, 0); // No transition lag
            currentActivity.finish();
        }
    }
}