package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class AdminActivity extends AppCompatActivity {

    private EditText etNamaKejohanan, etLokasiKejohanan, etTarikhKejohanan;
    private MaterialButton btnSaveInformation, btnKembali;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 1. Hubungkan ke pangkalan data Firebase (Laluan: AdminSettings/CompetitionInfo)
        mDatabase = FirebaseDatabase.getInstance().getReference("AdminSettings").child("CompetitionInfo");

        bindViews();

        btnKembali.setOnClickListener(v -> finish());
        btnSaveInformation.setOnClickListener(v -> simpanKejohananToFirebase());
    }

    private void bindViews() {
        etNamaKejohanan = findViewById(R.id.etNamaKejohanan);
        etLokasiKejohanan = findViewById(R.id.etLokasiKejohanan);
        etTarikhKejohanan = findViewById(R.id.etTarikhKejohanan);
        btnSaveInformation = findViewById(R.id.btnSaveInformation);
        btnKembali = findViewById(R.id.btnKembali);
    }

    private void simpanKejohananToFirebase() {
        String nama = etNamaKejohanan.getText().toString().trim();
        String lokasi = etLokasiKejohanan.getText().toString().trim();
        String tarikh = etTarikhKejohanan.getText().toString().trim();

        if (nama.isEmpty()) {
            etNamaKejohanan.setError("Sila masukkan Nama Kejohanan");
            return;
        }

        // Susun data ke dalam HashMap
        HashMap<String, Object> compData = new HashMap<>();
        compData.put("namaKejohanan", nama);
        compData.put("lokasiKejohanan", lokasi);
        compData.put("tarikhKejohanan", tarikh);
        compData.put("penganjur", "Persekutuan Silat Kebangsaan"); // Boleh ditukar mengikut keperluan
        compData.put("notis", "Sila patuhi jadual dan peraturan rasmi pertandingan.");

        // Simpan/Kemaskini data di Firebase (.setValue akan menimpa data lama)
        mDatabase.setValue(compData)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(AdminActivity.this, "Maklumat Kejohanan Berjaya Dikemaskini!", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(AdminActivity.this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}