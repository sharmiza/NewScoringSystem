package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class PengesahanSenjataActivity extends AppCompatActivity {

    private EditText etNoUndian, etKontinjen, etNamaPesilat1, etNamaPesilat2;
    private EditText etUkuranGolok, etUkuranRotan;
    private EditText etNamaSenjataCustom, etJumlahJatuh, etSinopsis, etKetuaPasukan;
    private CheckBox cbGolokSah, cbRotanSah;
    private MaterialButtonToggleGroup toggleKategoriGroup, toggleJantina;
    private MaterialButton btnModeUkuran, btnModeDeskripsi, btnPutra, btnPutri;
    private MaterialButton btnSimpanPengesahan, btnKembali;
    private LinearLayout layoutUkuranSenjata, layoutDeskripsiSenjata;

    private DatabaseReference mDatabase;
    private boolean isUkuranMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengesahan_senjata);

        // Reference Firebase Database
        mDatabase = FirebaseDatabase.getInstance().getReference("PengesahanSenjata");

        bindViews();
        setupToggleListeners();

        btnKembali.setOnClickListener(v -> finish());
        btnSimpanPengesahan.setOnClickListener(v -> simpanPengesahanKeFirebase());
    }

    private void bindViews() {
        etNoUndian = findViewById(R.id.etNoUndian);
        etKontinjen = findViewById(R.id.etKontinjen);
        etNamaPesilat1 = findViewById(R.id.etNamaPesilat1);
        etNamaPesilat2 = findViewById(R.id.etNamaPesilat2);

        etUkuranGolok = findViewById(R.id.etUkuranGolok);
        etUkuranRotan = findViewById(R.id.etUkuranRotan);
        cbGolokSah = findViewById(R.id.cbGolokSah);
        cbRotanSah = findViewById(R.id.cbRotanSah);

        etNamaSenjataCustom = findViewById(R.id.etNamaSenjataCustom);
        etJumlahJatuh = findViewById(R.id.etJumlahJatuh);
        etSinopsis = findViewById(R.id.etSinopsis);
        etKetuaPasukan = findViewById(R.id.etKetuaPasukan);

        toggleKategoriGroup = findViewById(R.id.toggleKategoriGroup);
        toggleJantina = findViewById(R.id.toggleJantina);

        btnModeUkuran = findViewById(R.id.btnModeUkuran);
        btnModeDeskripsi = findViewById(R.id.btnModeDeskripsi);
        btnPutra = findViewById(R.id.btnPutra);
        btnPutri = findViewById(R.id.btnPutri);

        btnSimpanPengesahan = findViewById(R.id.btnSimpanPengesahan);
        btnKembali = findViewById(R.id.btnKembali);

        layoutUkuranSenjata = findViewById(R.id.layoutUkuranSenjata);
        layoutDeskripsiSenjata = findViewById(R.id.layoutDeskripsiSenjata);
    }

    private void setupToggleListeners() {
        // Switch antara Mode Ukuran vs Mode Deskripsi
        toggleKategoriGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnModeUkuran) {
                    isUkuranMode = true;
                    layoutUkuranSenjata.setVisibility(View.VISIBLE);
                    layoutDeskripsiSenjata.setVisibility(View.GONE);
                    updateButtonColor(btnModeUkuran, true);
                    updateButtonColor(btnModeDeskripsi, false);
                } else if (checkedId == R.id.btnModeDeskripsi) {
                    isUkuranMode = false;
                    layoutUkuranSenjata.setVisibility(View.GONE);
                    layoutDeskripsiSenjata.setVisibility(View.VISIBLE);
                    updateButtonColor(btnModeDeskripsi, true);
                    updateButtonColor(btnModeUkuran, false);
                }
            }
        });

        // Warna Lalai Mode
        updateButtonColor(btnModeUkuran, true);
        updateButtonColor(btnModeDeskripsi, false);

        // Switch Jantina
        toggleJantina.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnPutra) {
                    updateButtonColor(btnPutra, true);
                    updateButtonColor(btnPutri, false);
                } else if (checkedId == R.id.btnPutri) {
                    updateButtonColor(btnPutri, true);
                    updateButtonColor(btnPutra, false);
                }
            }
        });

        // Warna Lalai Jantina
        updateButtonColor(btnPutra, true);
        updateButtonColor(btnPutri, false);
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

    private void simpanPengesahanKeFirebase() {
        String noUndian = etNoUndian.getText().toString().trim();
        String kontinjen = etKontinjen.getText().toString().trim();
        String pesilat1 = etNamaPesilat1.getText().toString().trim();
        String pesilat2 = etNamaPesilat2.getText().toString().trim();
        String ketuaPasukan = etKetuaPasukan.getText().toString().trim();

        if (noUndian.isEmpty() || pesilat1.isEmpty()) {
            Toast.makeText(this, "Sila masukkan Nombor Undian dan Pesilat 1!", Toast.LENGTH_SHORT).show();
            return;
        }

        String jantina = toggleJantina.getCheckedButtonId() == R.id.btnPutra ? "PUTRA" : "PUTRI";
        String idKey = mDatabase.push().getKey();

        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", idKey);
        dataMap.put("noUndian", noUndian);
        dataMap.put("jantina", jantina);
        dataMap.put("kontinjen", kontinjen);
        dataMap.put("pesilat1", pesilat1);
        dataMap.put("pesilat2", pesilat2);
        dataMap.put("ketuaPasukan", ketuaPasukan);

        if (isUkuranMode) {
            dataMap.put("jenisBorang", "UKURAN_SENJATA");
            dataMap.put("ukuranGolok", etUkuranGolok.getText().toString().trim());
            dataMap.put("golokSah", cbGolokSah.isChecked());
            dataMap.put("ukuranRotan", etUkuranRotan.getText().toString().trim());
            dataMap.put("rotanSah", cbRotanSah.isChecked());
        } else {
            dataMap.put("jenisBorang", "DESKRIPSI_SOLO_KREATIF");
            dataMap.put("namaSenjataCustom", etNamaSenjataCustom.getText().toString().trim());
            dataMap.put("jumlahJatuh", etJumlahJatuh.getText().toString().trim());
            dataMap.put("sinopsis", etSinopsis.getText().toString().trim());
        }

        if (idKey != null) {
            mDatabase.child(idKey).setValue(dataMap)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Data Pengesahan Berjaya Disimpan!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }
}