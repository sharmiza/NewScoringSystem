package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TandingKetuaPertandinganActivity extends AppCompatActivity {

    // Header Views
    private MaterialButton btnKembali;
    private TextView tvModeJuriBadge, tvMatchSubInfo;
    private TextView tvHeaderSkorMerah, tvHeaderSkorBiru, tvHeaderTimer, tvHeaderBabak;
    private TextView btnFilter3Juri, btnFilter5Juri;
    private TextView btnFilterSemua, btnFilterB1, btnFilterB2, btnFilterB3;
    private TextView tvRedFilterLabel, tvBlueFilterLabel;

    // Red Log & Stat Views
    private TextView tvRedLogJ1, tvRedLogJ2, tvRedLogJ3, tvRedLogJ4, tvRedLogJ5, tvRedLogDewan;
    private TextView tvRedStatJ1, tvRedStatJ2, tvRedStatJ3, tvRedStatJ4, tvRedStatJ5, tvRedStatDewan;
    private LinearLayout rowRedJ4, rowRedJ5;

    // Blue Log & Stat Views
    private TextView tvBlueLogJ1, tvBlueLogJ2, tvBlueLogJ3, tvBlueLogJ4, tvBlueLogJ5, tvBlueLogDewan;
    private TextView tvBlueStatJ1, tvBlueStatJ2, tvBlueStatJ3, tvBlueStatJ4, tvBlueStatJ5, tvBlueStatDewan;
    private LinearLayout rowBlueJ4, rowBlueJ5;

    private DatabaseReference mMatchRef;
    private String currentArena = "ARENA A";
    private int selectedRoundFilter = 0; // 0 = Semua, 1 = B1, 2 = B2, 3 = B3
    private int activeRound = 1;

    // Simpan sejarah log serangan & dewan sepanjang perlawanan
    public static class LogEntry {
        public String actor;   // "J1", "J2", "J3", "J4", "J5", "DEWAN"
        public String corner;  // "RED" atau "BLUE"
        public String label;   // Contoh: "1", "2", "3", "/B1", "/T1", "/P1", "/J"
        public int points;     // 1, 2, 3, -1, -2, -5, -10, 0
        public int round;      // 1, 2, 3
        public boolean isPenaltyOrSlash;

        public LogEntry() {}

        public LogEntry(String actor, String corner, String label, int points, int round, boolean isPenaltyOrSlash) {
            this.actor = actor;
            this.corner = corner;
            this.label = label;
            this.points = points;
            this.round = round;
            this.isPenaltyOrSlash = isPenaltyOrSlash;
        }
    }

    private final List<LogEntry> allLogs = new ArrayList<>();
    private final long[] lastVoteTimestamp = new long[6]; // Indeks 1..5 untuk J1..J5

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tandingketuapertandingan);

        String arenaDariIntent = getIntent().getStringExtra("EXTRA_ARENA");

        if (arenaDariIntent != null && !arenaDariIntent.trim().isEmpty()) {
            currentArena = arenaDariIntent.trim();
        }

        // [DIUBAH] Sambungan Firebase mengikut arena
        mMatchRef = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("active_arenas").child(currentArena);

        bindViews();
        setupFilterButtons();
        listenToRealTimeData();
    }

    private void bindViews() {
        btnKembali = findViewById(R.id.btnKembali);
        tvModeJuriBadge = findViewById(R.id.tvModeJuriBadge);
        tvMatchSubInfo = findViewById(R.id.tvMatchSubInfo);

        tvHeaderSkorMerah = findViewById(R.id.tvHeaderSkorMerah);
        tvHeaderSkorBiru = findViewById(R.id.tvHeaderSkorBiru);
        tvHeaderTimer = findViewById(R.id.tvHeaderTimer);
        tvHeaderBabak = findViewById(R.id.tvHeaderBabak);

        btnFilter3Juri = findViewById(R.id.btnFilter3Juri);
        btnFilter5Juri = findViewById(R.id.btnFilter5Juri);
        btnFilterSemua = findViewById(R.id.btnFilterSemua);
        btnFilterB1 = findViewById(R.id.btnFilterB1);
        btnFilterB2 = findViewById(R.id.btnFilterB2);
        btnFilterB3 = findViewById(R.id.btnFilterB3);

        tvRedFilterLabel = findViewById(R.id.tvRedFilterLabel);
        tvBlueFilterLabel = findViewById(R.id.tvBlueFilterLabel);

        // Red Views
        tvRedLogJ1 = findViewById(R.id.tvRedLogJ1);
        tvRedLogJ2 = findViewById(R.id.tvRedLogJ2);
        tvRedLogJ3 = findViewById(R.id.tvRedLogJ3);
        tvRedLogJ4 = findViewById(R.id.tvRedLogJ4);
        tvRedLogJ5 = findViewById(R.id.tvRedLogJ5);
        tvRedLogDewan = findViewById(R.id.tvRedLogDewan);

        tvRedStatJ1 = findViewById(R.id.tvRedStatJ1);
        tvRedStatJ2 = findViewById(R.id.tvRedStatJ2);
        tvRedStatJ3 = findViewById(R.id.tvRedStatJ3);
        tvRedStatJ4 = findViewById(R.id.tvRedStatJ4);
        tvRedStatJ5 = findViewById(R.id.tvRedStatJ5);
        tvRedStatDewan = findViewById(R.id.tvRedStatDewan);

        rowRedJ4 = findViewById(R.id.rowRedJ4);
        rowRedJ5 = findViewById(R.id.rowRedJ5);

        // Blue Views
        tvBlueLogJ1 = findViewById(R.id.tvBlueLogJ1);
        tvBlueLogJ2 = findViewById(R.id.tvBlueLogJ2);
        tvBlueLogJ3 = findViewById(R.id.tvBlueLogJ3);
        tvBlueLogJ4 = findViewById(R.id.tvBlueLogJ4);
        tvBlueLogJ5 = findViewById(R.id.tvBlueLogJ5);
        tvBlueLogDewan = findViewById(R.id.tvBlueLogDewan);

        tvBlueStatJ1 = findViewById(R.id.tvBlueStatJ1);
        tvBlueStatJ2 = findViewById(R.id.tvBlueStatJ2);
        tvBlueStatJ3 = findViewById(R.id.tvBlueStatJ3);
        tvBlueStatJ4 = findViewById(R.id.tvBlueStatJ4);
        tvBlueStatJ5 = findViewById(R.id.tvBlueStatJ5);
        tvBlueStatDewan = findViewById(R.id.tvBlueStatDewan);

        rowBlueJ4 = findViewById(R.id.rowBlueJ4);
        rowBlueJ5 = findViewById(R.id.rowBlueJ5);

        btnKembali.setOnClickListener(v -> finish());
    }

    private void setupFilterButtons() {
        // Tukar mod paparan 3 Juri vs 5 Juri
        btnFilter3Juri.setOnClickListener(v -> {
            btnFilter3Juri.setBackgroundColor(Color.parseColor("#10B981"));
            btnFilter3Juri.setTextColor(Color.WHITE);
            btnFilter5Juri.setBackgroundColor(Color.parseColor("#1E293B"));
            btnFilter5Juri.setTextColor(Color.parseColor("#94A3B8"));

            rowRedJ4.setVisibility(View.GONE);
            rowRedJ5.setVisibility(View.GONE);
            rowBlueJ4.setVisibility(View.GONE);
            rowBlueJ5.setVisibility(View.GONE);

            tvModeJuriBadge.setText("3 JURI (TETAPAN KEJOHANAN)");
            tvMatchSubInfo.setText("KELAS: Putra - • NO PERLAWANAN: 001 • KATEGORI: DEWASA • JURI: 3 Panel");
        });

        btnFilter5Juri.setOnClickListener(v -> {
            btnFilter5Juri.setBackgroundColor(Color.parseColor("#10B981"));
            btnFilter5Juri.setTextColor(Color.WHITE);
            btnFilter3Juri.setBackgroundColor(Color.parseColor("#1E293B"));
            btnFilter3Juri.setTextColor(Color.parseColor("#94A3B8"));

            rowRedJ4.setVisibility(View.VISIBLE);
            rowRedJ5.setVisibility(View.VISIBLE);
            rowBlueJ4.setVisibility(View.VISIBLE);
            rowBlueJ5.setVisibility(View.VISIBLE);

            tvModeJuriBadge.setText("5 JURI (TETAPAN KEJOHANAN)");
            tvMatchSubInfo.setText("KELAS: Putra - • NO PERLAWANAN: 001 • KATEGORI: DEWASA • JURI: 5 Panel");
        });

        // Penapis Babak (Semua, B1, B2, B3)
        btnFilterSemua.setOnClickListener(v -> pilihPenapisBabak(0, "SEMUA BABAK", btnFilterSemua));
        btnFilterB1.setOnClickListener(v -> pilihPenapisBabak(1, "BABAK 1", btnFilterB1));
        btnFilterB2.setOnClickListener(v -> pilihPenapisBabak(2, "BABAK 2", btnFilterB2));
        btnFilterB3.setOnClickListener(v -> pilihPenapisBabak(3, "BABAK 3", btnFilterB3));
    }

    private void pilihPenapisBabak(int roundFilter, String labelText, TextView activeBtn) {
        selectedRoundFilter = roundFilter;
        tvRedFilterLabel.setText(labelText);
        tvBlueFilterLabel.setText(labelText);

        TextView[] allBtns = {btnFilterSemua, btnFilterB1, btnFilterB2, btnFilterB3};
        for (TextView btn : allBtns) {
            btn.setBackgroundColor(Color.parseColor("#1E293B"));
            btn.setTextColor(Color.parseColor("#94A3B8"));
        }
        activeBtn.setBackgroundColor(Color.parseColor("#DC2626"));
        activeBtn.setTextColor(Color.WHITE);

        renderAllLogs();
    }

    private void listenToRealTimeData() {
        // 1. Skor Utama Header
        mMatchRef.child("scoreboard").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer red = snapshot.child("RED").getValue(Integer.class);
                Integer blue = snapshot.child("BLUE").getValue(Integer.class);
                tvHeaderSkorMerah.setText(String.valueOf(red != null ? red : 0));
                tvHeaderSkorBiru.setText(String.valueOf(blue != null ? blue : 0));
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. Masa & Babak Semasa
        mMatchRef.child("timer").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String masa = snapshot.getValue(String.class);
                if (masa != null) tvHeaderTimer.setText(masa);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        mMatchRef.child("activeRound").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer r = snapshot.getValue(Integer.class);
                activeRound = (r != null) ? r : 1;
                tvHeaderBabak.setText("BABAK " + activeRound);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 3. [DIBETULKAN] Baca SEMUA sejarah serangan Juri (J1-J5) & Dewan secara penuh dari audit_logs
        mMatchRef.child("audit_logs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allLogs.clear();
                for (DataSnapshot logSnap : snapshot.getChildren()) {
                    LogEntry entry = logSnap.getValue(LogEntry.class);
                    if (entry != null) {
                        allLogs.add(entry);
                    }
                }
                renderAllLogs();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void renderAllLogs() {
        // Paparkan log untuk setiap Juri (J1..J5) bagi Merah & Biru
        updateJuriRow("J1", "RED", tvRedLogJ1, tvRedStatJ1);
        updateJuriRow("J2", "RED", tvRedLogJ2, tvRedStatJ2);
        updateJuriRow("J3", "RED", tvRedLogJ3, tvRedStatJ3);
        updateJuriRow("J4", "RED", tvRedLogJ4, tvRedStatJ4);
        updateJuriRow("J5", "RED", tvRedLogJ5, tvRedStatJ5);

        updateJuriRow("J1", "BLUE", tvBlueLogJ1, tvBlueStatJ1);
        updateJuriRow("J2", "BLUE", tvBlueLogJ2, tvBlueStatJ2);
        updateJuriRow("J3", "BLUE", tvBlueLogJ3, tvBlueStatJ3);
        updateJuriRow("J4", "BLUE", tvBlueLogJ4, tvBlueStatJ4);
        updateJuriRow("J5", "BLUE", tvBlueLogJ5, tvBlueStatJ5);

        // Paparkan log Dewan (Jatuhan & Hukuman dengan simbol "/" merah)
        updateDewanRow("RED", tvRedLogDewan, tvRedStatDewan);
        updateDewanRow("BLUE", tvBlueLogDewan, tvBlueStatDewan);
    }

    private void updateJuriRow(String juriId, String corner, TextView tvLog, TextView tvStat) {
        StringBuilder sequence = new StringBuilder();
        int countPukulan = 0; // 1 mata
        int countTendangan = 0; // 2 mata
        int totalMata = 0;

        for (LogEntry entry : allLogs) {
            if (juriId.equals(entry.actor) && corner.equalsIgnoreCase(entry.corner)) {
                if (selectedRoundFilter == 0 || entry.round == selectedRoundFilter) {
                    if (sequence.length() > 0) sequence.append(", ");
                    sequence.append(entry.label);

                    if (entry.points == 1) countPukulan++;
                    if (entry.points == 2) countTendangan++;
                    totalMata += entry.points;
                }
            }
        }

        if (sequence.length() == 0) {
            tvLog.setText("Tiada log serangan");
            tvLog.setTextColor(Color.parseColor("#64748B"));
            tvStat.setText("(-)  P:0 | K:0 (0)");
        } else {
            tvLog.setText(sequence.toString());
            tvLog.setTextColor(Color.WHITE);
            tvStat.setText("(B" + (selectedRoundFilter == 0 ? "All" : selectedRoundFilter) + ")  P:" + countPukulan + " | K:" + countTendangan + " (" + totalMata + ")");
        }
    }

    private void updateDewanRow(String corner, TextView tvLog, TextView tvStat) {
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        int countJ = 0, countB = 0, countT = 0, countP = 0;

        for (LogEntry entry : allLogs) {
            if ("DEWAN".equals(entry.actor) && corner.equalsIgnoreCase(entry.corner)) {
                if (selectedRoundFilter == 0 || entry.round == selectedRoundFilter) {
                    if (ssb.length() > 0) {
                        ssb.append(", ");
                    }

                    int start = ssb.length();
                    ssb.append(entry.label);
                    int end = ssb.length();

                    // Warnakan simbol "/" atau hukuman dengan warna MERAH (#EF4444)
                    if (entry.isPenaltyOrSlash || entry.label.contains("/")) {
                        ssb.setSpan(new ForegroundColorSpan(Color.parseColor("#EF4444")),
                                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    } else {
                        ssb.setSpan(new ForegroundColorSpan(Color.parseColor("#34D399")),
                                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }

                    if (entry.label.startsWith("3")) countJ++;
                    else if (entry.label.contains("B")) countB++;
                    else if (entry.label.contains("T")) countT++;
                    else if (entry.label.contains("P")) countP++;
                }
            }
        }

        if (ssb.length() == 0) {
            tvLog.setText("Tiada rekod jatuhan / hukuman dewan");
            tvLog.setTextColor(Color.parseColor("#64748B"));
            tvStat.setText("(-)  J:0 | B:0 | T:0 | P:0");
        } else {
            tvLog.setText(ssb);
            tvStat.setText("J:" + countJ + " | B:" + countB + " | T:" + countT + " | P:" + countP);
        }
    }
}