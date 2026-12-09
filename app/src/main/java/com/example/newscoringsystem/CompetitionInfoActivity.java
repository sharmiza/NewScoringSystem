package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CompetitionInfoActivity extends AppCompatActivity {

    private TextView tvCompName, tvVenue, tvDates, tvOrganizer, tvNotes;
    private MaterialButton btnMainDashboard;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_competition_info);

        // 1. Hubungkan ke pangkalan data Firebase
        mDatabase = FirebaseDatabase.getInstance().getReference("AdminSettings").child("CompetitionInfo");

        bindViews();

        // 2. Baca data secara Realtime dari Firebase
        loadCompetitionDataFromFirebase();

        // 3. Navigasi ke Main Dashboard
        btnMainDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(CompetitionInfoActivity.this, PilihPerananActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void bindViews() {
        tvCompName = findViewById(R.id.tvCompName);
        tvVenue = findViewById(R.id.tvVenue);
        tvDates = findViewById(R.id.tvDates);
        tvOrganizer = findViewById(R.id.tvOrganizer);
        tvNotes = findViewById(R.id.tvNotes);
        btnMainDashboard = findViewById(R.id.btnMainDashboard);
    }

    private void loadCompetitionDataFromFirebase() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Ambil nilai dari Firebase berdasarkan kunci (Key)
                    String nama = snapshot.child("namaKejohanan").getValue(String.class);
                    String lokasi = snapshot.child("lokasiKejohanan").getValue(String.class);
                    String tarikh = snapshot.child("tarikhKejohanan").getValue(String.class);
                    String penganjur = snapshot.child("penganjur").getValue(String.class);
                    String notis = snapshot.child("notis").getValue(String.class);

                    // Setkan nilai ke dalam TextView XML
                    tvCompName.setText(nama != null ? nama : "Terdapat Pertandingan Aktif");
                    tvVenue.setText(lokasi != null ? lokasi : "--");
                    tvDates.setText(tarikh != null ? tarikh : "--");
                    tvOrganizer.setText(penganjur != null ? penganjur : "--");
                    tvNotes.setText(notis != null ? notis : "--");
                } else {
                    tvCompName.setText("Waiting for Admin to set competition...");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CompetitionInfoActivity.this, "Gagal memuatkan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}