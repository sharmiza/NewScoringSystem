package com.example.newscoringsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UndianTandingActivity extends AppCompatActivity {

    private Spinner spinnerKelas, spinnerKategori;
    private MaterialButtonToggleGroup toggleJantina;
    private MaterialButton btnCariPesilat, btnUndiAutomatik, btnKembali;
    private RecyclerView rvSenaraiUndian;

    private DatabaseReference mDatabase;
    private List<ModelPesilat> semuaAtlet = new ArrayList<>();
    private List<ModelPesilat> atletPaparan = new ArrayList<>();
    private AdapterUndian adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_undian_tanding);

        mDatabase = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();

        bindViews();
        setupSpinners();
        setupRecyclerView();
        setupListeners();

        // Kunci butang Undi Automatik sehingga pengguna tekan Cari Pesilat
        btnUndiAutomatik.setEnabled(false);
        btnUndiAutomatik.setAlpha(0.5f);

        View headerView = findViewById(R.id.headerLayout);
        if (headerView != null) {
            HeaderNavigationHelper.setupHeader(this, headerView, 1);
        }

        ambilSemuaDataAtlet();
    }

    private void bindViews() {
        spinnerKelas = findViewById(R.id.spinnerKelasTanding);
        spinnerKategori = findViewById(R.id.spinnerKategoriUsia);
        toggleJantina = findViewById(R.id.toggleJantinaUndian);
        btnCariPesilat = findViewById(R.id.btnCariPesilat);
        btnUndiAutomatik = findViewById(R.id.btnUndiAutomatik);
        btnKembali = findViewById(R.id.btnKembali);
        rvSenaraiUndian = findViewById(R.id.rvSenaraiUndian);
    }

    private void setupSpinners() {
        String[] kelas = {"KELAS A", "KELAS B", "KELAS C", "KELAS D", "KELAS E", "BEBAS"};
        spinnerKelas.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kelas));

        String[] kategori = {"DEWASA", "REMAJA", "PRA REMAJA", "USIA DINI"};
        spinnerKategori.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kategori));

        toggleJantina.check(R.id.btnPutraUndian);
    }

    private void setupRecyclerView() {
        rvSenaraiUndian.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdapterUndian(atletPaparan);
        rvSenaraiUndian.setAdapter(adapter);
    }

    private void setupListeners() {
        btnKembali.setOnClickListener(v -> finish());

        // Kosongkan senarai jika penapis ditukar supaya pengguna klik CARI PESILAT semula
        AdapterView.OnItemSelectedListener resetListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                resetPaparan();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerKelas.setOnItemSelectedListener(resetListener);
        spinnerKategori.setOnItemSelectedListener(resetListener);

        toggleJantina.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                resetPaparan();
            }
        });

        // Langkah 1: Klik Cari Pesilat untuk paparkan data dari pangkalan data
        btnCariPesilat.setOnClickListener(v -> tapisSenaraiAtlet());

        // Langkah 2: Klik Undi Automatik selepas data dipaparkan
        btnUndiAutomatik.setOnClickListener(v -> jalankanUndianAutomatik());
    }

    private void resetPaparan() {
        atletPaparan.clear();
        adapter.notifyDataSetChanged();
        btnUndiAutomatik.setEnabled(false);
        btnUndiAutomatik.setAlpha(0.5f);
    }

    private void ambilSemuaDataAtlet() {
        mDatabase.child("pesilat_tanding").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                semuaAtlet.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ModelPesilat p = data.getValue(ModelPesilat.class);
                    if (p != null) {
                        p.id = data.getKey();
                        semuaAtlet.add(p);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UndianTandingActivity.this, "Gagal baca data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tapisSenaraiAtlet() {
        if (semuaAtlet.isEmpty()) {
            Toast.makeText(this, "Tiada rekod atlet dijumpai dalam pesilat_tanding!", Toast.LENGTH_LONG).show();
            return;
        }

        String kelasDipilih = spinnerKelas.getSelectedItem().toString().trim();
        String kategoriDipilih = spinnerKategori.getSelectedItem().toString().trim();

        int checkedId = toggleJantina.getCheckedButtonId();
        String jantinaDipilih = (checkedId == R.id.btnPutraUndian) ? "PUTRA" : "PUTRI";

        // Normalisasi teks kelas (cth: "Kelas A" -> "a") supaya padan walaupun CSV cuma tulis "A"
        String kelasPendek = kelasDipilih.toLowerCase().replace("kelas ", "").trim();

        atletPaparan.clear();
        for (ModelPesilat p : semuaAtlet) {
            String dbKelas = (p.kelas != null) ? p.kelas.trim() : "";
            String dbKelasPendek = dbKelas.toLowerCase().replace("kelas ", "").trim();
            String dbKategori = (p.kategori != null) ? p.kategori.trim() : "";
            String dbGender = (p.gender != null) ? p.gender.trim() : "";

            boolean samaKelas = dbKelas.equalsIgnoreCase(kelasDipilih) || dbKelasPendek.equalsIgnoreCase(kelasPendek);
            boolean samaKategori = dbKategori.equalsIgnoreCase(kategoriDipilih);
            boolean samaJantina = dbGender.equalsIgnoreCase(jantinaDipilih)
                    || (jantinaDipilih.equals("PUTRA") && dbGender.equalsIgnoreCase("LELAKI"))
                    || (jantinaDipilih.equals("PUTRI") && dbGender.equalsIgnoreCase("PEREMPUAN"));

            if (samaKelas && samaKategori && samaJantina) {
                p.noUndian = 0;
                atletPaparan.add(p);
            }
        }

        adapter.notifyDataSetChanged();

        if (atletPaparan.isEmpty()) {
            btnUndiAutomatik.setEnabled(false);
            btnUndiAutomatik.setAlpha(0.5f);

            // Paparkan contoh data sebenar dari Firebase untuk semakan pantas
            ModelPesilat contoh = semuaAtlet.get(0);
            String mesej = "Tiada pesilat bagi: " + kategoriDipilih + " | " + jantinaDipilih + " | " + kelasDipilih
                    + "\n(Rekod DB: " + contoh.kategori + " | " + contoh.gender + " | " + contoh.kelas + ")";
            Toast.makeText(this, mesej, Toast.LENGTH_LONG).show();
        } else {
            btnUndiAutomatik.setEnabled(true);
            btnUndiAutomatik.setAlpha(1.0f);
            Toast.makeText(this, atletPaparan.size() + " pesilat dijumpai.", Toast.LENGTH_SHORT).show();
        }
    }

    private void jalankanUndianAutomatik() {
        if (atletPaparan.isEmpty()) {
            Toast.makeText(this, "Sila tekan CARI PESILAT terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Rombak semua atlet yang dipaparkan secara rawak
        Collections.shuffle(atletPaparan);

        String kelasDipilih = spinnerKelas.getSelectedItem().toString();
        String kategoriDipilih = spinnerKategori.getSelectedItem().toString();
        String jantinaDipilih = (toggleJantina.getCheckedButtonId() == R.id.btnPutraUndian) ? "PUTRA" : "PUTRI";

        DatabaseReference undianRef = mDatabase.child("undian_tanding")
                .child(kategoriDipilih)
                .child(jantinaDipilih)
                .child(kelasDipilih);

        undianRef.removeValue();

        for (int i = 0; i < atletPaparan.size(); i++) {
            ModelPesilat pesilat = atletPaparan.get(i);
            int nomborGiliran = i + 1;
            int nomborPerlawanan = (nomborGiliran + 1) / 2;
            String sudut = (nomborGiliran % 2 != 0) ? "MERAH" : "BIRU";

            pesilat.noUndian = nomborGiliran;

            Map<String, Object> dataUndian = new HashMap<>();
            dataUndian.put("atletId", pesilat.id);
            dataUndian.put("name", pesilat.name);
            dataUndian.put("kontingen", pesilat.kontingen);
            dataUndian.put("noGiliran", nomborGiliran);
            dataUndian.put("noPerlawanan", nomborPerlawanan);
            dataUndian.put("sudut", sudut);

            undianRef.child("giliran_" + nomborGiliran).setValue(dataUndian);
        }

        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Undian Selesai! " + atletPaparan.size() + " atlet telah disusun.", Toast.LENGTH_SHORT).show();
    }
}