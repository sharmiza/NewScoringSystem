package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;

public class SekretariatActivity extends AppCompatActivity {

    private MaterialButton btnBukaSekretariatTanding;
    private MaterialButton btnBukaSekretariatSeni;
    private MaterialButton btnKembali, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sekretariat);

        // Bind Views
        btnBack = findViewById(R.id.btnBack);
        btnBukaSekretariatTanding = findViewById(R.id.btnBukaSekretariatTanding);
        btnBukaSekretariatSeni = findViewById(R.id.btnBukaSekretariatSeni);
        btnKembali = findViewById(R.id.btnKembali);

        // Back Navigation Listeners
        btnBack.setOnClickListener(v -> finish());
        btnKembali.setOnClickListener(v -> finish());

        // Sub-module Handlers
        btnBukaSekretariatTanding.setOnClickListener(v -> {
            Intent intent = new Intent(SekretariatActivity.this, SekretariatTandingActivity.class);
            startActivity(intent);
        });

        btnBukaSekretariatSeni.setOnClickListener(v -> {
            Intent intent = new Intent(SekretariatActivity.this, SekretariatSeniDataAtletActivity.class);
            startActivity(intent);

        });
    }
}