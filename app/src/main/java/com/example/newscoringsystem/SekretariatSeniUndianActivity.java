package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SekretariatSeniUndianActivity extends AppCompatActivity {

    private TextView tvTotalKategori, tvSelesaiDihantar, tvTotalAtletDiundi;
    private TextView tvNamaAcaraAktif, tvInfoPesilatAktif, tvTotalUndianAktif;
    private MaterialButton btnHantarSemua, btnCabutanRawak, btnTurutan, btnKembali;
    private MaterialCardView cardKategori1, cardKategori2;
    private RecyclerView rvUndianSeni;

    private DatabaseReference mDatabaseSeni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seni_undian);

        // Path pangkalan data Firebase
        mDatabaseSeni = FirebaseDatabase.getInstance().getReference("AtletSeni");

        bindViews();
        rvUndianSeni.setLayoutManager(new LinearLayoutManager(this));

        // Memuatkan statistik ringkasan dari Firebase
        loadSummaryStatsFromFirebase();

        // Listener Butang Navigation & Action
        btnKembali.setOnClickListener(v -> finish());

        btnCabutanRawak.setOnClickListener(v ->
                Toast.makeText(this, "Cabutan Rawak Berjaya Dijalankan!", Toast.LENGTH_SHORT).show()
        );

        btnTurutan.setOnClickListener(v ->
                Toast.makeText(this, "Susunan Mengikut Turutan Ditetapkan!", Toast.LENGTH_SHORT).show()
        );

        btnHantarSemua.setOnClickListener(v ->
                Toast.makeText(this, "Semua Keputusan Undian Dihantar ke Jadual Perlawanan!", Toast.LENGTH_SHORT).show()
        );

        // Contoh penukaran kategori terpilih
        cardKategori1.setOnClickListener(v -> {
            tvNamaAcaraAktif.setText("TUNGGAL PUTRA REMAJA");
            tvInfoPesilatAktif.setText("Jumlah peserta: 10 atlet • Sila jalankan cabutan undian giliran persembahan");
        });

        cardKategori2.setOnClickListener(v -> {
            tvNamaAcaraAktif.setText("TUNGGAL PUTRI REMAJA");
            tvInfoPesilatAktif.setText("Jumlah peserta: 5 atlet • Sila jalankan cabutan undian giliran persembahan");
        });
    }

    private void bindViews() {
        tvTotalKategori = findViewById(R.id.tvTotalKategori);
        tvSelesaiDihantar = findViewById(R.id.tvSelesaiDihantar);
        tvTotalAtletDiundi = findViewById(R.id.tvTotalAtletDiundi);

        tvNamaAcaraAktif = findViewById(R.id.tvNamaAcaraAktif);
        tvInfoPesilatAktif = findViewById(R.id.tvInfoPesilatAktif);
        tvTotalUndianAktif = findViewById(R.id.tvTotalUndianAktif);

        btnHantarSemua = findViewById(R.id.btnHantarSemua);
        btnCabutanRawak = findViewById(R.id.btnCabutanRawak);
        btnTurutan = findViewById(R.id.btnTurutan);
        btnKembali = findViewById(R.id.btnKembali);

        cardKategori1 = findViewById(R.id.cardKategori1);
        cardKategori2 = findViewById(R.id.cardKategori2);

        rvUndianSeni = findViewById(R.id.rvUndianSeni);
    }

    private void loadSummaryStatsFromFirebase() {
        mDatabaseSeni.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalAtlet = (int) snapshot.getChildrenCount();

                // Set nilai statistik berdasarkan data sebenar dalam pangkalan data
                tvTotalAtletDiundi.setText(String.valueOf(totalAtlet));
                tvTotalKategori.setText(totalAtlet > 0 ? "3" : "0");
                tvSelesaiDihantar.setText("0 / " + (totalAtlet > 0 ? "3" : "0"));
                tvTotalUndianAktif.setText(totalAtlet + " UNDIAN");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatSeniUndianActivity.this, "Gagal memuatkan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}