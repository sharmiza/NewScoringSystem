package com.example.newscoringsystem;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

public class TandingDewanJuriActivity extends AppCompatActivity {

    // Top Header
    private MaterialButton btnKembali, btnKeluarSkrinPenuh;
    private TextView tvTimerDewan, tvRound1Pill, tvRound2Pill, tvRound3Pill;

    // Red Corner Views
    private TextView tvSkorMerah, tvRedJatuhanCount, tvRedTidakSah;
    private MaterialButton btnRedBinaan1, btnRedBinaan2, btnRedTeguran1, btnRedTeguran2;
    private MaterialButton btnRedPeringatan1, btnRedPeringatan2, btnRedPeringatan3;
    private MaterialButton btnRedJatuhanMinus, btnRedJatuhanPlus, btnRedJatuhanTidakSah;

    // Blue Corner Views
    private TextView tvSkorBiru, tvBlueJatuhanCount, tvBlueTidakSah;
    private MaterialButton btnBlueBinaan1, btnBlueBinaan2, btnBlueTeguran1, btnBlueTeguran2;
    private MaterialButton btnBluePeringatan1, btnBluePeringatan2, btnBluePeringatan3;
    private MaterialButton btnBlueJatuhanMinus, btnBlueJatuhanPlus, btnBlueJatuhanTidakSah;

    // Center Control Buttons
    private MaterialButton btnSelesaiCariJuara, btnPengesahanJatuhan, btnPengesahanPelanggaran, btnResetArena;

    private DatabaseReference mRootRef;
    private DatabaseReference mMatchRef;

    private int redJatuhanCount = 0;
    private int blueJatuhanCount = 0;
    private int redTidakSahCount = 0;
    private int blueTidakSahCount = 0;

