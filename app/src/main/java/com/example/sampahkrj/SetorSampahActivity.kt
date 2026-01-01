package com.example.sampahkrj

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class SetorSampahActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var rgKategori: RadioGroup
    private lateinit var etBerat: EditText
    private lateinit var etHarga: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etAlamat: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnTambah: Button
    private lateinit var btnBatal: Button

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setor_sampah)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference

        etNama = findViewById(R.id.etNama)
        rgKategori = findViewById(R.id.rgKategori)
        etBerat = findViewById(R.id.etBerat)
        etHarga = findViewById(R.id.etHarga)
        etTanggal = findViewById(R.id.etTanggal)
        etAlamat = findViewById(R.id.etAlamat)
        etCatatan = findViewById(R.id.etCatatan)
        btnTambah = findViewById(R.id.btnTambah)
        btnBatal = findViewById(R.id.btnBatal)

        rgKategori.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbPlastik) {
                etHarga.setText("Rp. 15000/kg")
            } else if (checkedId == R.id.rbKertas) {
                etHarga.setText("Rp. 12000/kg")
            }
        }

        btnTambah.setOnClickListener {
            simpanDataKeFirebase()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun simpanDataKeFirebase() {
        val nama = etNama.text.toString().trim()
        val berat = etBerat.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()
        val catatan = etCatatan.text.toString().trim()
        val harga = etHarga.text.toString().trim()

        if (nama.isEmpty() || berat.isEmpty() || tanggal.isEmpty() || alamat.isEmpty()) {
            Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val kategori = when (rgKategori.checkedRadioButtonId) {
            R.id.rbPlastik -> "Plastik"
            R.id.rbKertas -> "Kertas"
            else -> ""
        }

        if (kategori.isEmpty()) {
            Toast.makeText(this, "Pilih kategori sampah", Toast.LENGTH_SHORT).show()
            return
        }

        val currentUser = auth.currentUser
        val userId = currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "Gagal mendapatkan ID pengguna, silakan login ulang.", Toast.LENGTH_SHORT).show()
            return
        }

        val setoranId = database.child("setoran").child(userId).push().key
        if (setoranId == null) {
            Toast.makeText(this, "Gagal membuat ID untuk setoran.", Toast.LENGTH_SHORT).show()
            return
        }

        // Menggunakan data class terpusat: Setoran
        val setoran = Setoran(nama, kategori, berat, harga, tanggal, alamat, catatan)

        database.child("setoran").child(userId).child(setoranId).setValue(setoran)
            .addOnSuccessListener {
                Toast.makeText(this, "Data sampah berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                kosongkanForm()
                updateSaldo(userId, berat, harga)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menyimpan data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun kosongkanForm() {
        etNama.text.clear()
        etBerat.text.clear()
        etTanggal.text.clear()
        etAlamat.text.clear()
        etCatatan.text.clear()
        rgKategori.clearCheck()
        etHarga.text.clear()
    }

    private fun updateSaldo(userId: String, berat: String, hargaPerKg: String) {
        val beratValue = berat.toDoubleOrNull() ?: 0.0
        val hargaValue = hargaPerKg.replace(Regex("[^0-9]"), "").toDoubleOrNull() ?: 0.0
        val pendapatan = beratValue * hargaValue

        val saldoRef = database.child("users").child(userId).child("saldo")

        saldoRef.get().addOnSuccessListener { dataSnapshot ->
            val saldoSaatIni = dataSnapshot.getValue(Double::class.java) ?: 0.0
            val saldoBaru = saldoSaatIni + pendapatan
            saldoRef.setValue(saldoBaru)
        }
    }
}
