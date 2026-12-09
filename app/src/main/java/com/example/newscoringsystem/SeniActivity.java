package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class SeniActivity extends AppCompatActivity {

    private MaterialButton btnBack, btnTukarArena;
    private MaterialCardView cardKetua, cardDewanJuri, cardJuriTanding, cardMonitor, cardTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding);

        // Bind Views
        btnBack = findViewById(R.id.btnBack);
        btnTukarArena = findViewById(R.id.btnTukarArena);

        cardKetua = findViewById(R.id.cardKetua);
        cardDewanJuri = findViewById(R.id.cardDewanJuri);
        cardJuriTanding = findViewById(R.id.cardJuriTanding);
        cardMonitor = findViewById(R.id.cardMonitor);
        cardTimer = findViewById(R.id.cardTimer);

        // Top Navigation
        btnBack.setOnClickListener(v -> finish());
        btnTukarArena.setOnClickListener(v -> Toast.makeText(this, "Tukar Arena Dipilih", Toast.LENGTH_SHORT).show());

        // Card Clicks
        cardKetua.setOnClickListener(v -> Toast.makeText(this, "Membuka Panel Ketua Pertandingan...", Toast.LENGTH_SHORT).show());
        cardDewanJuri.setOnClickListener(v -> Toast.makeText(this, "Membuka Panel Dewan Juri...", Toast.LENGTH_SHORT).show());
        cardJuriTanding.setOnClickListener(v -> Toast.makeText(this, "Membuka Panel Juri Tanding...", Toast.LENGTH_SHORT).show());
        cardMonitor.setOnClickListener(v -> Toast.makeText(this, "Membuka Paparan Skrin Arena (Monitor)...", Toast.LENGTH_SHORT).show());
        cardTimer.setOnClickListener(v -> Toast.makeText(this, "Membuka Penjaga Masa (Timer)...", Toast.LENGTH_SHORT).show());
    }
}