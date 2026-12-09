package com.example.newscoringsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class CartaTandingActivity extends AppCompatActivity {

    private Spinner spinnerKelasTanding, spinnerKategoriUsia;
    private MaterialButton btnJanaNoPerlawanan, btnResetCarta, btnRefreshCarta, btnCetakCarta, btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding_carta);

        bindViews();
        setupSpinners();

        // Header Navigation setup (2 = CARTA)
        View headerView = findViewById(R.id.headerLayout);
        HeaderNavigationHelper.setupHeader(this, headerView, 2);

        btnKembali.setOnClickListener(v -> finish());
        btnJanaNoPerlawanan.setOnClickListener(v -> Toast.makeText(this, "Jana No. Perlawanan Dipilih", Toast.LENGTH_SHORT).show());
        btnResetCarta.setOnClickListener(v -> Toast.makeText(this, "Carta Direset", Toast.LENGTH_SHORT).show());
        btnRefreshCarta.setOnClickListener(v -> Toast.makeText(this, "Carta Dikemaskini", Toast.LENGTH_SHORT).show());
        btnCetakCarta.setOnClickListener(v -> Toast.makeText(this, "Mencetak Carta...", Toast.LENGTH_SHORT).show());
    }

    private void bindViews() {
        spinnerKelasTanding = findViewById(R.id.spinnerKelasTanding);
        spinnerKategoriUsia = findViewById(R.id.spinnerKategoriUsia);
        btnJanaNoPerlawanan = findViewById(R.id.btnJanaNoPerlawanan);
        btnResetCarta = findViewById(R.id.btnResetCarta);
        btnRefreshCarta = findViewById(R.id.btnRefreshCarta);
        btnCetakCarta = findViewById(R.id.btnCetakCarta);
        btnKembali = findViewById(R.id.btnKembali);
    }

    private void setupSpinners() {
        String[] kelas = {"Kelas A", "Kelas B", "Kelas C", "Kelas D", "Bebas"};
        spinnerKelasTanding.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kelas));

        String[] kategori = {"DEWASA", "REMAJA", "PRA-REMAJA", "DINI"};
        spinnerKategoriUsia.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kategori));
    }
}