package com.example.newscoringsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TandingLaporanActivity extends AppCompatActivity {

    private MaterialButton btnSimpanKeputusan, btnCetakBorangKeputusan, btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding_laporan);

        btnSimpanKeputusan = findViewById(R.id.btnSimpanKeputusan);
        btnCetakBorangKeputusan = findViewById(R.id.btnCetakBorangKeputusan);
        btnKembali = findViewById(R.id.btnKembali);

        // Header Navigation setup (5 = LAPORAN)
        View headerView = findViewById(R.id.headerLayout);
        HeaderNavigationHelper.setupHeader(this, headerView, 5);

        btnKembali.setOnClickListener(v -> finish());
        btnSimpanKeputusan.setOnClickListener(v -> Toast.makeText(this, "Keputusan Perlawanan Berjaya Disimpan!", Toast.LENGTH_SHORT).show());
        btnCetakBorangKeputusan.setOnClickListener(v -> Toast.makeText(this, "Mencetak Borang Keputusan Rasmi...", Toast.LENGTH_SHORT).show());
    }
}