    private TextView tvNamaMerah, tvNamaBiru, tvKontinjenMerah, tvKontinjenBiru, tvNoPartai, tvArenaDewan;
    private String currentMatchId = "";
    private String currentArena = "ARENA A";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tandingdewanjuri);

        String arenaDariIntent = getIntent().getStringExtra("EXTRA_ARENA");
        if (arenaDariIntent != null && !arenaDariIntent.trim().isEmpty()) {
            currentArena = arenaDariIntent.trim();
        }

        mRootRef = FirebaseDatabase
                .getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference();

        // Sambung ke nod arena dinamik (contoh: arenas/ARENA A, arenas/ARENA B, arenas/ARENA C)
        mMatchRef = mRootRef.child("active_arenas").child(currentArena);

        bindViews();
        setupListeners();
        listenToMatchUpdates();
    }

    private void bindViews() {
        btnKembali = findViewById(R.id.btnKembali);
        btnKeluarSkrinPenuh = findViewById(R.id.btnKeluarSkrinPenuh);

        tvTimerDewan = findViewById(R.id.tvTimerDewan);
        tvRound1Pill = findViewById(R.id.tvRound1Pill);
        tvRound2Pill = findViewById(R.id.tvRound2Pill);
        tvRound3Pill = findViewById(R.id.tvRound3Pill);

        // Red
        tvSkorMerah = findViewById(R.id.tvSkorMerah);
        tvRedJatuhanCount = findViewById(R.id.tvRedJatuhanCount);
        tvRedTidakSah = findViewById(R.id.tvRedTidakSah);
        btnRedBinaan1 = findViewById(R.id.btnRedBinaan1);
        btnRedBinaan2 = findViewById(R.id.btnRedBinaan2);
        btnRedTeguran1 = findViewById(R.id.btnRedTeguran1);
        btnRedTeguran2 = findViewById(R.id.btnRedTeguran2);
        btnRedPeringatan1 = findViewById(R.id.btnRedPeringatan1);
        btnRedPeringatan2 = findViewById(R.id.btnRedPeringatan2);
        btnRedPeringatan3 = findViewById(R.id.btnRedPeringatan3);
        btnRedJatuhanMinus = findViewById(R.id.btnRedJatuhanMinus);
        btnRedJatuhanPlus = findViewById(R.id.btnRedJatuhanPlus);
        btnRedJatuhanTidakSah = findViewById(R.id.btnRedJatuhanTidakSah);

        // Blue
        tvSkorBiru = findViewById(R.id.tvSkorBiru);
        tvBlueJatuhanCount = findViewById(R.id.tvBlueJatuhanCount);
        tvBlueTidakSah = findViewById(R.id.tvBlueTidakSah);
        btnBlueBinaan1 = findViewById(R.id.btnBlueBinaan1);
        btnBlueBinaan2 = findViewById(R.id.btnBlueBinaan2);
        btnBlueTeguran1 = findViewById(R.id.btnBlueTeguran1);
        btnBlueTeguran2 = findViewById(R.id.btnBlueTeguran2);
        btnBluePeringatan1 = findViewById(R.id.btnBluePeringatan1);
        btnBluePeringatan2 = findViewById(R.id.btnBluePeringatan2);
        btnBluePeringatan3 = findViewById(R.id.btnBluePeringatan3);
        btnBlueJatuhanMinus = findViewById(R.id.btnBlueJatuhanMinus);
        btnBlueJatuhanPlus = findViewById(R.id.btnBlueJatuhanPlus);
        btnBlueJatuhanTidakSah = findViewById(R.id.btnBlueJatuhanTidakSah);

        // Center Controls
        btnSelesaiCariJuara = findViewById(R.id.btnSelesaiCariJuara);
        btnPengesahanJatuhan = findViewById(R.id.btnPengesahanJatuhan);
        btnPengesahanPelanggaran = findViewById(R.id.btnPengesahanPelanggaran);
        btnResetArena = findViewById(R.id.btnResetArena);

        // Maklumat Perlawanan / Atlet / Kontijen / Giliran / Arena (jika wujud dalam layout)
        tvNamaMerah = findViewById(R.id.tvNamaMerah);
        tvNamaBiru = findViewById(R.id.tvNamaBiru);
        tvKontinjenMerah = findViewById(R.id.tvKontinjenMerah);
        tvKontinjenBiru = findViewById(R.id.tvKontinjenBiru);
        tvNoPartai = findViewById(R.id.tvNoPerlawanan);
        tvArenaDewan = findViewById(R.id.tvArenaBadge);

        if (tvArenaDewan != null) {
            tvArenaDewan.setText(currentArena);
        }
    }

    private void setupListeners() {
        btnKembali.setOnClickListener(v -> finish());
        btnKeluarSkrinPenuh.setOnClickListener(v -> finish());

        // --- KAWALAN SUDUT MERAH ---
        btnRedBinaan1.setOnClickListener(v -> {
            beriAmaran("RED", "BINAAN 1", 0, 0);
            hantarLogDewan("RED", "/B1", 0, true);
        });
        btnRedBinaan2.setOnClickListener(v -> {
            beriAmaran("RED", "BINAAN 2", 0, 0);
            hantarLogDewan("RED", "/B2", 0, true);
        });
        btnRedTeguran1.setOnClickListener(v -> {
            beriAmaran("RED", "TEGURAN 1", -1, 0);
            hantarLogDewan("RED", "/T1 (-1)", -1, true);
        });
        btnRedTeguran2.setOnClickListener(v -> {
            beriAmaran("RED", "TEGURAN 2", -2, 0);
            hantarLogDewan("RED", "/T2 (-2)", -2, true);
        });
        btnRedPeringatan1.setOnClickListener(v -> {
            beriAmaran("RED", "PERINGATAN 1", -5, 1);
            hantarLogDewan("RED", "/P1 (-5)", -5, true);
        });
        btnRedPeringatan2.setOnClickListener(v -> {
            beriAmaran("RED", "PERINGATAN 2", -10, 2);
            hantarLogDewan("RED", "/P2 (-10)", -10, true);
        });
        btnRedPeringatan3.setOnClickListener(v -> sahkanDiskualifikasi("RED"));

        btnRedJatuhanPlus.setOnClickListener(v -> {
            redJatuhanCount++;
            tvRedJatuhanCount.setText(String.valueOf(redJatuhanCount));
            ubahSkorFirebase("RED", 3);
            hantarLogDewan("RED", "3", 3, false);
            Toast.makeText(this, "Jatuhan Merah (+3 Mata)", Toast.LENGTH_SHORT).show();
        });

        btnRedJatuhanMinus.setOnClickListener(v -> {
            if (redJatuhanCount > 0) {
                redJatuhanCount--;
                tvRedJatuhanCount.setText(String.valueOf(redJatuhanCount));
                ubahSkorFirebase("RED", -3);
                hantarLogDewan("RED", "/3 (Batal)", -3, true);
            }
        });

        btnRedJatuhanTidakSah.setOnClickListener(v -> {
            redTidakSahCount++;
            tvRedTidakSah.setText("Tidak Sah: " + redTidakSahCount);
            hantarLogDewan("RED", "/3 (Tidak Sah)", 0, true);
            Toast.makeText(this, "Jatuhan Merah Direkodkan Tidak Sah", Toast.LENGTH_SHORT).show();
        });

        // --- KAWALAN SUDUT BIRU ---
        btnBlueBinaan1.setOnClickListener(v -> {
            beriAmaran("BLUE", "BINAAN 1", 0, 0);
            hantarLogDewan("BLUE", "/B1", 0, true);
        });
        btnBlueBinaan2.setOnClickListener(v -> {
            beriAmaran("BLUE", "BINAAN 2", 0, 0);
            hantarLogDewan("BLUE", "/B2", 0, true);
        });
        btnBlueTeguran1.setOnClickListener(v -> {
            beriAmaran("BLUE", "TEGURAN 1", -1, 0);
            hantarLogDewan("BLUE", "/T1 (-1)", -1, true);
        });
        btnBlueTeguran2.setOnClickListener(v -> {
            beriAmaran("BLUE", "TEGURAN 2", -2, 0);
            hantarLogDewan("BLUE", "/T2 (-2)", -2, true);
        });
        btnBluePeringatan1.setOnClickListener(v -> {
            beriAmaran("BLUE", "PERINGATAN 1", -5, 1);
            hantarLogDewan("BLUE", "/P1 (-5)", -5, true);
        });
        btnBluePeringatan2.setOnClickListener(v -> {
            beriAmaran("BLUE", "PERINGATAN 2", -10, 2);
            hantarLogDewan("BLUE", "/P2 (-10)", -10, true);
        });
        btnBluePeringatan3.setOnClickListener(v -> sahkanDiskualifikasi("BLUE"));

        btnBlueJatuhanPlus.setOnClickListener(v -> {
            blueJatuhanCount++;
            tvBlueJatuhanCount.setText(String.valueOf(blueJatuhanCount));
            ubahSkorFirebase("BLUE", 3);
            hantarLogDewan("BLUE", "3", 3, false);
            Toast.makeText(this, "Jatuhan Biru (+3 Mata)", Toast.LENGTH_SHORT).show();
        });

        btnBlueJatuhanMinus.setOnClickListener(v -> {
            if (blueJatuhanCount > 0) {
                blueJatuhanCount--;
                tvBlueJatuhanCount.setText(String.valueOf(blueJatuhanCount));
                ubahSkorFirebase("BLUE", -3);
                hantarLogDewan("BLUE", "/3 (Batal)", -3, true);
            }
        });

        btnBlueJatuhanTidakSah.setOnClickListener(v -> {
            blueTidakSahCount++;
            tvBlueTidakSah.setText("Tidak Sah: " + blueTidakSahCount);
            hantarLogDewan("BLUE", "/3 (Tidak Sah)", 0, true);
            Toast.makeText(this, "Jatuhan Biru Direkodkan Tidak Sah", Toast.LENGTH_SHORT).show();
        });

        // --- PANEL TENGAH DEWAN PERTANDINGAN ---
        btnPengesahanJatuhan.setOnClickListener(v -> {
            mMatchRef.child("varRequest").setValue("PENGESAHAN JATUHAN");
            Toast.makeText(this, "Isyarat Pengesahan Jatuhan dihantar ke Juri!", Toast.LENGTH_SHORT).show();
        });

        btnPengesahanPelanggaran.setOnClickListener(v -> {
            mMatchRef.child("varRequest").setValue("PENGESAHAN PELANGGARAN");
            Toast.makeText(this, "Isyarat Pengesahan Pelanggaran dihantar ke Juri!", Toast.LENGTH_SHORT).show();
        });

        btnSelesaiCariJuara.setOnClickListener(v -> {
            int skorMerah = Integer.parseInt(tvSkorMerah.getText().toString());
            int skorBiru = Integer.parseInt(tvSkorBiru.getText().toString());
            String namaMerah = tvNamaMerah != null ? tvNamaMerah.getText().toString() : "";
            String namaBiru = tvNamaBiru != null ? tvNamaBiru.getText().toString() : "";

            TandingPenentuWinnerActivity dialog = TandingPenentuWinnerActivity.newInstance(
                    skorMerah, skorBiru, namaMerah, namaBiru
            );

            // [DITAMBAH] Hantar maklumat arena
            dialog.requireArguments().putString("EXTRA_ARENA", currentArena);

            dialog.show(getSupportFragmentManager(), "PenentuanPemenangDialog");
        });

        btnResetArena.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Reset Data Arena?")
                    .setMessage("Semua markah, log ketua pertandingan, dan undian semasa akan dikosongkan ke 0.")
                    .setPositiveButton("Ya, Reset", (d, w) -> resetSemuaDataArena())
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void beriAmaran(String corner, String jenis, int tolakMata, int warningLevel) {
        if (tolakMata != 0) {
            ubahSkorFirebase(corner, tolakMata);
        }
        if (warningLevel > 0) {
            mMatchRef.child("warnings").child(corner).setValue(warningLevel);
        }
        Toast.makeText(this, jenis + " (" + corner + "): " + tolakMata + " mata", Toast.LENGTH_SHORT).show();
    }

    private void sahkanDiskualifikasi(String corner) {
        String pemenang = corner.equals("RED") ? "SUDUT BIRU" : "SUDUT MERAH";
        new AlertDialog.Builder(this)
                .setTitle("Peringatan 3 (Diskualifikasi)")
                .setMessage("Sahkan diskualifikasi untuk " + corner + "? Pemenang ialah " + pemenang + ".")
                .setPositiveButton("Sahkan", (d, w) -> {
                    hantarLogDewan(corner, "/P3 (DISKU)", 0, true);
                    tandakanPerlawananTamat(pemenang);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    /**
     * Dipanggil apabila pemenang rasmi diumumkan supaya perlawanan semasa
     * masuk ke Kotak Perlawanan Tamat secara automatik.
     */
    public void umumPemenangDanTamat(String pemenang) {
        tandakanPerlawananTamat(pemenang);
    }

    private void tandakanPerlawananTamat(String pemenang) {
        mMatchRef.child("matchStatus").setValue("TAMAT - PEMENANG: " + pemenang);
        mMatchRef.child("status").setValue("IDLE");
        mMatchRef.child("keputusan_rasmi").child("pemenang").setValue(pemenang);

        if (currentMatchId != null && !currentMatchId.isEmpty()) {
            mRootRef.child("matches").child(currentMatchId).child("status").setValue("COMPLETED");
            mRootRef.child("matches").child(currentMatchId).child("winner").setValue(pemenang);
        }
    }

    private void resetSemuaDataArena() {
        mMatchRef.child("scoreboard").child("RED").setValue(0);
        mMatchRef.child("scoreboard").child("BLUE").setValue(0);
        mMatchRef.child("warnings").child("RED").setValue(0);
        mMatchRef.child("warnings").child("BLUE").setValue(0);
        mMatchRef.child("votes").removeValue();
        mMatchRef.child("audit_logs").removeValue();
        mMatchRef.child("keputusan_rasmi").removeValue();
        mMatchRef.child("matchStatus").setValue("SEDIA");

        redJatuhanCount = 0;
        blueJatuhanCount = 0;
        redTidakSahCount = 0;
        blueTidakSahCount = 0;

        tvRedJatuhanCount.setText("0");
        tvBlueJatuhanCount.setText("0");
        tvRedTidakSah.setText("Tidak Sah: 0");
        tvBlueTidakSah.setText("Tidak Sah: 0");

        Toast.makeText(this, "Arena berjaya direset!", Toast.LENGTH_SHORT).show();
    }

    // Hantar log Jatuhan & Hukuman Dewan ke nod audit_logs untuk paparan Ketua Pertandingan
    private void hantarLogDewan(String corner, String label, int points, boolean isSlashRed) {
        mMatchRef.child("activeRound").get().addOnSuccessListener(snap -> {
            int round = (snap.exists() && snap.getValue(Integer.class) != null) ? snap.getValue(Integer.class) : 1;
            TandingKetuaPertandinganActivity.LogEntry log = new TandingKetuaPertandinganActivity.LogEntry(
                    "DEWAN", corner, label, points, round, isSlashRed
            );
            mMatchRef.child("audit_logs").push().setValue(log);
        });
    }

    private void ubahSkorFirebase(String corner, int deltaMata) {
        DatabaseReference skorRef = mMatchRef.child("scoreboard").child(corner);
        skorRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer semasa = currentData.getValue(Integer.class);
                int baru = (semasa != null ? semasa : 0) + deltaMata;
                currentData.setValue(baru);
                return Transaction.success(currentData);
            }
            @Override public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {}
        });
    }

    // Pantau perubahan masa nyata dari Pengurusan Arena, Juri & Penjaga Masa
    private void listenToMatchUpdates() {
        // 0. Maklumat Perlawanan (Nama, Kontijen, Nombor Giliran, Sudut) yang dihantar ke arena
        mMatchRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String matchId = snapshot.child("matchId").getValue(String.class);
                String matchNo = snapshot.child("matchNumber").getValue(String.class);
                String redName = snapshot.child("redName").getValue(String.class);
                String redContingent = snapshot.child("redContingent").getValue(String.class);
                String blueName = snapshot.child("blueName").getValue(String.class);
                String blueContingent = snapshot.child("blueContingent").getValue(String.class);

                if (matchId != null && !matchId.isEmpty()) {
                    currentMatchId = matchId;
                }
                if (redName != null && tvNamaMerah != null) {
                    tvNamaMerah.setText(redName);
                }
                if (blueName != null && tvNamaBiru != null) {
                    tvNamaBiru.setText(blueName);
                }
                if (redContingent != null && tvKontinjenMerah != null) {
                    tvKontinjenMerah.setText(redContingent);
                }
                if (blueContingent != null && tvKontinjenBiru != null) {
                    tvKontinjenBiru.setText(blueContingent);
                }
                if (matchNo != null && tvNoPartai != null) {
                    tvNoPartai.setText("NO. " + matchNo);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 1. Skor Merah & Biru
        mMatchRef.child("scoreboard").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer red = snapshot.child("RED").getValue(Integer.class);
                Integer blue = snapshot.child("BLUE").getValue(Integer.class);
                tvSkorMerah.setText(String.valueOf(red != null ? red : 0));
                tvSkorBiru.setText(String.valueOf(blue != null ? blue : 0));
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. Masa & Round dari Penjaga Masa
        mMatchRef.child("timer").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String masa = snapshot.getValue(String.class);
                if (masa != null) tvTimerDewan.setText(masa);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        mMatchRef.child("activeRound").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer r = snapshot.getValue(Integer.class);
                int round = (r != null) ? r : 1;
                kemaskiniPillRound(round);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void kemaskiniPillRound(int round) {
        tvRound1Pill.setBackgroundColor(round == 1 ? Color.parseColor("#0F172A") : Color.parseColor("#E2E8F0"));
        tvRound1Pill.setTextColor(round == 1 ? Color.WHITE : Color.parseColor("#64748B"));

        tvRound2Pill.setBackgroundColor(round == 2 ? Color.parseColor("#0F172A") : Color.parseColor("#E2E8F0"));
        tvRound2Pill.setTextColor(round == 2 ? Color.WHITE : Color.parseColor("#64748B"));

        tvRound3Pill.setBackgroundColor(round == 3 ? Color.parseColor("#0F172A") : Color.parseColor("#E2E8F0"));
        tvRound3Pill.setTextColor(round == 3 ? Color.WHITE : Color.parseColor("#64748B"));
    }
}