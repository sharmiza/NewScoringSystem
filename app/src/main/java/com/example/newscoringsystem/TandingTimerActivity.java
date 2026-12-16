package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

// [DITAMBAH] Import Firebase Realtime Database
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class TandingTimerActivity extends AppCompatActivity {

    private TextView tvTimerCountdown, tvActiveRoundBadge;
    private MaterialButton btnStartPause, btnReset;
    private MaterialButton btnRound1, btnRound2, btnRound3;
    private MaterialButton btnDuration100, btnDuration130, btnDuration200;

    // Maklumat perlawanan aktif
    private TextView tvRedFighterName, tvBlueFighterName;
    private TextView tvRedContingent, tvBlueContingent;
    private TextView tvMatchNumber;

    private String selectedArena = "ARENA A";
    private ValueEventListener matchInfoListener;

    // Timer control variables
    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;

    private long selectedDurationMillis = 120000; // Default 2 Minutes (120,000 ms)
    private long timeRemainingMillis = 120000;

    private int activeRound = 1;

    // Color Constants for UI State updates
    private final int COLOR_ACTIVE_ROUND = Color.parseColor("#F59E0B");
    private final int COLOR_ACTIVE_DURATION = Color.parseColor("#2563EB");
    private final int COLOR_INACTIVE = Color.parseColor("#334155");

    // [DITAMBAH] Rujukan Firebase ke nod yang sama dengan TandingDisplayScoreActivity
    private DatabaseReference mMatchRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tandingtimer);

        // Ambil arena yang dipilih
        String arenaDariIntent = getIntent().getStringExtra("EXTRA_ARENA");

        if (arenaDariIntent != null && !arenaDariIntent.trim().isEmpty()) {
            selectedArena = arenaDariIntent.trim();
        }

        // Sambung ke Firebase mengikut arena
        mMatchRef = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("active_arenas").child(selectedArena);

        // Bind Views
        tvTimerCountdown = findViewById(R.id.tvTimerCountdown);
        tvActiveRoundBadge = findViewById(R.id.tvActiveRoundBadge);

        // Bind maklumat atlet dan perlawanan
        tvRedFighterName = findViewById(R.id.tvRedFighterName);
        tvBlueFighterName = findViewById(R.id.tvBlueFighterName);

        tvRedContingent = findViewById(R.id.tvRedContingent);
        tvBlueContingent = findViewById(R.id.tvBlueContingent);

        tvMatchNumber = findViewById(R.id.tvMatchNumber);

        btnStartPause = findViewById(R.id.btnStartPause);
        btnReset = findViewById(R.id.btnReset);

        btnRound1 = findViewById(R.id.btnRound1);
        btnRound2 = findViewById(R.id.btnRound2);
        btnRound3 = findViewById(R.id.btnRound3);

        btnDuration100 = findViewById(R.id.btnDuration100);
        btnDuration130 = findViewById(R.id.btnDuration130);
        btnDuration200 = findViewById(R.id.btnDuration200);

        // Start/Pause Button Logic
        btnStartPause.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        // Reset Button Logic
        btnReset.setOnClickListener(v -> resetTimer());

        // Round Selection Listeners
        btnRound1.setOnClickListener(v -> selectRound(1));
        btnRound2.setOnClickListener(v -> selectRound(2));
        btnRound3.setOnClickListener(v -> selectRound(3));

        // Duration Selection Listeners
        btnDuration100.setOnClickListener(v -> setDuration(60000, btnDuration100));   // 1 Min
        btnDuration130.setOnClickListener(v -> setDuration(90000, btnDuration130));   // 1 Min 30 Sec
        btnDuration200.setOnClickListener(v -> setDuration(120000, btnDuration200));  // 2 Min

        updateTimerDisplay();
        listenToMatchInfo(); // [DITAMBAH] Selaraskan masa awal
    }

    private void listenToMatchInfo() {

        matchInfoListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String matchNo = snapshot.child("matchNumber")
                        .getValue(String.class);

                String redName = snapshot.child("redName")
                        .getValue(String.class);

                String redContingent = snapshot.child("redContingent")
                        .getValue(String.class);

                String blueName = snapshot.child("blueName")
                        .getValue(String.class);

                String blueContingent = snapshot.child("blueContingent")
                        .getValue(String.class);

                tvMatchNumber.setText(
                        selectedArena + " • NO. PERLAWANAN: " +
                                (matchNo != null ? matchNo : "-")
                );

                tvRedFighterName.setText(
                        redName != null ? redName : "Pesilat Merah"
                );

                tvRedContingent.setText(
                        redContingent != null ? redContingent : "-"
                );

                tvBlueFighterName.setText(
                        blueName != null ? blueName : "Pesilat Biru"
                );

                tvBlueContingent.setText(
                        blueContingent != null ? blueContingent : "-"
                );
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        TandingTimerActivity.this,
                        "Gagal mendapatkan maklumat perlawanan",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        mMatchRef.addValueEventListener(matchInfoListener);
    }

    private void startTimer() {
        // [DITAMBAH] Kemaskini status perlawanan di skrin papan markah
        mMatchRef.child("matchStatus").setValue("BERLANGSUNG");

        countDownTimer = new CountDownTimer(timeRemainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingMillis = millisUntilFinished;
                updateTimerDisplay();
                broadcastTimerToScoreboard(formatTime(timeRemainingMillis));
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timeRemainingMillis = 0;
                updateTimerDisplay();
                broadcastTimerToScoreboard("00:00");
                mMatchRef.child("matchStatus").setValue("TAMAT BABAK"); // [DITAMBAH]

                btnStartPause.setText("▷ MULA PEMASA (START)");
                btnStartPause.setBackgroundColor(Color.parseColor("#10B981"));
                Toast.makeText(TandingTimerActivity.this, "BABAK/ROUND TAMAT!", Toast.LENGTH_SHORT).show();
            }
        }.start();

        isTimerRunning = true;
        btnStartPause.setText("⏸ PAUSE PEMASA");
        btnStartPause.setBackgroundColor(Color.parseColor("#EF4444"));
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        mMatchRef.child("matchStatus").setValue("DIHENTIKAN"); // [DITAMBAH]
        btnStartPause.setText("▷ SAMBUNG PEMASA (START)");
        btnStartPause.setBackgroundColor(Color.parseColor("#10B981"));
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeRemainingMillis = selectedDurationMillis;
        mMatchRef.child("matchStatus").setValue("SEDIA"); // [DITAMBAH]
        btnStartPause.setText("▷ MULA PEMASA (START)");
        btnStartPause.setBackgroundColor(Color.parseColor("#10B981"));
        updateTimerDisplay();
        broadcastTimerToScoreboard(formatTime(timeRemainingMillis));
    }

    private void setDuration(long millis, MaterialButton selectedBtn) {
        if (isTimerRunning) pauseTimer();

        selectedDurationMillis = millis;
        timeRemainingMillis = millis;

        // Reset button colors
        btnDuration100.setBackgroundColor(COLOR_INACTIVE);
        btnDuration130.setBackgroundColor(COLOR_INACTIVE);
        btnDuration200.setBackgroundColor(COLOR_INACTIVE);

        // Highlight selected button
        selectedBtn.setBackgroundColor(COLOR_ACTIVE_DURATION);

        updateTimerDisplay();
        broadcastTimerToScoreboard(formatTime(timeRemainingMillis));
    }

    private void selectRound(int roundNumber) {
        activeRound = roundNumber;
        tvActiveRoundBadge.setText("⚡ ROUND " + activeRound + " / 3");

        // Reset Round button colors
        btnRound1.setBackgroundColor(COLOR_INACTIVE);
        btnRound2.setBackgroundColor(COLOR_INACTIVE);
        btnRound3.setBackgroundColor(COLOR_INACTIVE);

        // Highlight active Round button
        if (roundNumber == 1) btnRound1.setBackgroundColor(COLOR_ACTIVE_ROUND);
        if (roundNumber == 2) btnRound2.setBackgroundColor(COLOR_ACTIVE_ROUND);
        if (roundNumber == 3) btnRound3.setBackgroundColor(COLOR_ACTIVE_ROUND);

        resetTimer();

        // Broadcast Active Round change to tandingdisplayscore screen
        broadcastActiveRoundToScoreboard(activeRound);
    }

    private void updateTimerDisplay() {
        tvTimerCountdown.setText(formatTime(timeRemainingMillis));
    }

    private String formatTime(long millis) {
        int minutes = (int) (millis / 1000) / 60;
        int seconds = (int) (millis / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * [DITUKAR] Menghantar nombor babak aktif ke Firebase
     */
    private void broadcastActiveRoundToScoreboard(int round) {
        mMatchRef.child("activeRound").setValue(round);
    }

    /**
     * [DITUKAR] Menghantar bacaan masa setiap saat ke Firebase supaya selari dengan DisplayScore & Juri
     */
    private void broadcastTimerToScoreboard(String timeStr) {
        mMatchRef.child("timer").setValue(timeStr);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (mMatchRef != null && matchInfoListener != null) {
            mMatchRef.removeEventListener(matchInfoListener);
        }
    }
}