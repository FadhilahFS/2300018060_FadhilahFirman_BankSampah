package com.example.sampahkrj

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvKeDaftar: TextView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inisialisasi Firebase Auth dengan cara standar
        auth = FirebaseAuth.getInstance()

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvKeDaftar = findViewById(R.id.tvKeDaftar)

        // Cek apakah pengguna sudah login sebelumnya
        if (auth.currentUser != null) {
            // Jika sudah, langsung navigasi ke DashboardActivity
            val intent = Intent(this, DashboardActivity::class.java)
            intent.putExtra("EXTRA_EMAIL", auth.currentUser?.email)
            startActivity(intent)
            finish()
            return
        }

        btnLogin.setOnClickListener {
            loginDenganFirebase()
        }

        // Jika belum punya akun, arahkan ke halaman Daftar
        tvKeDaftar.setOnClickListener {
            startActivity(Intent(this, DaftarActivity::class.java))
        }
    }

    private fun loginDenganFirebase() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // 1. Validasi input tidak boleh kosong
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan Password tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Proses login dengan Firebase
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Jika login berhasil
                    Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()

                    // Kirim data email dan pindah ke DashboardActivity
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.putExtra("EXTRA_EMAIL", email)
                    startActivity(intent)
                    finish() // Tutup activity ini agar tidak bisa kembali
                } else {
                    // Jika login gagal, tampilkan pesan error
                    Toast.makeText(baseContext, "Autentikasi gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}
