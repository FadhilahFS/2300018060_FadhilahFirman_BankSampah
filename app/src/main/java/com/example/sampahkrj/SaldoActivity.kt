package com.example.sampahkrj

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.NumberFormat
import java.util.Locale

class SaldoActivity : AppCompatActivity() {

    private lateinit var tvSaldoAmount: TextView
    private lateinit var btnKeluar: Button
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saldo)

        // Inisialisasi Firebase
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/")

        // Inisialisasi elemen UI
        tvSaldoAmount = findViewById(R.id.tvSaldoAmount)
        btnKeluar = findViewById(R.id.btnKeluar)

        ambilSaldoDariFirebase()

        btnKeluar.setOnClickListener {
            finish()
        }
    }

    private fun ambilSaldoDariFirebase() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Gagal mendapatkan ID pengguna. Silakan login kembali.", Toast.LENGTH_SHORT).show()
            tvSaldoAmount.text = "Error"
            return
        }

        val saldoRef = database.getReference("users").child(userId).child("saldo")

        saldoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val saldo = snapshot.getValue(Double::class.java) ?: 0.0

                // Format saldo ke format mata uang Rupiah (misal: 1.000.000)
                val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
                val saldoFormatted = formatter.format(saldo)

                tvSaldoAmount.text = saldoFormatted
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SaldoActivity, "Gagal memuat saldo: ${error.message}", Toast.LENGTH_SHORT).show()
                tvSaldoAmount.text = "Error"
            }
        })
    }
}
