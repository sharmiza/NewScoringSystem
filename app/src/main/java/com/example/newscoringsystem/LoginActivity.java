package com.example.newscoringsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.newscoringsystem.R;
import com.example.newscoringsystem.CompetitionInfoActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etPassword;
    private MaterialButton btnLogin, btnAdminLogin;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    // Default internal email mappings for Firebase Auth
    private static final String USER_EMAIL = "user@silat.com";
    private static final String ADMIN_EMAIL = "admin@silat.com";
    private static final String DB_URL = "https://newscoringsystem-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase Initialization
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference();

        // View Binding
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        // User Login Click
        btnLogin.setOnClickListener(v -> performPasswordLogin(USER_EMAIL, false));

        // Admin Login Click
        btnAdminLogin.setOnClickListener(v -> performPasswordLogin(ADMIN_EMAIL, true));

        try {
            // Membolehkan simpanan offline Firebase (Cache)
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void performPasswordLogin(String email, boolean isAdminAttempt) {
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Sila masukkan kata laluan");
            return;
        }

        // Authenticate with Firebase using internal email mapping
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        String uid = mAuth.getCurrentUser().getUid();
                        verifyUserRole(uid, isAdminAttempt);
                    } else {
                        Toast.makeText(LoginActivity.this, "Kata laluan salah!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void verifyUserRole(String uid, boolean isAdminAttempt) {
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String role = snapshot.child("role").getValue(String.class);

                    if (isAdminAttempt && "admin".equalsIgnoreCase(role)) {
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                        finish();
                    } else if (!isAdminAttempt) {
                        startActivity(new Intent(LoginActivity.this, CompetitionInfoActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Akses Dinafikan: Bukan akaun Admin!", Toast.LENGTH_SHORT).show();
                        mAuth.signOut();
                    }
                } else {
                    // Default fallback if role is not set in Realtime Database yet
                    if (isAdminAttempt) {
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, CompetitionInfoActivity.class));
                    }
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Ralat Pengesahan: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}