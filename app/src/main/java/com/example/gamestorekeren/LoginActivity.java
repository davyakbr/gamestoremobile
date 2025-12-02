package com.example.gamestorekeren;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Pastikan baris ini memanggil layout yang benar!
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("GameStorePrefs", MODE_PRIVATE);

        // Cek Auto-Login: Kalau user sudah ada sesi, langsung lempar ke MainActivity
        if (sharedPreferences.contains("userId")) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // --- PENCARIAN ID (Mencegah NullPointerException) ---
        // ID ini HARUS SAMA dengan yang ada di activity_login.xml
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);       // Pastikan ID ini ada di XML
        btnRegister = findViewById(R.id.btnRegister);   // Pastikan ID ini ada di XML

        // Tombol Login
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi username dan password dulu dong!", Toast.LENGTH_SHORT).show();
            } else {
                if (dbHelper.checkUser(username, password)) {
                    int userId = dbHelper.getUserId(username);

                    // Simpan sesi login
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("userId", userId);
                    editor.putString("username", username); // PENTING: Simpan username buat cek Admin
                    editor.apply();

                    Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                    // Pindah ke Menu Utama
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Username atau Password salah", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Tombol Register
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
