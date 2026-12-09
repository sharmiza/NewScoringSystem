package com.example.newscoringsystem;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TandingJadualActivity extends AppCompatActivity implements AdapterJadual.OnJadualActionListener {

    private MaterialButton btnKembali, btnJanaDariUndian, btnEksportPdf;
    private MaterialButtonToggleGroup toggleArenaGroup;
    private EditText etSearchJadual;
    private TextView tvBadgeArenaAktif, tvTajukKejohanan, tvJumlahPerlawanan;
    private RecyclerView rvJadualPerlawanan;

    private DatabaseReference mDatabase;
    private List<ModelJadual> semuaJadual = new ArrayList<>();
    private List<ModelJadual> jadualPaparan = new ArrayList<>();
    private AdapterJadual adapter;

    private String arenaDipilih = "SEMUA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tanding_jadual);

        mDatabase = FirebaseDatabase.getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();

        bindViews();
        setupRecyclerView();
        setupListeners();

        // Header Navigation setup (3 = JADUAL)
        View headerView = findViewById(R.id.headerLayout);
        if (headerView != null) {
            HeaderNavigationHelper.setupHeader(this, headerView, 3);
        }

        bacaJadualDariFirebase();
    }

    private void bindViews() {
        btnKembali = findViewById(R.id.btnKembali);
        btnJanaDariUndian = findViewById(R.id.btnJanaDariUndian);
        btnEksportPdf = findViewById(R.id.btnEksportPdf);
        toggleArenaGroup = findViewById(R.id.toggleArenaGroup);
        etSearchJadual = findViewById(R.id.etSearchJadual);
        tvBadgeArenaAktif = findViewById(R.id.tvBadgeArenaAktif);
        tvTajukKejohanan = findViewById(R.id.tvTajukKejohanan);
        tvJumlahPerlawanan = findViewById(R.id.tvJumlahPerlawanan);
        rvJadualPerlawanan = findViewById(R.id.rvJadualPerlawanan);
    }

    private void setupRecyclerView() {
        rvJadualPerlawanan.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdapterJadual(jadualPaparan, this);
        rvJadualPerlawanan.setAdapter(adapter);
    }

    private void setupListeners() {
        btnKembali.setOnClickListener(v -> finish());

        btnJanaDariUndian.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Jana Jadual dari Undian")
                    .setMessage("Ini akan membina semula jadual perlawanan berdasarkan keputusan terkini dari modul Undian. Teruskan?")
                    .setPositiveButton("Ya, Jana", (dialog, which) -> janaJadualDariUndian())
                    .setNegativeButton("Batal", null)
                    .show();
        });

        btnEksportPdf.setOnClickListener(v -> eksportJadualKePdf());

        toggleArenaGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnSemuaArena) {
                    arenaDipilih = "SEMUA";
                    tvBadgeArenaAktif.setText("SEMUA ARENA");
                    tvTajukKejohanan.setText("KEJOHANAN SILAT (SEMUA ARENA)");
                } else if (checkedId == R.id.btnArenaA) {
                    arenaDipilih = "ARENA A";
                    tvBadgeArenaAktif.setText("ARENA A");
                    tvTajukKejohanan.setText("KEJOHANAN SILAT (ARENA A)");
                } else if (checkedId == R.id.btnArenaB) {
                    arenaDipilih = "ARENA B";
                    tvBadgeArenaAktif.setText("ARENA B");
                    tvTajukKejohanan.setText("KEJOHANAN SILAT (ARENA B)");
                }
                tapisJadual();
            }
        });

        etSearchJadual.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tapisJadual();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // 1. Baca Jadual Sedia Ada dari Firebase ("jadual_tanding")
    private void bacaJadualDariFirebase() {
        mDatabase.child("jadual_tanding").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                semuaJadual.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ModelJadual item = data.getValue(ModelJadual.class);
                    if (item != null) {
                        item.id = data.getKey();
                        semuaJadual.add(item);
                    }
                }
                Collections.sort(semuaJadual, Comparator.comparingInt(o -> o.noPerlawanan));
                tapisJadual();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TandingJadualActivity.this, "Ralat baca jadual: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 2. Jana Jadual Perlawanan daripada data "undian_tanding"
    private void janaJadualDariUndian() {
        mDatabase.child("undian_tanding").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(TandingJadualActivity.this, "Tiada data undian! Sila jalankan Undi Automatik dahulu.", Toast.LENGTH_LONG).show();
                    return;
                }

                List<ModelJadual> senaraiBaharu = new ArrayList<>();
                int kaunterPerlawanan = 1;

                // Struktur: undian_tanding -> kategori -> jantina -> kelas -> giliran_X
                for (DataSnapshot katSnap : snapshot.getChildren()) {
                    String kategori = katSnap.getKey();
                    for (DataSnapshot janSnap : katSnap.getChildren()) {
                        String jantina = janSnap.getKey();
                        for (DataSnapshot kelasSnap : janSnap.getChildren()) {
                            String kelas = kelasSnap.getKey();

                            // Kumpul semua giliran dalam kelas ini mengikut nombor giliran
                            Map<Integer, DataSnapshot> giliranMap = new HashMap<>();
                            int maxGiliran = 0;
                            for (DataSnapshot gSnap : kelasSnap.getChildren()) {
                                Integer noG = gSnap.child("noGiliran").getValue(Integer.class);
                                if (noG != null) {
                                    giliranMap.put(noG, gSnap);
                                    if (noG > maxGiliran) maxGiliran = noG;
                                }
                            }

                            String pusingan = tentukanPusingan(maxGiliran);

                            // Pasangkan ganjil (MERAH) vs genap (BIRU)
                            for (int g = 1; g <= maxGiliran; g += 2) {
                                DataSnapshot merahSnap = giliranMap.get(g);
                                DataSnapshot biruSnap = giliranMap.get(g + 1);

                                String namaMerah = merahSnap != null ? merahSnap.child("name").getValue(String.class) : "BYE";
                                String kontMerah = merahSnap != null ? merahSnap.child("kontingen").getValue(String.class) : "-";

                                String namaBiru = biruSnap != null ? biruSnap.child("name").getValue(String.class) : "BYE (MENANG TANPA BERTANDING)";
                                String kontBiru = biruSnap != null ? biruSnap.child("kontingen").getValue(String.class) : "-";

                                // Agihan automatik Arena A (ganjil) & Arena B (genap)
                                String arena = (kaunterPerlawanan % 2 != 0) ? "ARENA A" : "ARENA B";
                                String matchId = "match_" + kaunterPerlawanan;

                                ModelJadual match = new ModelJadual(
                                        matchId,
                                        kaunterPerlawanan,
                                        kategori,
                                        jantina,
                                        kelas,
                                        pusingan,
                                        arena,
                                        namaMerah,
                                        kontMerah,
                                        namaBiru,
                                        kontBiru
                                );
                                senaraiBaharu.add(match);
                                kaunterPerlawanan++;
                            }
                        }
                    }
                }

                simpanSemuaKeFirebase(senaraiBaharu);
                Toast.makeText(TandingJadualActivity.this, "Berjaya jana " + senaraiBaharu.size() + " perlawanan!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TandingJadualActivity.this, "Gagal baca undian: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String tentukanPusingan(int jumlahAtlet) {
        if (jumlahAtlet <= 2) return "AKHIR";
        if (jumlahAtlet <= 4) return "SEPARUH AKHIR";
        if (jumlahAtlet <= 8) return "SUKU AKHIR";
        return "PENYISIHAN";
    }

    private void simpanSemuaKeFirebase(List<ModelJadual> senarai) {
        DatabaseReference jadualRef = mDatabase.child("jadual_tanding");
        jadualRef.removeValue().addOnSuccessListener(aVoid -> {
            for (int i = 0; i < senarai.size(); i++) {
                ModelJadual item = senarai.get(i);
                item.noPerlawanan = i + 1;
                item.id = "match_" + (i + 1);
                jadualRef.child(item.id).setValue(item);
            }
        });
    }

    // 3. Penapisan Carian & Arena
    private void tapisJadual() {
        String kataKunci = etSearchJadual.getText().toString().toLowerCase().trim();
        jadualPaparan.clear();

        for (ModelJadual item : semuaJadual) {
            boolean padanArena = arenaDipilih.equals("SEMUA")
                    || (item.arena != null && item.arena.equalsIgnoreCase(arenaDipilih));

            boolean padanCarian = kataKunci.isEmpty()
                    || String.valueOf(item.noPerlawanan).equals(kataKunci)
                    || (item.namaMerah != null && item.namaMerah.toLowerCase().contains(kataKunci))
                    || (item.kontingenMerah != null && item.kontingenMerah.toLowerCase().contains(kataKunci))
                    || (item.namaBiru != null && item.namaBiru.toLowerCase().contains(kataKunci))
                    || (item.kontingenBiru != null && item.kontingenBiru.toLowerCase().contains(kataKunci))
                    || (item.kelas != null && item.kelas.toLowerCase().contains(kataKunci));

            if (padanArena && padanCarian) {
                jadualPaparan.add(item);
            }
        }

        tvJumlahPerlawanan.setText("JUMLAH: " + jadualPaparan.size());
        adapter.notifyDataSetChanged();
    }

    // 4. Tindakan Butang Naik / Turun / Edit / Padam
    @Override
    public void onMoveUp(int position) {
        if (position <= 0) return;
        ModelJadual semasa = jadualPaparan.get(position);
        ModelJadual atas = jadualPaparan.get(position - 1);

        int idxSemasa = semuaJadual.indexOf(semasa);
        int idxAtas = semuaJadual.indexOf(atas);

        if (idxSemasa != -1 && idxAtas != -1) {
            Collections.swap(semuaJadual, idxSemasa, idxAtas);
            simpanSemuaKeFirebase(semuaJadual);
        }
    }

    @Override
    public void onMoveDown(int position) {
        if (position >= jadualPaparan.size() - 1) return;
        ModelJadual semasa = jadualPaparan.get(position);
        ModelJadual bawah = jadualPaparan.get(position + 1);

        int idxSemasa = semuaJadual.indexOf(semasa);
        int idxBawah = semuaJadual.indexOf(bawah);

        if (idxSemasa != -1 && idxBawah != -1) {
            Collections.swap(semuaJadual, idxSemasa, idxBawah);
            simpanSemuaKeFirebase(semuaJadual);
        }
    }

    @Override
    public void onEdit(ModelJadual item) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 24, 40, 12);

        final EditText etMerah = new EditText(this);
        etMerah.setHint("Nama Sudut Merah");
        etMerah.setText(item.namaMerah);
        layout.addView(etMerah);

        final EditText etKontMerah = new EditText(this);
        etKontMerah.setHint("Kontingen Merah");
        etKontMerah.setText(item.kontingenMerah);
        layout.addView(etKontMerah);

        final EditText etBiru = new EditText(this);
        etBiru.setHint("Nama Sudut Biru");
        etBiru.setText(item.namaBiru);
        layout.addView(etBiru);

        final EditText etKontBiru = new EditText(this);
        etKontBiru.setHint("Kontingen Biru");
        etKontBiru.setText(item.kontingenBiru);
        layout.addView(etKontBiru);

        final EditText etPusingan = new EditText(this);
        etPusingan.setHint("Pusingan (cth: SEPARUH AKHIR)");
        etPusingan.setText(item.pusingan);
        layout.addView(etPusingan);

        final Spinner spArena = new Spinner(this);
        String[] arenas = {"ARENA A", "ARENA B"};
        spArena.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, arenas));
        spArena.setSelection("ARENA B".equalsIgnoreCase(item.arena) ? 1 : 0);
        layout.addView(spArena);

        new AlertDialog.Builder(this)
                .setTitle("Edit Perlawanan #" + item.noPerlawanan)
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    item.namaMerah = etMerah.getText().toString().trim().toUpperCase();
                    item.kontingenMerah = etKontMerah.getText().toString().trim().toUpperCase();
                    item.namaBiru = etBiru.getText().toString().trim().toUpperCase();
                    item.kontingenBiru = etKontBiru.getText().toString().trim().toUpperCase();
                    item.pusingan = etPusingan.getText().toString().trim().toUpperCase();
                    item.arena = spArena.getSelectedItem().toString();

                    mDatabase.child("jadual_tanding").child(item.id).setValue(item);
                    Toast.makeText(this, "Perlawanan dikemas kini!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public void onDelete(ModelJadual item) {
        new AlertDialog.Builder(this)
                .setTitle("Padam Perlawanan #" + item.noPerlawanan)
                .setMessage("Adakah anda pasti mahu memadam perlawanan antara " + item.namaMerah + " vs " + item.namaBiru + "?")
                .setPositiveButton("Padam", (dialog, which) -> {
                    semuaJadual.remove(item);
                    simpanSemuaKeFirebase(semuaJadual);
                    Toast.makeText(this, "Perlawanan dipadam.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // 5. Eksport Jadual ke Fail PDF (Folder Downloads)
    private void eksportJadualKePdf() {
        if (jadualPaparan.isEmpty()) {
            Toast.makeText(this, "Tiada jadual untuk dieksport ke PDF!", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint headerPaint = new Paint();

        int pageWidth = 842;  // A4 Landscape
        int pageHeight = 595;
        int pageNumber = 1;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        headerPaint.setColor(Color.BLACK);
        headerPaint.setTextSize(16f);
        headerPaint.setFakeBoldText(true);
        canvas.drawText("JADUAL PERTANDINGAN SILAT - " + arenaDipilih, 30, 40, headerPaint);

        paint.setTextSize(10f);
        paint.setFakeBoldText(true);
        int y = 75;
        canvas.drawText("NO", 30, y, paint);
        canvas.drawText("KATEGORI", 65, y, paint);
        canvas.drawText("PUSINGAN", 155, y, paint);
        canvas.drawText("SUDUT MERAH", 245, y, paint);
        canvas.drawText("KELAS", 465, y, paint);
        canvas.drawText("SUDUT BIRU", 555, y, paint);
        canvas.drawText("ARENA", 765, y, paint);

        canvas.drawLine(30, y + 6, 810, y + 6, paint);
        y += 24;
        paint.setFakeBoldText(false);

        for (ModelJadual item : jadualPaparan) {
            if (y > pageHeight - 40) {
                pdfDocument.finishPage(page);
                pageNumber++;
                pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 45;
            }

            canvas.drawText(String.valueOf(item.noPerlawanan), 30, y, paint);
            canvas.drawText(item.kategori != null ? item.kategori : "-", 65, y, paint);
            canvas.drawText(item.pusingan != null ? item.pusingan : "-", 155, y, paint);

            String merahText = (item.namaMerah != null ? item.namaMerah : "-") + " (" + (item.kontingenMerah != null ? item.kontingenMerah : "-") + ")";
            if (merahText.length() > 32) merahText = merahText.substring(0, 32) + "...";
            canvas.drawText(merahText, 245, y, paint);

            canvas.drawText((item.kelas != null ? item.kelas : "") + " " + (item.jantina != null ? item.jantina : ""), 465, y, paint);

            String biruText = (item.namaBiru != null ? item.namaBiru : "-") + " (" + (item.kontingenBiru != null ? item.kontingenBiru : "-") + ")";
            if (biruText.length() > 32) biruText = biruText.substring(0, 32) + "...";
            canvas.drawText(biruText, 555, y, paint);

            canvas.drawText(item.arena != null ? item.arena : "-", 765, y, paint);

            y += 22;
        }

        pdfDocument.finishPage(page);

        String fileName = "Jadual_Tanding_" + arenaDipilih.replace(" ", "_") + "_" + System.currentTimeMillis() + ".pdf";
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);

        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "PDF berjaya disimpan di Downloads: " + fileName, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Gagal eksport PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            pdfDocument.close();
        }
    }
}