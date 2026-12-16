package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class TandingActivity extends AppCompatActivity {

    private MaterialButton btnBack, btnTukarArena;
    private MaterialCardView cardKetua, cardDewanJuri, cardJuriTanding, cardMonitor, cardTimer;
    private String selectedArena = "ARENA A";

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
        btnTukarArena.setText(selectedArena);
        btnTukarArena.setOnClickListener(v -> tunjukDialogPilihArena());

        // Card Clicks
        cardKetua.setOnClickListener(v -> {
            Intent intent = new Intent(TandingActivity.this, TandingKetuaPertandinganActivity.class);
            intent.putExtra("EXTRA_ARENA", selectedArena);
            startActivity(intent);
        });

        cardDewanJuri.setOnClickListener(v -> {
            Intent intent = new Intent(TandingActivity.this, TandingDewanJuriActivity.class);
            intent.putExtra("EXTRA_ARENA", selectedArena);
            startActivity(intent);
        });

        // [DITUKAR] Munculkan pop-up pilih nombor juri apabila cardJuriTanding ditekan
        cardJuriTanding.setOnClickListener(v -> tunjukDialogPilihJuri());

        cardMonitor.setOnClickListener(v -> {
            Intent intent = new Intent(TandingActivity.this, TandingDisplayScoreActivity.class);
            intent.putExtra("EXTRA_ARENA", selectedArena);
            startActivity(intent);
        });
        cardTimer.setOnClickListener(v -> {
            Intent intent = new Intent(TandingActivity.this, TandingTimerActivity.class);
            intent.putExtra("EXTRA_ARENA", selectedArena);
            startActivity(intent);
        });
    }

    // [DITAMBAH] Dialog pemilihan arena
    private void tunjukDialogPilihArena() {

        final String[] senaraiArena = {"ARENA A", "ARENA B"};

        new AlertDialog.Builder(this)
                .setTitle("Pilih Arena")
                .setSingleChoiceItems(
                        senaraiArena,
                        selectedArena.equals("ARENA A") ? 0 : 1,
                        (dialog, which) -> {

                            selectedArena = senaraiArena[which];

                            btnTukarArena.setText(selectedArena);

                            Toast.makeText(this,
                                    selectedArena + " dipilih",
                                    Toast.LENGTH_SHORT).show();

                            dialog.dismiss();
                        })
                .setNegativeButton("Batal", null)
                .show();
    }

    // [DITAMBAH] Pop-up dialog untuk memilih Juri 1 hingga Juri 5
    private void tunjukDialogPilihJuri() {
        final String[] senaraiJuri = {"Juri 1", "Juri 2", "Juri 3", "Juri 4", "Juri 5"};
        final String[] kodJuri = {"J1", "J2", "J3", "J4", "J5"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Nombor Juri");
        builder.setItems(senaraiJuri, (dialog, which) -> {
            String idDipilih = kodJuri[which]; // "J1", "J2", "J3", "J4", atau "J5"

            Intent intent = new Intent(TandingActivity.this, TandingJudgesActivity.class);
            intent.putExtra("JUDGE_ID", idDipilih);
            intent.putExtra("EXTRA_ARENA", selectedArena);
            startActivity(intent);
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}