package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;

public class PengesahanActivity extends AppCompatActivity {

    private MaterialButton btnBukaPengesahanBerat;
    private MaterialButton btnBukaPengesahanSenjata;
    private MaterialButton btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengesahan);

        // Bind Views
        btnBukaPengesahanBerat = findViewById(R.id.btnBukaPengesahanBerat);
        btnBukaPengesahanSenjata = findViewById(R.id.btnBukaPengesahanSenjata);
        btnKembali = findViewById(R.id.btnKembali);

        // Click Listeners
        btnBukaPengesahanBerat.setOnClickListener(v -> {
            Intent intent = new Intent(PengesahanActivity.this, PengesahanBeratActivity.class);
            startActivity(intent);
        });

        btnBukaPengesahanSenjata.setOnClickListener(v -> {
            Intent intent = new Intent(PengesahanActivity.this, PengesahanSenjataActivity.class);
            startActivity(intent);
        });

        btnKembali.setOnClickListener(v -> finish());
    }
}