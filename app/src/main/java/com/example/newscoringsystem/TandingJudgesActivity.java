package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TandingJudgesActivity extends AppCompatActivity {

    private TextView tvScoreStatus;
    private CardView btnRedPunch, btnRedKick, btnBluePunch, btnBlueKick;

    // [BARU DITAMBAH] Maklumat Perlawanan / Atlet / Kontijen / Giliran / Arena
    private TextView tvRedFighterName, tvBlueFighterName, tvRedContingent, tvBlueContingent, tvMatchNumber, tvArenaBadge;
    private String selectedArena = "ARENA A";
    private DatabaseReference mRootRef;
    private ValueEventListener matchInfoListener;

    private int totalJudgesInPanel = 3;
    private DatabaseReference mMatchRef;
    private String currentJudgeId = "J1";

    // [DIBETULKAN] Simpan rujukan listener supaya boleh dipadam dalam onDestroy()
    private ValueEventListener votesListener;
    private ValueEventListener configListener;
    private boolean isProcessingScore = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tandingjudges);

        if (getIntent().hasExtra("JUDGE_ID")) {
            currentJudgeId = getIntent().getStringExtra("JUDGE_ID");
        }

        // [BARU DITAMBAH] Ambil arena yang dipilih jika dihantar melalui Intent
        String arenaDariIntent = getIntent().getStringExtra("EXTRA_ARENA");
        if (arenaDariIntent != null && !arenaDariIntent.trim().isEmpty()) {
            selectedArena = arenaDariIntent.trim();
        }

        TextView tvBadgeJuri = findViewById(R.id.tvBadgeJuri);
        TextView tvTajukPanelJuri = findViewById(R.id.tvTajukPanelJuri);

        String nomborJuri = currentJudgeId.replace("J", "");
        tvBadgeJuri.setText(currentJudgeId);
        tvTajukPanelJuri.setText("PANEL PENILAIAN JURI " + nomborJuri + " — TANDING");

        mRootRef = FirebaseDatabase
                .getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference();
        mMatchRef = mRootRef.child("active_arenas").child(selectedArena);

        tvScoreStatus = findViewById(R.id.tvScoreStatus);
        btnRedPunch = findViewById(R.id.btnRedPunch);
        btnRedKick = findViewById(R.id.btnRedKick);
        btnBluePunch = findViewById(R.id.btnBluePunch);
        btnBlueKick = findViewById(R.id.btnBlueKick);

        // [BARU DITAMBAH] Bind Views maklumat perlawanan (laraskan ID jika berbeza dalam activity_tandingjudges.xml)
        //tvRedFighterName = findViewById(R.id.tvRedFighterName);
        //tvBlueFighterName = findViewById(R.id.tvBlueFighterName);
        //tvRedContingent = findViewById(R.id.tvRedContingent);
        //tvBlueContingent = findViewById(R.id.tvBlueContingent);
        //tvMatchNumber = findViewById(R.id.tvMatchNumber);
       // tvArenaBadge = findViewById(R.id.tvArenaBadge);

        if (tvArenaBadge != null) {
            tvArenaBadge.setText(selectedArena);
        }

        btnRedPunch.setOnClickListener(v -> submitScore("RED", 1, "PUKULAN"));
        btnRedKick.setOnClickListener(v -> submitScore("RED", 2, "TENDANGAN"));
        btnBluePunch.setOnClickListener(v -> submitScore("BLUE", 1, "PUKULAN"));
        btnBlueKick.setOnClickListener(v -> submitScore("BLUE", 2, "TENDANGAN"));

        listenToMatchInfo();
        listenToPanelConfig();
        listenToPanelVotes();
    }

    // [BARU DITAMBAH] Terima data nama, kontijen, dan nombor giliran apabila dihantar ke arena
    private void listenToMatchInfo() {
        matchInfoListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                String matchNo = snapshot.child("matchNumber").getValue(String.class);
                String redName = snapshot.child("redName").getValue(String.class);
                String redContingent = snapshot.child("redContingent").getValue(String.class);
                String blueName = snapshot.child("blueName").getValue(String.class);
                String blueContingent = snapshot.child("blueContingent").getValue(String.class);

                if (matchNo != null && tvMatchNumber != null) {
                    tvMatchNumber.setText("NO. PERLAWANAN: " + matchNo);
                }
                if (redName != null && tvRedFighterName != null) {
                    tvRedFighterName.setText(redName);
                }
                if (redContingent != null && tvRedContingent != null) {
                    tvRedContingent.setText(redContingent);
                }
                if (blueName != null && tvBlueFighterName != null) {
                    tvBlueFighterName.setText(blueName);
                }
                if (blueContingent != null && tvBlueContingent != null) {
                    tvBlueContingent.setText(blueContingent);
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };
        mMatchRef.addValueEventListener(matchInfoListener);
    }

    private void submitScore(String fighterColor, int points, String scoreType) {
        tvScoreStatus.setText("MENGHANTAR: +" + points + " " + scoreType + " - " + fighterColor + "...");

        Map<String, Object> votePayload = new HashMap<>();
        votePayload.put("judgeId", currentJudgeId);
        votePayload.put("corner", fighterColor);
        votePayload.put("points", points);
        votePayload.put("scoreType", scoreType);
        votePayload.put("timestamp", ServerValue.TIMESTAMP);
        votePayload.put("status", "PENDING");

        // 1. Simpan undian juri ini ke nod votes
        mMatchRef.child("votes").child(currentJudgeId).setValue(votePayload);

        // 2. Simpan rekod serangan ke audit_logs untuk Ketua Pertandingan
        mMatchRef.child("activeRound").get().addOnSuccessListener(snap -> {
            int round = (snap.exists() && snap.getValue(Integer.class) != null) ? snap.getValue(Integer.class) : 1;
            TandingKetuaPertandinganActivity.LogEntry log = new TandingKetuaPertandinganActivity.LogEntry(
                    currentJudgeId, fighterColor, String.valueOf(points), points, round, false
            );
            mMatchRef.child("audit_logs").push().setValue(log);
        });
    }

    private void listenToPanelConfig() {
        configListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Integer panelSize = snapshot.getValue(Integer.class);
                    if (panelSize != null) {
                        totalJudgesInPanel = panelSize;
                    }
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };
        mMatchRef.child("config/totalJudgesInPanel").addValueEventListener(configListener);
    }

    /**
     * [DIBETULKAN] Pengesahan majoriti tanpa bergantung pada jam telefon & bebas double-counting.
     */
    private void listenToPanelVotes() {
        votesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isProcessingScore) return;

                String[] corners = {"RED", "BLUE"};
                int[] pointTypes = {1, 2};

                for (String targetCorner : corners) {
                    for (int targetPoints : pointTypes) {

                        List<ScoreVote> matchingVotes = new ArrayList<>();
                        String matchedScoreType = "";
                        long minTime = Long.MAX_VALUE;
                        long maxTime = Long.MIN_VALUE;

                        for (DataSnapshot judgeSnap : snapshot.getChildren()) {
                            String status = judgeSnap.child("status").getValue(String.class);
                            String corner = judgeSnap.child("corner").getValue(String.class);
                            Integer points = judgeSnap.child("points").getValue(Integer.class);
                            String sType = judgeSnap.child("scoreType").getValue(String.class);
                            Long voteTime = judgeSnap.child("timestamp").getValue(Long.class);

                            if ("PENDING".equals(status) && targetCorner.equals(corner)
                                    && points != null && points == targetPoints && voteTime != null) {

                                matchingVotes.add(new ScoreVote(judgeSnap.getKey(), corner, points));
                                matchedScoreType = sType;
                                if (voteTime < minTime) minTime = voteTime;
                                if (voteTime > maxTime) maxTime = voteTime;
                            }
                        }

                        // Semak jika undian majoriti berlaku dalam julat 2 saat sesama juri
                        if (validatePanelScore(totalJudgesInPanel, matchingVotes.size())
                                && (maxTime - minTime) <= 2000) {

                            isProcessingScore = true;
                            final String finalCorner = targetCorner;
                            final int finalPoints = targetPoints;
                            final String finalScoreType = matchedScoreType;

                            // Guna Transaction pada nod "votes" supaya HANYA SATU peranti menang hak mengira!
                            mMatchRef.child("votes").runTransaction(new Transaction.Handler() {
                                @NonNull
                                @Override
                                public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                                    int pendingCount = 0;
                                    for (MutableData child : currentData.getChildren()) {
                                        String st = child.child("status").getValue(String.class);
                                        String cr = child.child("corner").getValue(String.class);
                                        Integer pt = child.child("points").getValue(Integer.class);

                                        if ("PENDING".equals(st) && finalCorner.equals(cr)
                                                && pt != null && pt == finalPoints) {
                                            pendingCount++;
                                        }
                                    }

                                    // Jika belum dikira oleh peranti lain, tukar semua PENDING ini kepada COUNTED sekarang
                                    if (validatePanelScore(totalJudgesInPanel, pendingCount)) {
                                        for (MutableData child : currentData.getChildren()) {
                                            String st = child.child("status").getValue(String.class);
                                            String cr = child.child("corner").getValue(String.class);
                                            Integer pt = child.child("points").getValue(Integer.class);

                                            if ("PENDING".equals(st) && finalCorner.equals(cr)
                                                    && pt != null && pt == finalPoints) {
                                                child.child("status").setValue("COUNTED");
                                            }
                                        }
                                        return Transaction.success(currentData);
                                    } else {
                                        // Sudah pun dikira oleh peranti lain — batalkan supaya tidak berganda!
                                        return Transaction.abort();
                                    }
                                }

                                @Override
                                public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                                    isProcessingScore = false;
                                    if (committed) {
                                        // HANYA satu peranti yang berjaya commit akan menambah skor TEPAT SEKALI!
                                        awardOfficialScore(finalCorner, finalPoints);
                                        tvScoreStatus.setText("+" + finalPoints + " " + finalScoreType + " - " + finalCorner);
                                        Toast.makeText(TandingJudgesActivity.this,
                                                "SAH: +" + finalPoints + " (" + finalCorner + ")", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                            return;
                        }
                    }
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };
        mMatchRef.child("votes").addValueEventListener(votesListener);
    }

    private void awardOfficialScore(String corner, int pointsToAdd) {
        DatabaseReference scoreRef = mMatchRef.child("scoreboard").child(corner);
        scoreRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer currentScore = currentData.getValue(Integer.class);
                currentData.setValue((currentScore != null ? currentScore : 0) + pointsToAdd);
                return Transaction.success(currentData);
            }
            @Override public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {}
        });
    }

    private boolean validatePanelScore(int totalPanelSize, int submittedCount) {
        if (totalPanelSize == 3) {
            return submittedCount > 1; // >= 2 juri
        } else if (totalPanelSize == 5) {
            return submittedCount >= 3; // >= 3 juri
        }
        return false;
    }

    // [DIBETULKAN] Padam listener apabila keluar skrin supaya tidak bertindan!
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mMatchRef != null) {
            if (matchInfoListener != null) {
                mMatchRef.removeEventListener(matchInfoListener);
            }
            if (votesListener != null) {
                mMatchRef.child("votes").removeEventListener(votesListener);
            }
            if (configListener != null) {
                mMatchRef.child("config/totalJudgesInPanel").removeEventListener(configListener);
            }
        }
    }

    private static class ScoreVote {
        String judgeId;
        String corner;
        int points;

        ScoreVote(String judgeId, String corner, int points) {
            this.judgeId = judgeId;
            this.corner = corner;
            this.points = points;
        }
    }
}
