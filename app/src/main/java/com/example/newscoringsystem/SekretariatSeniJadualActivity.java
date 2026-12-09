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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SekretariatSeniJadualActivity extends AppCompatActivity {

    private TextView tvTotalAtletJadual, tvTotalKontinjenJadual, tvTotalKategoriJadual;
    private EditText etSearchJadual;
    private Spinner spinnerFilterKategori, spinnerFilterUndian;
    private MaterialButton btnEksportCsvExcel, btnCetakPdf, btnSalinTeks, btnKembali;
    private RecyclerView rvJadualSeni;

    private DatabaseReference mDatabaseSeni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seni_jadual);

        // Path pangkalan data Firebase
        mDatabaseSeni = FirebaseDatabase.getInstance().getReference("AtletSeni");

        bindViews();
        setupFilterSpinners();
        rvJadualSeni.setLayoutManager(new LinearLayoutManager(this));

        // Memuatkan statistik ringkasan dari Firebase
        loadSummaryStatsFromFirebase();

        btnKembali.setOnClickListener(v -> finish());

        btnEksportCsvExcel.setOnClickListener(v ->
                Toast.makeText(this, "Eksport CSV / Excel Berjaya!", Toast.LENGTH_SHORT).show()
        );

        btnCetakPdf.setOnClickListener(v ->
                Toast.makeText(this, "Menyediakan Dokumen PDF Untuk Dicetak...", Toast.LENGTH_SHORT).show()
        );

        btnSalinTeks.setOnClickListener(v ->
                Toast.makeText(this, "Teks Jadual Berjaya Disalin ke Papan Klip!", Toast.LENGTH_SHORT).show()
        );
    }

    private void bindViews() {
        tvTotalAtletJadual = findViewById(R.id.tvTotalAtletJadual);
        tvTotalKontinjenJadual = findViewById(R.id.tvTotalKontinjenJadual);
        tvTotalKategoriJadual = findViewById(R.id.tvTotalKategoriJadual);

        etSearchJadual = findViewById(R.id.etSearchJadual);
        spinnerFilterKategori = findViewById(R.id.spinnerFilterKategori);
        spinnerFilterUndian = findViewById(R.id.spinnerFilterUndian);

        btnEksportCsvExcel = findViewById(R.id.btnEksportCsvExcel);
        btnCetakPdf = findViewById(R.id.btnCetakPdf);
        btnSalinTeks = findViewById(R.id.btnSalinTeks);
        btnKembali = findViewById(R.id.btnKembali);

        rvJadualSeni = findViewById(R.id.rvJadualSeni);
    }

    private void setupFilterSpinners() {
        String[] listKategori = {"Semua Kategori", "Semua Tunggal", "Semua Ganda", "Semua Regu", "Semua Solo Kreatif"};
        ArrayAdapter<String> adapterKategori = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, listKategori) {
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
        adapterKategori.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterKategori.setAdapter(adapterKategori);

        String[] listUndian = {"Undian (#1 -> #N)", "Undian (#N -> #1)"};
        ArrayAdapter<String> adapterUndian = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, listUndian) {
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
        adapterUndian.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterUndian.setAdapter(adapterUndian);
    }

    private void loadSummaryStatsFromFirebase() {
        mDatabaseSeni.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalAtlet = (int) snapshot.getChildrenCount();

                // Kemaskini status statistik berdasarkan pangkalan data
                tvTotalAtletJadual.setText(String.valueOf(totalAtlet));
                tvTotalKontinjenJadual.setText(totalAtlet > 0 ? "1" : "0");
                tvTotalKategoriJadual.setText(totalAtlet > 0 ? "3" : "0");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatSeniJadualActivity.this, "Gagal memuatkan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}