package com.example.sampahkrj

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PenarikanUangActivity : AppCompatActivity() {

    private lateinit var tvSaldo: TextView
    private lateinit var spMetodePenarikan: Spinner
    private lateinit var edtNoRekening: EditText
    private lateinit var edtNominal: EditText
    private lateinit var edtCatatan: EditText
    private lateinit var btnKonfirmasiTarik: MaterialButton
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private var currentSaldo: Double = 0.0

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_penarikan_uang)

        tvSaldo = findViewById(R.id.tvSaldo)
        spMetodePenarikan = findViewById(R.id.spMetodePenarikan)
        edtNoRekening = findViewById(R.id.edtNoRekening)
        edtNominal = findViewById(R.id.edtNominal)
        edtCatatan = findViewById(R.id.edtCatatan)
        btnKonfirmasiTarik = findViewById(R.id.btnKonfirmasiTarik)
        val btnBatalPenarikan: MaterialButton = findViewById(R.id.btnBatalPenarikan)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference

        val currentUser = auth.currentUser
        if (currentUser != null) {
            tampilkanSaldo(currentUser.uid)
        } else {
            Toast.makeText(this, "User tidak ditemukan, silakan login ulang.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupSpinner()

        btnKonfirmasiTarik.setOnClickListener {
            lakukanPenarikan(currentUser.uid)
        }

        btnBatalPenarikan.setOnClickListener {
            finish() // Kembali ke activity sebelumnya
        }
    }

    private fun setupSpinner() {
        val metode = arrayOf("Transfer Bank", "E-Wallet", "Cash")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, metode)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMetodePenarikan.adapter = adapter

        spMetodePenarikan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selected = metode[position]
                if (selected == "Cash") {
                    edtNoRekening.setText("Silahkan ambil di kasir")
                    edtNoRekening.isEnabled = false
                } else {
                    edtNoRekening.setText("")
                    edtNoRekening.isEnabled = true
                    edtNoRekening.hint = "Masukkan nomor tujuan"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun tampilkanSaldo(userId: String) {
        val saldoRef = database.child("users").child(userId).child("saldo")

        saldoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                currentSaldo = snapshot.getValue(Double::class.java) ?: 0.0
                tvSaldo.text = formatRupiah(currentSaldo)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PenarikanUangActivity, "Gagal mengambil saldo: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun lakukanPenarikan(userId: String) {
        val nominalStr = edtNominal.text.toString().trim()
        val metode = spMetodePenarikan.selectedItem.toString()
        val noRekening = edtNoRekening.text.toString().trim()
        val catatan = edtCatatan.text.toString().trim()

        if (nominalStr.isEmpty()) {
            Toast.makeText(this, "Masukkan nominal penarikan", Toast.LENGTH_SHORT).show()
            return
        }

        val nominal = nominalStr.toDoubleOrNull()
        if (nominal == null || nominal < 10000) {
            Toast.makeText(this, "Minimal penarikan Rp10.000", Toast.LENGTH_SHORT).show()
            return
        }

        if (nominal > currentSaldo) {
            Toast.makeText(this, "Saldo tidak mencukupi", Toast.LENGTH_SHORT).show()
            return
        }

        if (metode != "Cash" && noRekening.isEmpty()) {
            Toast.makeText(this, "Masukkan nomor rekening/e-wallet", Toast.LENGTH_SHORT).show()
            return
        }

        // Kurangi Saldo di Firebase
        val sisaSaldo = currentSaldo - nominal
        database.child("users").child(userId).child("saldo").setValue(sisaSaldo)
            .addOnSuccessListener {
                // Simpan Data Penarikan
                val penarikanId = database.child("penarikan").child(userId).push().key
                if (penarikanId != null) {
                    val dataPenarikan = mapOf(
                        "id" to penarikanId,
                        "nominal" to nominal,
                        "metode" to metode,
                        "noRekening" to noRekening,
                        "catatan" to catatan,
                        "tanggal" to getCurrentDate(),
                        "status" to "Berhasil" // Bisa diganti "Pending" jika butuh persetujuan admin
                    )
                    database.child("penarikan").child(userId).child(penarikanId).setValue(dataPenarikan)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Penarikan berhasil!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Saldo terpotong tapi gagal menyimpan riwayat: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memproses penarikan: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatRupiah(number: Double): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        return formatRupiah.format(number)
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }
}
