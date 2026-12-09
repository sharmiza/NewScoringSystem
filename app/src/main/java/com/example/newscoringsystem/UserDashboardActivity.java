package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView tvDashboardTitle, tvActiveArenaCount, tvLiveMatchCount, tvAnnouncements;
    private MaterialButton btnPilihPeranan, btnBackToInfo;
    private MaterialCardView cardPilihPeranan;

    private DatabaseReference mDatabase;
    private ValueEventListener mDashboardListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // Firebase Realtime Database Instance
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Bind Views
        tvDashboardTitle = findViewById(R.id.tvDashboardTitle);
        tvActiveArenaCount = findViewById(R.id.tvActiveArenaCount);
        tvLiveMatchCount = findViewById(R.id.tvLiveMatchCount);
        tvAnnouncements = findViewById(R.id.tvAnnouncements);
        btnPilihPeranan = findViewById(R.id.btnPilihPeranan);
        btnBackToInfo = findViewById(R.id.btnBackToInfo);
        cardPilihPeranan = findViewById(R.id.cardPilihPeranan);

        // Load competition title and live match summary
        fetchDashboardData();

        // Navigate to "Pilih Peranan" Screen
        btnPilihPeranan.setOnClickListener(v -> openPilihPeranan());
        cardPilihPeranan.setOnClickListener(v -> openPilihPeranan());

        // Back to Competition Info Screen
        btnBackToInfo.setOnClickListener(v -> finish());
    }

    private void fetchDashboardData() {
        mDashboardListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Fetch Competition Name
                if (snapshot.child("competitions").child("current").exists()) {
                    String compName = snapshot.child("competitions").child("current")
                            .child("name").getValue(String.class);
                    tvDashboardTitle.setText(compName != null ? compName : "Papan Pemuka Silat");

                    String notes = snapshot.child("competitions").child("current")
                            .child("notes").getValue(String.class);
                    tvAnnouncements.setText(notes != null ? notes : "Tiada pengumuman khas.");
                }

                // Fetch Active Arenas Count
                long arenaCount = snapshot.child("arenas").getChildrenCount();
                tvActiveArenaCount.setText(String.valueOf(arenaCount > 0 ? arenaCount : 0));

                // Fetch Live Matches Count
                long liveMatches = 0;
                if (snapshot.child("matches").exists()) {
                    for (DataSnapshot matchSnap : snapshot.child("matches").getChildren()) {
                        String status = matchSnap.child("status").getValue(String.class);
                        if ("ONGOING".equalsIgnoreCase(status) || "LIVE".equalsIgnoreCase(status)) {
                            liveMatches++;
                        }
                    }
                }
                tvLiveMatchCount.setText(String.valueOf(liveMatches));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UserDashboardActivity.this, "Ralat data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        mDatabase.addValueEventListener(mDashboardListener);
    }

    private void openPilihPeranan() {
        Intent intent = new Intent(UserDashboardActivity.this, PilihPerananActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mDashboardListener != null) {
            mDatabase.removeEventListener(mDashboardListener);
        }
    }
}