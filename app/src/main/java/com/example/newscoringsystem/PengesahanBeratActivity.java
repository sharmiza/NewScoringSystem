package com.example.newscoringsystem;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class PengesahanBeratActivity extends AppCompatActivity {

    private Spinner spinnerMatch;
    private TextView tvMatchStatus;
    private TextInputEditText etRedAthleteName, etRedTeam, etRedWeight;
    private TextInputEditText etBlueAthleteName, etBlueTeam, etBlueWeight;
    private MaterialButton btnRedValid, btnRedDisqualify;
    private MaterialButton btnBlueValid, btnBlueDisqualify;
    private MaterialButton btnClearSignatureRed, btnClearSignatureBlue;
    private MaterialButton btnSaveWeightVerification, btnBack;

    private SignatureViewActivity signatureRed, signatureBlue;

    private String redStatus = "VALID";
    private String blueStatus = "VALID";

    private DatabaseReference mDatabase;
    private static final String DB_URL = "https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengesahan_berat);

        mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference();

        bindViews();
        setupSpinner();

        btnBack.setOnClickListener(v -> finish());

        // Status Selectors
        btnRedValid.setOnClickListener(v -> redStatus = "VALID");
        btnRedDisqualify.setOnClickListener(v -> redStatus = "DISQUALIFIED");

        btnBlueValid.setOnClickListener(v -> blueStatus = "VALID");
        btnBlueDisqualify.setOnClickListener(v -> blueStatus = "DISQUALIFIED");

        // Clear Signatures
        btnClearSignatureRed.setOnClickListener(v -> signatureRed.clearSignature());
        btnClearSignatureBlue.setOnClickListener(v -> signatureBlue.clearSignature());

        // Save
        btnSaveWeightVerification.setOnClickListener(v -> saveWeightData());
    }

    private void bindViews() {
        spinnerMatch = findViewById(R.id.spinnerMatch);
        tvMatchStatus = findViewById(R.id.tvMatchStatus);

        etRedAthleteName = findViewById(R.id.etRedAthleteName);
        etRedTeam = findViewById(R.id.etRedTeam);
        etRedWeight = findViewById(R.id.etRedWeight);

        etBlueAthleteName = findViewById(R.id.etBlueAthleteName);
        etBlueTeam = findViewById(R.id.etBlueTeam);
        etBlueWeight = findViewById(R.id.etBlueWeight);

        btnRedValid = findViewById(R.id.btnRedValid);
        btnRedDisqualify = findViewById(R.id.btnRedDisqualify);
        btnBlueValid = findViewById(R.id.btnBlueValid);
        btnBlueDisqualify = findViewById(R.id.btnBlueDisqualify);

        signatureRed = findViewById(R.id.signatureRed);
        signatureBlue = findViewById(R.id.signatureBlue);
        btnClearSignatureRed = findViewById(R.id.btnClearSignatureRed);
        btnClearSignatureBlue = findViewById(R.id.btnClearSignatureBlue);

        btnSaveWeightVerification = findViewById(R.id.btnSaveWeightVerification);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupSpinner() {
        String[] matches = {"T-001 • Kelas A PUTRA", "T-002 • Kelas B PUTRA", "T-003 • Kelas C PUTRI"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, matches);
        spinnerMatch.setAdapter(adapter);
    }

    private void saveWeightData() {
        String matchId = "T-001";
        Map<String, Object> weightData = new HashMap<>();

        weightData.put("redAthlete", etRedAthleteName.getText().toString().trim());
        weightData.put("redTeam", etRedTeam.getText().toString().trim());
        weightData.put("redWeight", etRedWeight.getText().toString().trim());
        weightData.put("redStatus", redStatus);

        weightData.put("blueAthlete", etBlueAthleteName.getText().toString().trim());
        weightData.put("blueTeam", etBlueTeam.getText().toString().trim());
        weightData.put("blueWeight", etBlueWeight.getText().toString().trim());
        weightData.put("blueStatus", blueStatus);

        weightData.put("verificationStatus", "DISAHKAN");

        mDatabase.child("weight_verifications").child(matchId).setValue(weightData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        tvMatchStatus.setText("DISAHKAN");
                        Toast.makeText(PengesahanBeratActivity.this, "Pengesahan Berat Berjaya Disimpan!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}