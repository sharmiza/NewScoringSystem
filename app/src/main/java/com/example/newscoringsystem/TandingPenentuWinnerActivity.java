package com.example.newscoringsystem;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

public class TandingPenentuWinnerActivity extends DialogFragment {

    private int skorMerah = 0;
    private int skorBiru = 0;
    private String namaMerah = "Pesilat Merah";
    private String namaBiru = "Pesilat Biru";
    private String currentArena;

    private String selectedWinnerCorner = "SERI"; // "RED", "BLUE", atau "SERI"
    private String selectedWinType = "MENANG ANGKA";

    private MaterialCardView cardPilihMerah, cardPilihBiru;
    private MaterialCardView cardWinAngka, cardWinTeknik, cardWinMutlak, cardWinWmp,
            cardWinDiskualifikasi, cardWinUndurDiri, cardWinWalkover;

    private TextView tvSelectedCategoryTitle, tvSelectedCategoryDesc, tvPemenangDipilih;

    public static TandingPenentuWinnerActivity newInstance(int redScore, int blueScore, String redName, String blueName) {
        TandingPenentuWinnerActivity dialog = new TandingPenentuWinnerActivity();
        Bundle args = new Bundle();
        args.putInt("RED_SCORE", redScore);
        args.putInt("BLUE_SCORE", blueScore);
        args.putString("RED_NAME", redName);
        args.putString("BLUE_NAME", blueName);
        dialog.setArguments(args);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_tandingpenentuwinner, container, false);

        if (getArguments() != null) {
            skorMerah = getArguments().getInt("RED_SCORE", 0);
            skorBiru = getArguments().getInt("BLUE_SCORE", 0);
            namaMerah = getArguments().getString("RED_NAME", "Pesilat Merah");
            namaBiru = getArguments().getString("BLUE_NAME", "Pesilat Biru");
            currentArena = getArguments().getString("EXTRA_ARENA");
        }

        // Bind Views
        ImageButton btnCloseDialog = view.findViewById(R.id.btnCloseDialog);
        TextView tvDialogNamaMerah = view.findViewById(R.id.tvDialogNamaMerah);
        TextView tvDialogNamaBiru = view.findViewById(R.id.tvDialogNamaBiru);
        TextView tvDialogSkorMerah = view.findViewById(R.id.tvDialogSkorMerah);
        TextView tvDialogSkorBiru = view.findViewById(R.id.tvDialogSkorBiru);

        cardPilihMerah = view.findViewById(R.id.cardPilihMerah);
        cardPilihBiru = view.findViewById(R.id.cardPilihBiru);

        cardWinAngka = view.findViewById(R.id.cardWinAngka);
        cardWinTeknik = view.findViewById(R.id.cardWinTeknik);
        cardWinMutlak = view.findViewById(R.id.cardWinMutlak);
        cardWinWmp = view.findViewById(R.id.cardWinWmp);
        cardWinDiskualifikasi = view.findViewById(R.id.cardWinDiskualifikasi);
        cardWinUndurDiri = view.findViewById(R.id.cardWinUndurDiri);
        cardWinWalkover = view.findViewById(R.id.cardWinWalkover);

        tvSelectedCategoryTitle = view.findViewById(R.id.tvSelectedCategoryTitle);
        tvSelectedCategoryDesc = view.findViewById(R.id.tvSelectedCategoryDesc);
        tvPemenangDipilih = view.findViewById(R.id.tvPemenangDipilih);

        MaterialButton btnBatalKeputusan = view.findViewById(R.id.btnBatalKeputusan);
        MaterialButton btnSahkanKeputusan = view.findViewById(R.id.btnSahkanKeputusan);

        // Set data awal
        tvDialogNamaMerah.setText(namaMerah);
        tvDialogNamaBiru.setText(namaBiru);
        tvDialogSkorMerah.setText(skorMerah + " PTS");
        tvDialogSkorBiru.setText(skorBiru + " PTS");

        // Auto-pilih pemenang berdasarkan mata tertinggi (jika seri kekal SERI)
        if (skorMerah > skorBiru) {
            pilihSudutPemenang("RED");
        } else if (skorBiru > skorMerah) {
            pilihSudutPemenang("BLUE");
        } else {
            pilihSudutPemenang("SERI");
        }

        // Listeners pilih sudut pemenang secara manual
        cardPilihMerah.setOnClickListener(v -> pilihSudutPemenang("RED"));
        cardPilihBiru.setOnClickListener(v -> pilihSudutPemenang("BLUE"));

