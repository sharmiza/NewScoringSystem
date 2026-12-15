package com.example.newscoringsystem;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.newscoringsystem.AdapterArenaMatch;
import com.example.newscoringsystem.ModelMatch;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TandingArenaActivity extends AppCompatActivity {

    private Button btnArenaA, btnArenaB;
    private TextView tvTelemetryTitle, tvTelemetryStatus, tvTelemetryContent;
    private TextView tvCountQueued, tvCountActive, tvCountCompleted;
    private RecyclerView rvQueued, rvActive, rvCompleted;

    private AdapterArenaMatch queuedAdapter, activeAdapter, completedAdapter;
    private List<ModelMatch> queuedList = new ArrayList<>();
    private List<ModelMatch> activeList = new ArrayList<>();
    private List<ModelMatch> completedList = new ArrayList<>();

    private String selectedArena = "ARENA A"; // Default
    private DatabaseReference dbRef;
    private ValueEventListener matchesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding_arena);

        dbRef = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();

        initViews();
        setupRecyclerViews();
        setupArenaButtons();

        // Muatkan data untuk ARENA A secara lalai
        loadMatchesForArena(selectedArena);
    }

    private void initViews() {
        btnArenaA = findViewById(R.id.btnArenaA);
        btnArenaB = findViewById(R.id.btnArenaB);

        tvTelemetryTitle = findViewById(R.id.tvTelemetryTitle);
        tvTelemetryStatus = findViewById(R.id.tvTelemetryStatus);
        tvTelemetryContent = findViewById(R.id.tvTelemetryContent);

        tvCountQueued = findViewById(R.id.tvCountQueued);
        tvCountActive = findViewById(R.id.tvCountActive);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);

        rvQueued = findViewById(R.id.rvQueued);
        rvActive = findViewById(R.id.rvActive);
        rvCompleted = findViewById(R.id.rvCompleted);
    }

    private void setupRecyclerViews() {
        rvQueued.setLayoutManager(new LinearLayoutManager(this));
        rvActive.setLayoutManager(new LinearLayoutManager(this));
        rvCompleted.setLayoutManager(new LinearLayoutManager(this));

        queuedAdapter = new AdapterArenaMatch(queuedList, this::sendMatchToArena);
        activeAdapter = new AdapterArenaMatch(activeList, null);
        completedAdapter = new AdapterArenaMatch(completedList, null);

        rvQueued.setAdapter(queuedAdapter);
        rvActive.setAdapter(activeAdapter);
        rvCompleted.setAdapter(completedAdapter);
    }

    private void setupArenaButtons() {
        btnArenaA.setOnClickListener(v -> {
            selectedArena = "ARENA A";
            updateArenaButtonUI();
            loadMatchesForArena(selectedArena);
        });

        btnArenaB.setOnClickListener(v -> {
            selectedArena = "ARENA B";
            updateArenaButtonUI();
            loadMatchesForArena(selectedArena);
        });
    }

    private void updateArenaButtonUI() {
        if ("ARENA A".equals(selectedArena)) {
            btnArenaA.setBackgroundColor(Color.parseColor("#F59E0B"));
            btnArenaA.setTextColor(Color.BLACK);
            btnArenaB.setBackgroundColor(Color.parseColor("#1E293B"));
            btnArenaB.setTextColor(Color.WHITE);
        } else {
            btnArenaB.setBackgroundColor(Color.parseColor("#F59E0B"));
            btnArenaB.setTextColor(Color.BLACK);
            btnArenaA.setBackgroundColor(Color.parseColor("#1E293B"));
            btnArenaA.setTextColor(Color.WHITE);
        }
        tvTelemetryTitle.setText(selectedArena + " (LIVE TELEMETRY)");
    }

    /**
     * Ambil senarai giliran pertandingan dari nod 'matches' (hasil undian automatik)
     * dan asingkan kepada 3 kotak berdasarkan status secara real-time.
     */
    private void loadMatchesForArena(String arenaName) {
        if (matchesListener != null) {
            dbRef.child("jadual_tanding").removeEventListener(matchesListener);
        }

        matchesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                queuedList.clear();
                activeList.clear();
                completedList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {

                    ModelMatch match = new ModelMatch();

                    match.setMatchId(data.getKey());

                    match.setMatchNumber(
                            String.valueOf(data.child("noPerlawanan").getValue())
                    );

                    match.setCategory(
                            data.child("kelas").getValue(String.class) + " " +
                                    data.child("jantina").getValue(String.class) + " " +
                                    data.child("kategori").getValue(String.class)
                    );

                    match.setArena(data.child("arena").getValue(String.class));

                    match.setRedName(data.child("namaMerah").getValue(String.class));

                    match.setRedContingent(data.child("kontingenMerah").getValue(String.class));

                    match.setBlueName(data.child("namaBiru").getValue(String.class));

                    match.setBlueContingent(data.child("kontingenBiru").getValue(String.class));

                    String status = data.child("status").getValue(String.class);

                    match.setStatus(status != null ? status : "QUEUED");

                    match.setWinner(data.child("winner").getValue(String.class));

                    if (match != null && arenaName.equalsIgnoreCase(match.getArena())) {
                        switch (match.getStatus()) {
                            case "QUEUED":
                                queuedList.add(match);
                                break;
                            case "ACTIVE":
                                activeList.add(match);
                                break;
                            case "COMPLETED":
                                completedList.add(match);
                                break;
                        }
                    }
                }

                // Kemas kini UI & Kaunter
                queuedAdapter.notifyDataSetChanged();
                activeAdapter.notifyDataSetChanged();
                completedAdapter.notifyDataSetChanged();

                tvCountQueued.setText(String.valueOf(queuedList.size()));
                tvCountActive.setText(String.valueOf(activeList.size()));
                tvCountCompleted.setText(String.valueOf(completedList.size()));

                updateLiveTelemetryBanner();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TandingArenaActivity.this, "Ralat pangkalan data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        dbRef.child("jadual_tanding").addValueEventListener(matchesListener);
    }

    /**
     * Kemas kini kotak Live Telemetry di bahagian atas
     */
    private void updateLiveTelemetryBanner() {
        if (!activeList.isEmpty()) {
            ModelMatch liveMatch = activeList.get(0);
            tvTelemetryStatus.setText("LIVE");
            tvTelemetryStatus.setTextColor(Color.parseColor("#10B981"));
            tvTelemetryContent.setText("NO PERLAWANAN " + liveMatch.getMatchNumber() + " (" + liveMatch.getCategory() + ")\n"
                    + "[MERAH] " + liveMatch.getRedName() + " (" + liveMatch.getRedContingent() + ")  VS  "
                    + "[BIRU] " + liveMatch.getBlueName() + " (" + liveMatch.getBlueContingent() + ")");
            tvTelemetryContent.setTextColor(Color.WHITE);
        } else {
            tvTelemetryStatus.setText("IDLE");
            tvTelemetryStatus.setTextColor(Color.parseColor("#94A3B8"));
            tvTelemetryContent.setText("Arena kini dalam mod persediaan / rehat.");
            tvTelemetryContent.setTextColor(Color.parseColor("#64748B"));
        }
    }

    /**
     * Dipanggil apabila butang "HANTAR KE ARENA" ditekan.
     * Menghantar data ke Firebase active_arenas supaya semua 5 Activity menerima data serentak.
     */
    private void sendMatchToArena(ModelMatch match) {
        // 1. Halang penghantaran jika masih ada perlawanan aktif di arena tersebut
        if (!activeList.isEmpty()) {
            Toast.makeText(this, "Sila tamatkan perlawanan aktif di " + selectedArena + " terlebih dahulu!", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Tukar status perlawanan kepada ACTIVE dalam senarai matches
        dbRef.child("jadual_tanding").child(match.getMatchId()).child("status").setValue("ACTIVE");

        // 3. Hantar paket data lengkap ke active_arenas/{selectedArena} untuk dibaca oleh 5 Activity lain
        Map<String, Object> activePayload = new HashMap<>();
        activePayload.put("matchId", match.getMatchId());
        activePayload.put("matchNumber", match.getMatchNumber());
        activePayload.put("category", match.getCategory());
        activePayload.put("redName", match.getRedName());
        activePayload.put("redContingent", match.getRedContingent());
        activePayload.put("blueName", match.getBlueName());
        activePayload.put("blueContingent", match.getBlueContingent());
        activePayload.put("status", "LIVE");

        dbRef.child("active_arenas").child(selectedArena).setValue(activePayload)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Perlawanan #" + match.getMatchNumber() + " berjaya dihantar ke " + selectedArena, Toast.LENGTH_SHORT).show();

                    // Pilihan Tambahan: Jika semua 5 modul juga boleh dibuka terus dari peranti ini melalui Intent
                    broadcastDataViaIntent(match);
                });
    }

    /**
     * Menghantar data melalui Intent/Broadcast sebagai sokongan tambahan jika menggunakan modul lokal
     */
    private void broadcastDataViaIntent(ModelMatch match) {
        Intent intent = new Intent("com.example.newscoringsystem.MATCH_DISPATCHED");
        intent.putExtra("ARENA", selectedArena);
        intent.putExtra("MATCH_ID", match.getMatchId());
        intent.putExtra("MATCH_NUMBER", match.getMatchNumber());
        intent.putExtra("CATEGORY", match.getCategory());
        intent.putExtra("RED_NAME", match.getRedName());
        intent.putExtra("RED_CONTINGENT", match.getRedContingent());
        intent.putExtra("BLUE_NAME", match.getBlueName());
        intent.putExtra("BLUE_CONTINGENT", match.getBlueContingent());
        sendBroadcast(intent);
    }
}