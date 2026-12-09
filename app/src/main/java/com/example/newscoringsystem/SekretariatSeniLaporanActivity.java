package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SekretariatSeniLaporanActivity extends AppCompatActivity {

    private TextView tvKategoriTamat, tvAtletTamat, tvDisahkanKetua, tvKontinjenBerpingat;
    private EditText etSearchLaporan;
    private MaterialButtonToggleGroup toggleModeLaporan;
    private MaterialButton btnTabPodium, btnTabAudit, btnEksportCsv, btnCetakLaporan, btnSimulasiSelesai, btnKembali;
    private LinearLayout layoutEmptyState;
    private RecyclerView rvLaporanSeni;

    private DatabaseReference mDatabaseSeni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seni_laporan);

        // Path pangkalan data Firebase
        mDatabaseSeni = FirebaseDatabase.getInstance().getReference("AtletSeni");

        bindViews();
        setupToggleListeners();
        rvLaporanSeni.setLayoutManager(new LinearLayoutManager(this));

        // Memuatkan statistik ringkasan dari Firebase
        loadSummaryStatsFromFirebase();

        btnKembali.setOnClickListener(v -> finish());

        btnEksportCsv.setOnClickListener(v ->
                Toast.makeText(this, "Eksport Laporan CSV Berjaya!", Toast.LENGTH_SHORT).show()
        );

        btnCetakLaporan.setOnClickListener(v ->
                Toast.makeText(this, "Menyediakan Laporan Lengkap Untuk Dicetak...", Toast.LENGTH_SHORT).show()
        );

        btnSimulasiSelesai.setOnClickListener(v -> {
            layoutEmptyState.setVisibility(View.GONE);
            rvLaporanSeni.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Simulasi Keputusan Selesai Dipaparkan!", Toast.LENGTH_SHORT).show();
        });
    }

    private void bindViews() {
        tvKategoriTamat = findViewById(R.id.tvKategoriTamat);
        tvAtletTamat = findViewById(R.id.tvAtletTamat);
        tvDisahkanKetua = findViewById(R.id.tvDisahkanKetua);
        tvKontinjenBerpingat = findViewById(R.id.tvKontinjenBerpingat);

        etSearchLaporan = findViewById(R.id.etSearchLaporan);
        toggleModeLaporan = findViewById(R.id.toggleModeLaporan);

        btnTabPodium = findViewById(R.id.btnTabPodium);
        btnTabAudit = findViewById(R.id.btnTabAudit);
        btnEksportCsv = findViewById(R.id.btnEksportCsv);
        btnCetakLaporan = findViewById(R.id.btnCetakLaporan);
        btnSimulasiSelesai = findViewById(R.id.btnSimulasiSelesai);
        btnKembali = findViewById(R.id.btnKembali);

        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        rvLaporanSeni = findViewById(R.id.rvLaporanSeni);
    }

    private void setupToggleListeners() {
        toggleModeLaporan.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnTabPodium) {
                    updateButtonColor(btnTabPodium, true);
                    updateButtonColor(btnTabAudit, false);
                } else if (checkedId == R.id.btnTabAudit) {
                    updateButtonColor(btnTabAudit, true);
                    updateButtonColor(btnTabPodium, false);
                }
            }
        });

        updateButtonColor(btnTabPodium, true);
        updateButtonColor(btnTabAudit, false);
    }

    private void updateButtonColor(MaterialButton button, boolean isSelected) {
        if (isSelected) {
            button.setBackgroundColor(Color.parseColor("#FFD700"));
            button.setTextColor(Color.parseColor("#000000"));
        } else {
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setTextColor(Color.parseColor("#FFD700"));
        }
    }

    private void loadSummaryStatsFromFirebase() {
        mDatabaseSeni.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalAtlet = (int) snapshot.getChildrenCount();

                // Kemaskini status statistik berdasarkan pangkalan data
                tvAtletTamat.setText(totalAtlet + " Pesilat");
                tvKategoriTamat.setText("0 (0 penuh)");
                tvDisahkanKetua.setText("0 / 0 Kategori");
                tvKontinjenBerpingat.setText("0 Pasukan");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatSeniLaporanActivity.this, "Gagal memuatkan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}