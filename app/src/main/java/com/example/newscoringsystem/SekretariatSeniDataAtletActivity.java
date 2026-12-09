package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import java.util.HashMap;
import java.util.List;

public class SekretariatSeniDataAtletActivity extends AppCompatActivity {

    private EditText etNamaPesilatSeni, etKontinjenSeni;
    private Spinner spinnerUsiaSeni;
    private TextView tvHasilKategoriAcara, tvTotalAtletSeni, tvTotalKontinjenSeni, tvTotalPutraSeni, tvTotalPutriSeni;
    private MaterialButtonToggleGroup toggleAcaraSeni, toggleJantinaSeni;
    private MaterialButton btnTunggal, btnGanda, btnRegu, btnSoloKreatif, btnPutraSeni, btnPutriSeni;
    private MaterialButton btnDaftarAtletSeni, btnKembali;
    private RecyclerView rvAtletSeni;

    private DatabaseReference mDatabase;
    private String selectedAcara = "TUNGGAL";
    private String selectedJantina = "PUTRA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seni_dataatlet);

        // Path pangkalan data Firebase untuk Atlet Seni
        mDatabase = FirebaseDatabase.getInstance().getReference("AtletSeni");

        bindViews();
        setupSpinnerUsia();
        setupToggleListeners();

        rvAtletSeni.setLayoutManager(new LinearLayoutManager(this));

        // Membaca data dari Firebase
        loadDataAtletSeniFromFirebase();

        btnKembali.setOnClickListener(v -> finish());
        btnDaftarAtletSeni.setOnClickListener(v -> simpanAtletSeniKeFirebase());
    }

    private void bindViews() {
        etNamaPesilatSeni = findViewById(R.id.etNamaPesilatSeni);
        etKontinjenSeni = findViewById(R.id.etKontinjenSeni);
        spinnerUsiaSeni = findViewById(R.id.spinnerUsiaSeni);

        tvHasilKategoriAcara = findViewById(R.id.tvHasilKategoriAcara);
        tvTotalAtletSeni = findViewById(R.id.tvTotalAtletSeni);
        tvTotalKontinjenSeni = findViewById(R.id.tvTotalKontinjenSeni);
        tvTotalPutraSeni = findViewById(R.id.tvTotalPutraSeni);
        tvTotalPutriSeni = findViewById(R.id.tvTotalPutriSeni);

        toggleAcaraSeni = findViewById(R.id.toggleAcaraSeni);
        toggleJantinaSeni = findViewById(R.id.toggleJantinaSeni);

        btnTunggal = findViewById(R.id.btnTunggal);
        btnGanda = findViewById(R.id.btnGanda);
        btnRegu = findViewById(R.id.btnRegu);
        btnSoloKreatif = findViewById(R.id.btnSoloKreatif);

        btnPutraSeni = findViewById(R.id.btnPutraSeni);
        btnPutriSeni = findViewById(R.id.btnPutriSeni);

        btnDaftarAtletSeni = findViewById(R.id.btnDaftarAtletSeni);
        btnKembali = findViewById(R.id.btnKembali);

        rvAtletSeni = findViewById(R.id.rvAtletSeni);
    }

    private void setupSpinnerUsia() {
        String[] usiaArray = {"REMAJA (14-17 TAHUN)", "DEWASA (17-45 TAHUN)", "PRA-REMAJA", "USIA DINI"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, usiaArray) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(Color.WHITE);
                view.setBackgroundColor(Color.parseColor("#1E1E1E"));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUsiaSeni.setAdapter(adapter);
    }

    private void setupToggleListeners() {
        // Listener Acara
        toggleAcaraSeni.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnTunggal) selectedAcara = "TUNGGAL";
                else if (checkedId == R.id.btnGanda) selectedAcara = "GANDA";
                else if (checkedId == R.id.btnRegu) selectedAcara = "REGU";
                else if (checkedId == R.id.btnSoloKreatif) selectedAcara = "SOLO KREATIF";

                updateAcaraButtonColors();
                updateHasilKategoriText();
            }
        });

        // Listener Jantina
        toggleJantinaSeni.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnPutraSeni) selectedJantina = "PUTRA";
                else if (checkedId == R.id.btnPutriSeni) selectedJantina = "PUTRI";

                updateJantinaButtonColors();
                updateHasilKategoriText();
            }
        });

        updateAcaraButtonColors();
        updateJantinaButtonColors();
        updateHasilKategoriText();
    }

    private void updateAcaraButtonColors() {
        setBtnStyle(btnTunggal, selectedAcara.equals("TUNGGAL"));
        setBtnStyle(btnGanda, selectedAcara.equals("GANDA"));
        setBtnStyle(btnRegu, selectedAcara.equals("REGU"));
        setBtnStyle(btnSoloKreatif, selectedAcara.equals("SOLO KREATIF"));
    }

    private void updateJantinaButtonColors() {
        setBtnStyle(btnPutraSeni, selectedJantina.equals("PUTRA"));
        setBtnStyle(btnPutriSeni, selectedJantina.equals("PUTRI"));
    }

    private void setBtnStyle(MaterialButton btn, boolean isSelected) {
        if (isSelected) {
            btn.setBackgroundColor(Color.parseColor("#00E676"));
            btn.setTextColor(Color.parseColor("#000000"));
        } else {
            btn.setBackgroundColor(Color.TRANSPARENT);
            btn.setTextColor(Color.parseColor("#00E676"));
        }
    }

    private void updateHasilKategoriText() {
        String usia = spinnerUsiaSeni.getSelectedItem() != null ? spinnerUsiaSeni.getSelectedItem().toString() : "";
        tvHasilKategoriAcara.setText(selectedAcara + " • " + selectedJantina + " • " + usia);
    }

    private void simpanAtletSeniKeFirebase() {
        String nama = etNamaPesilatSeni.getText().toString().trim();
        String kontinjen = etKontinjenSeni.getText().toString().trim();
        String usia = spinnerUsiaSeni.getSelectedItem().toString();

        if (nama.isEmpty()) {
            etNamaPesilatSeni.setError("Sila masukkan nama pesilat");
            return;
        }

        String key = mDatabase.push().getKey();

        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", key);
        dataMap.put("nama", nama);
        dataMap.put("kontinjen", kontinjen);
        dataMap.put("acara", selectedAcara);
        dataMap.put("jantina", selectedJantina);
        dataMap.put("usia", usia);

        if (key != null) {
            mDatabase.child(key).setValue(dataMap)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Atlet Seni Berjaya Didaftarkan!", Toast.LENGTH_SHORT).show();
                        etNamaPesilatSeni.setText("");
                        etKontinjenSeni.setText("");
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private void loadDataAtletSeniFromFirebase() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int countTotal = 0;
                int countPutra = 0;
                int countPutri = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    countTotal++;
                    String jantina = ds.child("jantina").getValue(String.class);
                    if ("PUTRA".equalsIgnoreCase(jantina)) countPutra++;
                    else if ("PUTRI".equalsIgnoreCase(jantina)) countPutri++;
                }

                // Kemaskini statistik ringkasan
                tvTotalAtletSeni.setText(String.valueOf(countTotal));
                tvTotalPutraSeni.setText(String.valueOf(countPutra));
                tvTotalPutriSeni.setText(String.valueOf(countPutri));
                tvTotalKontinjenSeni.setText(String.valueOf(countTotal > 0 ? 1 : 0));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatSeniDataAtletActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}