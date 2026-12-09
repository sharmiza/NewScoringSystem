package com.example.newscoringsystem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SekretariatTandingActivity extends AppCompatActivity {

    // Komponen Kiri (Pendaftaran Manual)
    private EditText etName, etKontingen, etWeight;
    private MaterialButtonToggleGroup toggleJantina;
    private Spinner spinnerKategori, spinnerKelas;
    private MaterialButton btnKembali, btnTambahPesilat, btnSyncFirebase, btnImportExcel;

    // Komponen Kanan (Statistik & Senarai Atlet)
    private TextView tvJumlahAtlet, tvJumlahKontijen, tvJumlahPutra, tvJumlahPutri;
    private EditText etCariAtlet;
    private RecyclerView rvSenaraiAtlet;

    private DatabaseReference mDatabase;
    private List<ModelPesilat> senaraiPenuh = new ArrayList<>();
    private List<ModelPesilat> senaraiTapis = new ArrayList<>();
    private AdapterPesilat adapter;

    // Pelancar untuk memilih fail dari telefon/tablet
    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sekretariat_tanding);

        mDatabase = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();

        bindViews();
        setupSpinners();
        setupRecyclerView();
        setupFilePicker();

        View headerView = findViewById(R.id.headerLayout);
        HeaderNavigationHelper.setupHeader(this, headerView, 0);

        btnKembali.setOnClickListener(v -> finish());
        btnTambahPesilat.setOnClickListener(v -> TambahDataAtlet());
        btnImportExcel.setOnClickListener(v -> bukaPemilihFail());
        btnSyncFirebase.setOnClickListener(v -> {
            ambilDataDariFirebase();
            Toast.makeText(this, "Data Diselaraskan dengan Firebase!", Toast.LENGTH_SHORT).show();
        });

        // Fungsi Carian Atlet
        etCariAtlet.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tapisSenaraiAtlet(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Muat turun data dari Firebase sebaik sahaja skrin dibuka
        ambilDataDariFirebase();
    }

    private void bindViews() {
        etName = findViewById(R.id.etNamaPesilat);
        etKontingen = findViewById(R.id.etKontijen);
        etWeight = findViewById(R.id.etBerat);
        toggleJantina = findViewById(R.id.toggleJantina);

        spinnerKategori = findViewById(R.id.spinnerKategori);
        spinnerKelas = findViewById(R.id.spinnerKelas);
        btnKembali = findViewById(R.id.btnKembali);
        btnTambahPesilat = findViewById(R.id.btnTambahPesilat);
        btnSyncFirebase = findViewById(R.id.btnSyncFirebase);
        btnImportExcel = findViewById(R.id.btnImportExcel); // Pastikan ID sama di XML

        // Komponen Kanan
        tvJumlahAtlet = findViewById(R.id.tvTotalAtlet);
        tvJumlahKontijen = findViewById(R.id.tvTotalKontijen);
        tvJumlahPutra = findViewById(R.id.tvTotalPutra);
        tvJumlahPutri = findViewById(R.id.tvTotalPutri);
        etCariAtlet = findViewById(R.id.etSearchAtlet);
        rvSenaraiAtlet = findViewById(R.id.rvSenaraiAtlet);
    }

    private void setupRecyclerView() {
        rvSenaraiAtlet.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdapterPesilat(senaraiTapis);
        rvSenaraiAtlet.setAdapter(adapter);
    }

    private void TambahDataAtlet() {
        String name = etName.getText().toString().trim();
        String kontingen = etKontingen.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String kategori = spinnerKategori.getSelectedItem().toString();
        String kelas = spinnerKelas.getSelectedItem().toString();

        int checkedId = toggleJantina.getCheckedButtonId();
        if (name.isEmpty() || kontingen.isEmpty() || weightStr.isEmpty() || checkedId == View.NO_ID) {
            Toast.makeText(this, "Sila lengkapkan semua maklumat termasuk Putra/Putri!", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = (checkedId == R.id.btnPutra) ? "PUTRA" : "PUTRI";
        double weight = Double.parseDouble(weightStr);

        simpanKeFirebase(name, kontingen, gender, kategori, kelas, weight, true);
    }

    // Fungsi khas untuk simpan ke Firebase (digunakan oleh Daftar Manual & Import Excel)
    private void simpanKeFirebase(String name, String kontingen, String gender, String kategori, String kelas, double weight, boolean isManual) {
        String atletId = mDatabase.child("pesilat_tanding").push().getKey();

        Map<String, Object> dataAtlet = new HashMap<>();
        dataAtlet.put("name", name.toUpperCase());
        dataAtlet.put("kontingen", kontingen.toUpperCase());
        dataAtlet.put("gender", gender.toUpperCase());
        dataAtlet.put("kategori", kategori.toUpperCase());
        dataAtlet.put("kelas", kelas);
        dataAtlet.put("weight", weight);

        if (atletId != null) {
            mDatabase.child("pesilat_tanding").child(atletId).setValue(dataAtlet)
                    .addOnSuccessListener(aVoid -> {
                        if (isManual) {
                            Toast.makeText(this, "Pesilat Berjaya Ditambah!", Toast.LENGTH_SHORT).show();
                            etName.setText("");
                            etKontingen.setText("");
                            etWeight.setText("");
                            toggleJantina.clearChecked();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gagal simpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    // Membaca data secara langsung (Real-time) dari Firebase dan mengemas kini kotak TOTAL
    private void ambilDataDariFirebase() {
        mDatabase.child("pesilat_tanding").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                senaraiPenuh.clear();
                int jumlahPutra = 0;
                int jumlahPutri = 0;
                Set<String> senaraiKontijenUnik = new HashSet<>(); // Mengira bilangan kontijen tanpa bertindih

                for (DataSnapshot data : snapshot.getChildren()) {
                    ModelPesilat pesilat = data.getValue(ModelPesilat.class);
                    if (pesilat != null) {
                        pesilat.id = data.getKey();
                        senaraiPenuh.add(pesilat);

                        // Kira jantina
                        if ("PUTRA".equalsIgnoreCase(pesilat.gender)) {
                            jumlahPutra++;
                        } else if ("PUTRI".equalsIgnoreCase(pesilat.gender)) {
                            jumlahPutri++;
                        }

                        // Masukkan nama kontijen dalam Set (automatik buang nama sama)
                        if (pesilat.kontingen != null && !pesilat.kontingen.isEmpty()) {
                            senaraiKontijenUnik.add(pesilat.kontingen.trim().toUpperCase());
                        }
                    }
                }

                // Kemas kini 4 kotak statistik di bahagian atas kanan
                tvJumlahAtlet.setText(String.valueOf(senaraiPenuh.size()));
                tvJumlahKontijen.setText(String.valueOf(senaraiKontijenUnik.size()));
                tvJumlahPutra.setText(String.valueOf(jumlahPutra));
                tvJumlahPutri.setText(String.valueOf(jumlahPutri));

                // Paparkan dalam RecyclerView
                tapisSenaraiAtlet(etCariAtlet.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatTandingActivity.this, "Ralat Firebase: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Menapis senarai apabila pengguna menaip di kotak "Cari atlet..."
    private void tapisSenaraiAtlet(String kataKunci) {
        senaraiTapis.clear();
        if (kataKunci.isEmpty()) {
            senaraiTapis.addAll(senaraiPenuh);
        } else {
            String cari = kataKunci.toLowerCase();
            for (ModelPesilat p : senaraiPenuh) {
                if ((p.name != null && p.name.toLowerCase().contains(cari)) ||
                        (p.kontingen != null && p.kontingen.toLowerCase().contains(cari))) {
                    senaraiTapis.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void setupSpinners() {
        String[] kategori = {"DEWASA", "REMAJA", "PRA REMAJA", "USIA DINI"};
        spinnerKategori.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kategori));

        String[] kelas = {"KELAS A", "KELAS B", "KELAS C", "KELAS D", "KELAS E", "BEBAS"};
        spinnerKelas.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, kelas));
    }

    // --- BAHAGIAN IMPORT EXCEL (FORMAT CSV) ---

    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri fileUri = result.getData().getData();
                        if (fileUri != null) {
                            bacaFailCsvDanSimpan(fileUri);
                        }
                    }
                }
        );
    }

    private void bukaPemilihFail() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {"text/csv", "text/comma-separated-values", "application/vnd.ms-excel"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        filePickerLauncher.launch(Intent.createChooser(intent, "Pilih Fail Senarai Atlet (.csv)"));
    }

    private void bacaFailCsvDanSimpan(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String baris;
            int bilanganBerjaya = 0;
            boolean barisPertama = true;

            while ((baris = reader.readLine()) != null) {
                // Langkau baris pertama jika ia adalah Tajuk Kolum (Header)
                if (barisPertama) {
                    barisPertama = false;
                    if (baris.toLowerCase().contains("nama") || baris.toLowerCase().contains("name")) {
                        continue;
                    }
                }

                // Pecahkan data berdasarkan koma (,)
                String[] kolum = baris.split(",");
                if (kolum.length >= 6) {
                    String nama = kolum[0].trim();
                    String kontingen = kolum[1].trim();
                    String gender = kolum[2].trim();
                    String kategori = kolum[3].trim();
                    String kelas = kolum[4].trim();
                    double berat = 0.0;
                    try {
                        berat = Double.parseDouble(kolum[5].trim());
                    } catch (NumberFormatException ignored) {}

                    if (!nama.isEmpty()) {
                        simpanKeFirebase(nama, kontingen, gender, kategori, kelas, berat, false);
                        bilanganBerjaya++;
                    }
                }
            }
            reader.close();
            Toast.makeText(this, "Berjaya import " + bilanganBerjaya + " orang atlet!", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "Gagal membaca fail: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}