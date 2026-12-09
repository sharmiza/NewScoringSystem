package com.example.newscoringsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TandingArenaActivity extends AppCompatActivity {

    private MaterialButton btnTukarStatusArena, btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding_arena);

        btnTukarStatusArena = findViewById(R.id.btnTukarStatusArena);
        btnKembali = findViewById(R.id.btnKembali);

        // Header Navigation setup (4 = ARENA)
        View headerView = findViewById(R.id.headerLayout);
        HeaderNavigationHelper.setupHeader(this, headerView, 4);

        btnKembali.setOnClickListener(v -> finish());
        btnTukarStatusArena.setOnClickListener(v -> Toast.makeText(this, "Status Arena Berjaya Dikemaskini ke Firebase!", Toast.LENGTH_SHORT).show());
    }
}