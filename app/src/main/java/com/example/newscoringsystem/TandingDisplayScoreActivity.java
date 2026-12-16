package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment; // [BARU DITAMBAH]

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class TandingDisplayScoreActivity extends AppCompatActivity {

    // Scores & Timer
    private TextView tvRedScore, tvBlueScore, tvTimerDisplay, tvMatchStatus;

    // Warnings & Penalties
    private TextView tvRedWarning1, tvRedWarning2, tvBlueWarning1, tvBlueWarning2;

    // Judge Vote Status Indicators
    private TextView tvRedJ1, tvRedJ2, tvRedJ3, tvBlueJ1, tvBlueJ2, tvBlueJ3;

    // [BARU DITAMBAH] Maklumat Perlawanan / Atlet / Kontijen / Giliran / Arena
    private TextView tvRedNameDisplay, tvBlueNameDisplay, tvRedContingentDisplay, tvBlueContingentDisplay, tvMatchInfo, tvArenaDisplay;
    private String selectedArena = "ARENA A";
    private DatabaseReference mRootRef;

    // Rujukan Firebase Realtime Database
    private DatabaseReference mMatchRef;

    // [BARU DITAMBAH] Pembolehubah untuk pastikan pop-up pemenang tidak keluar berulang kali
    private String lastShownDecisionTimestamp = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tandingdisplayscore);

        // [BARU DITAMBAH] Ambil arena yang dipilih jika dihantar melalui Intent
        String arenaDariIntent = getIntent().getStringExtra("EXTRA_ARENA");
        if (arenaDariIntent != null && !arenaDariIntent.trim().isEmpty()) {
            selectedArena = arenaDariIntent.trim();
        }

        mRootRef = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();
        mMatchRef = mRootRef.child("active_arenas").child(selectedArena);

        // Bind Views (KEKAL SAMA)
        tvRedScore = findViewById(R.id.tvRedScore);
        tvBlueScore = findViewById(R.id.tvBlueScore);
        tvTimerDisplay = findViewById(R.id.tvTimerDisplay);
        tvMatchStatus = findViewById(R.id.tvMatchStatus);

        tvRedWarning1 = findViewById(R.id.tvRedWarning1);
        tvRedWarning2 = findViewById(R.id.tvRedWarning2);
        tvBlueWarning1 = findViewById(R.id.tvBlueWarning1);
        tvBlueWarning2 = findViewById(R.id.tvBlueWarning2);

        tvRedJ1 = findViewById(R.id.tvRedJ1);
        tvRedJ2 = findViewById(R.id.tvRedJ2);
        tvRedJ3 = findViewById(R.id.tvRedJ3);
        tvBlueJ1 = findViewById(R.id.tvBlueJ1);
        tvBlueJ2 = findViewById(R.id.tvBlueJ2);
        tvBlueJ3 = findViewById(R.id.tvBlueJ3);

        // [BARU DITAMBAH] Bind Views maklumat perlawanan (laraskan ID jika berbeza dalam activity_tandingdisplayscore.xml)
        tvRedNameDisplay = findViewById(R.id.tvRedFighterName);
        tvBlueNameDisplay = findViewById(R.id.tvBlueFighterName);
        tvRedContingentDisplay = findViewById(R.id.tvRedContingent);
        tvBlueContingentDisplay = findViewById(R.id.tvBlueContingent);
        tvMatchInfo = findViewById(R.id.tvMatchInfo);
        // tvArenaDisplay = findViewById(R.id.tvArenaDisplay);

        if (tvArenaDisplay != null) {
            tvArenaDisplay.setText(selectedArena);
        }

        // Start listening to score updates
        initScoreDataListener();
    }

    public void updateScoreBoard(int redScore, int blueScore) {
        runOnUiThread(() -> {
            tvRedScore.setText(String.valueOf(redScore));
            tvBlueScore.setText(String.valueOf(blueScore));
        });
    }

    public void updateWarnings(String corner, int warningLevel) {
        runOnUiThread(() -> {
            if ("RED".equalsIgnoreCase(corner)) {
                if (warningLevel >= 1) tvRedWarning1.setTextColor(Color.parseColor("#F59E0B"));
                if (warningLevel >= 2) tvRedWarning2.setTextColor(Color.parseColor("#EF4444"));
            } else if ("BLUE".equalsIgnoreCase(corner)) {
                if (warningLevel >= 1) tvBlueWarning1.setTextColor(Color.parseColor("#F59E0B"));
                if (warningLevel >= 2) tvBlueWarning2.setTextColor(Color.parseColor("#EF4444"));
            }
        });
    }

    public void setJudgeActive(String judgeId, String corner, boolean isActive) {
        runOnUiThread(() -> {
            int activeColor = Color.parseColor("#10B981");
            int inactiveColor = Color.parseColor("#64748B");
            int colorToSet = isActive ? activeColor : inactiveColor;

            if ("RED".equalsIgnoreCase(corner)) {
                if ("J1".equals(judgeId)) tvRedJ1.setTextColor(colorToSet);
                if ("J2".equals(judgeId)) tvRedJ2.setTextColor(colorToSet);
                if ("J3".equals(judgeId)) tvRedJ3.setTextColor(colorToSet);
            } else if ("BLUE".equalsIgnoreCase(corner)) {
                if ("J1".equals(judgeId)) tvBlueJ1.setTextColor(colorToSet);
                if ("J2".equals(judgeId)) tvBlueJ2.setTextColor(colorToSet);
                if ("J3".equals(judgeId)) tvBlueJ3.setTextColor(colorToSet);
            }
        });
    }

    private void initScoreDataListener() {

        // 1. PANTAU SKOR RASMI
        mMatchRef.child("scoreboard").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer red = snapshot.child("RED").getValue(Integer.class);
                Integer blue = snapshot.child("BLUE").getValue(Integer.class);

                int redTotal = (red != null) ? red : 0;
                int blueTotal = (blue != null) ? blue : 0;

                updateScoreBoard(redTotal, blueTotal);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. PANTAU LAMPU INDIKATOR JURI
        mMatchRef.child("votes").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long currentTime = System.currentTimeMillis();

                for (DataSnapshot judgeSnap : snapshot.getChildren()) {
                    String judgeId = judgeSnap.getKey();
                    String corner = judgeSnap.child("corner").getValue(String.class);
                    Long voteTime = judgeSnap.child("timestamp").getValue(Long.class);

                    if (judgeId != null && corner != null && voteTime != null) {
                        if ((currentTime - voteTime) <= 2000) {
                            setJudgeActive(judgeId, corner, true);

                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                setJudgeActive(judgeId, corner, false);
                            }, 1500);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 3. PANTAU MASA & AMARAN
        mMatchRef.child("timer").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String timerText = snapshot.getValue(String.class);
                if (timerText != null) {
                    tvTimerDisplay.setText(timerText);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        mMatchRef.child("warnings").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer redWarn = snapshot.child("RED").getValue(Integer.class);
                Integer blueWarn = snapshot.child("BLUE").getValue(Integer.class);
                if (redWarn != null) updateWarnings("RED", redWarn);
                if (blueWarn != null) updateWarnings("BLUE", blueWarn);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 4. PANTAU STATUS, ROUND AKTIF & MAKLUMAT PERLAWANAN YANG DIHANTAR KE ARENA
        mMatchRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer round = snapshot.child("activeRound").getValue(Integer.class);
                String status = snapshot.child("matchStatus").getValue(String.class);

                int r = (round != null) ? round : 1;
                String st = (status != null) ? status : "SEDIA";

                tvMatchStatus.setText("ROUND " + r + " • " + st);

                // [BARU DITAMBAH] Kemas kini nama, kontijen, dan nombor giliran sudut merah/biru
                String matchNo = snapshot.child("matchNumber").getValue(String.class);
                String redName = snapshot.child("redName").getValue(String.class);
                String redContingent = snapshot.child("redContingent").getValue(String.class);
                String blueName = snapshot.child("blueName").getValue(String.class);
                String blueContingent = snapshot.child("blueContingent").getValue(String.class);

                if (matchNo != null && tvMatchInfo != null) {
                    tvMatchInfo.setText("NO. " + matchNo);
                }
                if (redName != null && tvRedNameDisplay != null) {
                    tvRedNameDisplay.setText(redName);
                }
                if (redContingent != null && tvRedContingentDisplay != null) {
                    tvRedContingentDisplay.setText(redContingent);
                }
                if (blueName != null && tvBlueNameDisplay != null) {
                    tvBlueNameDisplay.setText(blueName);
                }
                if (blueContingent != null && tvBlueContingentDisplay != null) {
                    tvBlueContingentDisplay.setText(blueContingent);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 5. [BARU DITAMBAH] PANTAU KEPUTUSAN PEMENANG DARI DEWAN JURI
        mMatchRef.child("keputusan_rasmi").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String winnerCorner = snapshot.child("pemenangSudut").getValue(String.class); // "RED" atau "BLUE"
                    Object tsObj = snapshot.child("timestamp").getValue();
                    String currentTs = (tsObj != null) ? String.valueOf(tsObj) : "";

                    // Munculkan pop-up hanya bila keputusan baru disahkan
                    if (winnerCorner != null && !currentTs.isEmpty() && !currentTs.equals(lastShownDecisionTimestamp)) {
                        lastShownDecisionTimestamp = currentTs;

                        TandingWinnerAnnounceActivity winnerDialog = TandingWinnerAnnounceActivity.newInstance(winnerCorner);
                        winnerDialog.show(getSupportFragmentManager(), "WinnerAnnouncementDialog");
                    }
                } else {
                    // Jika Dewan Juri tekan RESET ARENA, tutup pop-up ini secara automatik
                    lastShownDecisionTimestamp = "";
                    Fragment prev = getSupportFragmentManager().findFragmentByTag("WinnerAnnouncementDialog");
                    if (prev instanceof TandingWinnerAnnounceActivity) {
                        ((TandingWinnerAnnounceActivity) prev).dismiss();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}