        // Listeners 7 kategori kemenangan PERSILAT / PESAKA
        cardWinAngka.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinAngka, "MENANG ANGKA", "1. MENANG ANGKA",
                "Keputusan berdasarkan jumlah mata terkumpul selepas tamat pusingan atau pemutus seri kriteria PERSILAT (Penalti Babak 3, Kualiti Teknik Jatuhan/Tendangan/Pukulan)."
        ));

        cardWinTeknik.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinTeknik, "MENANG TEKNIK (TKO)", "2. MENANG TEKNIK (TKO)",
                "Lawan tidak dapat meneruskan pertandingan atas keputusan doktor pertandingan, permintaan jurulatih (baling tuala), atau perbezaan mata mutlak."
        ));

        cardWinMutlak.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinMutlak, "MENANG MUTLAK (KO)", "3. MENANG MUTLAK (KO)",
                "Lawan terjatuh akibat serangan sah dan gagal bangkit dalam kiraan 10 saat oleh wasit."
        ));

        cardWinWmp.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinWmp, "MENANG WMP", "4. MENANG WASIT MENGHENTIKAN PERTANDINGAN (WMP)",
                "Wasit menghentikan pertandingan kerana ketidakseimbangan kemampuan yang ketara demi keselamatan pesilat."
        ));

        cardWinDiskualifikasi.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinDiskualifikasi, "MENANG DISKUALIFIKASI", "5. MENANG DISKUALIFIKASI",
                "Lawan mendapat Peringatan 3, melakukan pelanggaran berat yang mencederakan lawan, atau melanggar tatatertib kejohanan."
        ));

        cardWinUndurDiri.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinUndurDiri, "MENANG UNDUR DIRI", "6. MENANG UNDUR DIRI",
                "Pesilat lawan menarik diri daripada meneruskan perlawanan ketika pertandingan sedang berlangsung."
        ));

        cardWinWalkover.setOnClickListener(v -> pilihJenisKemenangan(
                cardWinWalkover, "MENANG WALKOVER (WO)", "7. MENANG TANPA BERTANDING (WALKOVER)",
                "Lawan tidak hadir ke gelanggang selepas dipanggil sebanyak 3 kali mengikut jadual rasmi."
        ));

        btnCloseDialog.setOnClickListener(v -> dismiss());
        btnBatalKeputusan.setOnClickListener(v -> dismiss());

        btnSahkanKeputusan.setOnClickListener(v -> simpanKeputusanKeFirebase());

        return view;
    }

    private void pilihSudutPemenang(String corner) {
        selectedWinnerCorner = corner;

        // Reset border sudut
        cardPilihMerah.setStrokeColor(Color.parseColor("#334155"));
        cardPilihBiru.setStrokeColor(Color.parseColor("#334155"));

        if ("RED".equals(corner)) {
            cardPilihMerah.setStrokeColor(Color.parseColor("#EF4444"));
            tvPemenangDipilih.setText("SUDUT MERAH (" + namaMerah + ")");
            tvPemenangDipilih.setTextColor(Color.parseColor("#EF4444"));
        } else if ("BLUE".equals(corner)) {
            cardPilihBiru.setStrokeColor(Color.parseColor("#3B82F6"));
            tvPemenangDipilih.setText("SUDUT BIRU (" + namaBiru + ")");
            tvPemenangDipilih.setTextColor(Color.parseColor("#3B82F6"));
        } else {
            tvPemenangDipilih.setText("SERI");
            tvPemenangDipilih.setTextColor(Color.WHITE);
        }
    }

    private void pilihJenisKemenangan(MaterialCardView selectedCard, String winType, String title, String desc) {
        selectedWinType = winType;
        tvSelectedCategoryTitle.setText(title);
        tvSelectedCategoryDesc.setText(desc);

        // Reset semua border kad kategori
        MaterialCardView[] allCards = {
                cardWinAngka, cardWinTeknik, cardWinMutlak, cardWinWmp,
                cardWinDiskualifikasi, cardWinUndurDiri, cardWinWalkover
        };
        for (MaterialCardView card : allCards) {
            card.setStrokeColor(Color.parseColor("#334155"));
            card.setStrokeWidth(2);
        }

        // Highlight kad yang dipilih dengan warna emas
        selectedCard.setStrokeColor(Color.parseColor("#F59E0B"));
        selectedCard.setStrokeWidth(4);
    }

    private void simpanKeputusanKeFirebase() {
        if (currentArena == null || currentArena.trim().isEmpty()) {
            Toast.makeText(getContext(),
                    "Maklumat arena tidak dijumpai!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference mMatchRef = FirebaseDatabase
                .getInstance("https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("active_arenas")
                .child(currentArena);

        Map<String, Object> keputusanData = new HashMap<>();
        keputusanData.put("pemenangSudut", selectedWinnerCorner);
        keputusanData.put("namaPemenang", "RED".equals(selectedWinnerCorner) ? namaMerah : namaBiru);
        keputusanData.put("jenisKemenangan", selectedWinType);
        keputusanData.put("skorMerah", skorMerah);
        keputusanData.put("skorBiru", skorBiru);
        keputusanData.put("timestamp", ServerValue.TIMESTAMP);

        String teksStatus = "PEMENANG: " + ("RED".equals(selectedWinnerCorner) ? "MERAH" : "BIRU") + " (" + selectedWinType + ")";

        mMatchRef.child("keputusan_rasmi").setValue(keputusanData);
        mMatchRef.child("matchStatus").setValue(teksStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Keputusan Rasmi Disahkan & Disimpan!", Toast.LENGTH_LONG).show();
                    dismiss();
                });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            // Saiz pop-up lebar 90% skrin melintang & latar belakang lutsinar kemas
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
}