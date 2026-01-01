package com.example.sampahkrj

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var tvSaldo: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference

        val email = intent.getStringExtra("EXTRA_EMAIL")

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        tvSaldo = findViewById(R.id.tvSaldoDashboard)

        tvWelcome.text = "Selamat Datang,"
        tvEmail.text = email ?: "User"

        val currentUser = auth.currentUser
        if (currentUser != null) {
            tampilkanSaldo(currentUser.uid)
            if (email == null) {
                tvEmail.text = currentUser.email
            }
        }

        val btnLogout = findViewById<View>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logout berhasil!", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        val cvLihatLokasi = findViewById<CardView>(R.id.cvLihatLokasi)
        cvLihatLokasi.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:-7.755310,110.361550?q=-7.755310,110.361550(Rumah Daan)")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                Toast.makeText(this, "Google Maps tidak terpasang", Toast.LENGTH_SHORT).show()
            }
        }

        val cvSaldo = findViewById<CardView>(R.id.cvSaldo)
        cvSaldo.setOnClickListener {
            startActivity(Intent(this, SaldoActivity::class.java))
        }

        val cvSetorSampah = findViewById<CardView>(R.id.cvSetorSampah)
        cvSetorSampah.setOnClickListener {
            startActivity(Intent(this, SetorSampahActivity::class.java))
        }

        val cvPenarikanUang = findViewById<CardView>(R.id.cvPenarikanUang)
        cvPenarikanUang.setOnClickListener {
            startActivity(Intent(this, PenarikanUangActivity::class.java))
        }

        val cvRiwayatSetor = findViewById<CardView>(R.id.cvRiwayatSetor)
        cvRiwayatSetor.setOnClickListener {
            startActivity(Intent(this, RiwayatSetorActivity::class.java))
        }

        val cvJenisSampah = findViewById<CardView>(R.id.cvJenisSampah)
        cvJenisSampah.setOnClickListener {
            startActivity(Intent(this, JenisSampahActivity::class.java))
        }
    }

    private fun tampilkanSaldo(userId: String) {
        val saldoRef = database.child("users").child(userId).child("saldo")

        saldoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val saldo = snapshot.getValue(Double::class.java) ?: 0.0
                tvSaldo.text = formatRupiah(saldo)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@DashboardActivity, "Gagal mengambil saldo: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun formatRupiah(number: Double): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        return formatRupiah.format(number)
    }
}
