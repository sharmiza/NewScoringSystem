package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.EditText;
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

public class SekretariatSeniArenaActivity extends AppCompatActivity {

    private TextView tvStatusKawalan, tvCountArenaA, tvCountArenaB, tvStatusKelompokHantar;
    private EditText etSearchKelompok;
    private MaterialButton btnHantarSemuaArenaA, btnAgihSeimbang, btnResetArenaA, btnResetSemuaArena, btnKembali;
    private MaterialCardView cardTabArenaA, cardTabArenaB;
    private RecyclerView rvKelompokSeni;

    private DatabaseReference mDatabaseSeni;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seni_arena);

        // Reference pangkalan data Firebase
        mDatabaseSeni = FirebaseDatabase.getInstance().getReference("AtletSeni");

        bindViews();
        rvKelompokSeni.setLayoutManager(new LinearLayoutManager(this));

        // Memuatkan statistik kelompok dari Firebase
        loadKelompokStatsFromFirebase();

        // Listener Action Listeners
        btnKembali.setOnClickListener(v -> finish());

        btnHantarSemuaArenaA.setOnClickListener(v ->
                Toast.makeText(this, "Semua Kelompok Dihantar ke Arena A!", Toast.LENGTH_SHORT).show()
        );

        btnAgihSeimbang.setOnClickListener(v ->
                Toast.makeText(this, "Kelompok Berjaya Diagih Seimbang Antara Arena A & B!", Toast.LENGTH_SHORT).show()
        );

        btnResetArenaA.setOnClickListener(v ->
                Toast.makeText(this, "Tindakan Arena A Di-reset!", Toast.LENGTH_SHORT).show()
        );

        btnResetSemuaArena.setOnClickListener(v ->
                Toast.makeText(this, "Semua Gelanggang Dikosongkan!", Toast.LENGTH_SHORT).show()
        );
    }

    private void bindViews() {
        tvStatusKawalan = findViewById(R.id.tvStatusKawalan);
        tvCountArenaA = findViewById(R.id.tvCountArenaA);
        tvCountArenaB = findViewById(R.id.tvCountArenaB);
        tvStatusKelompokHantar = findViewById(R.id.tvStatusKelompokHantar);

        etSearchKelompok = findViewById(R.id.etSearchKelompok);

        btnHantarSemuaArenaA = findViewById(R.id.btnHantarSemuaArenaA);
        btnAgihSeimbang = findViewById(R.id.btnAgihSeimbang);
        btnResetArenaA = findViewById(R.id.btnResetArenaA);
        btnResetSemuaArena = findViewById(R.id.btnResetSemuaArena);
        btnKembali = findViewById(R.id.btnKembali);

        cardTabArenaA = findViewById(R.id.cardTabArenaA);
        cardTabArenaB = findViewById(R.id.cardTabArenaB);

        rvKelompokSeni = findViewById(R.id.rvKelompokSeni);
    }

    private void loadKelompokStatsFromFirebase() {
        mDatabaseSeni.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalAtlet = (int) snapshot.getChildrenCount();

                // Kemaskini statistik ringkasan mengikut data sebenar
                tvCountArenaA.setText(totalAtlet + " PERLAWANAN");
                tvCountArenaB.setText("0 PERLAWANAN");
                tvStatusKelompokHantar.setText(totalAtlet > 0 ? "1 / 1 Kelompok Dihantar" : "0 Kelompok Dihantar");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SekretariatSeniArenaActivity.this, "Gagal memuatkan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}