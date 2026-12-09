package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class PilihPerananActivity extends AppCompatActivity {

    private MaterialCardView cardTanding, cardSeni, cardPengesahan, cardSekretariat;
    private MaterialButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pilih_peranan);

        // Bind Views
        btnBack = findViewById(R.id.btnBack);
        cardTanding = findViewById(R.id.cardTanding);
        cardSeni = findViewById(R.id.cardSeni);
        cardPengesahan = findViewById(R.id.cardPengesahan);
        cardSekretariat = findViewById(R.id.cardSekretariat);

        // Back Navigation
        btnBack.setOnClickListener(v -> finish());

        // Role Card Selection Listeners
        cardTanding.setOnClickListener(v -> openRoleModule("Tanding"));
        cardSeni.setOnClickListener(v -> openRoleModule("Seni"));
        cardPengesahan.setOnClickListener(v -> openRoleModule("Pengesahan"));
        cardSekretariat.setOnClickListener(v -> openRoleModule("Sekretariat"));
    }

    private void openRoleModule(String roleName) {
        Toast.makeText(this, "Mod Dipilih: " + roleName, Toast.LENGTH_SHORT).show();

        // TODO: Intent handling for respective target activities
        Intent intent = null;
        switch(roleName) {
             case "Tanding":
                 intent = new Intent(this, TandingActivity.class);
                 break;
             case "Seni":
                 intent = new Intent(this, SeniActivity.class);
                 break;
             case "Pengesahan":
                 intent = new Intent(this, PengesahanActivity.class);
                 break;
             case "Sekretariat":
                 intent = new Intent(this, SekretariatActivity.class);
                 break;
         }
         startActivity(intent);
    }
}