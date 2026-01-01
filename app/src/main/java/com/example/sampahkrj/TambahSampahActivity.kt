package com.example.sampahkrj

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TambahSampahActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var rgKategori: RadioGroup
    private lateinit var rbPlastik: RadioButton
    private lateinit var rbKertas: RadioButton
    private lateinit var etBerat: EditText
    private lateinit var etHarga: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etAlamat: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnTambah: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_sampah)

        // Inisialisasi elemen-elemen UI
        etNama = findViewById(R.id.etNama)
        rgKategori = findViewById(R.id.rgKategori)
        rbPlastik = findViewById(R.id.rbPlastik)
        rbKertas = findViewById(R.id.rbKertas)
        etBerat = findViewById(R.id.etBerat)
        etHarga = findViewById(R.id.etHarga)
        etTanggal = findViewById(R.id.etTanggal)
        etAlamat = findViewById(R.id.etAlamat)
        etCatatan = findViewById(R.id.etCatatan)
        btnTambah = findViewById(R.id.btnTambah)

        // Atur harga sesuai kategori yang dipilih
        rgKategori.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbPlastik) {
                etHarga.setText("Rp. 15000/kg")
            } else if (checkedId == R.id.rbKertas) {
                etHarga.setText("Rp. 12000/kg")
            }
        }

        // Handle tombol tambah
        btnTambah.setOnClickListener {
            val nama = etNama.text.toString()
            val berat = etBerat.text.toString()
            val tanggal = etTanggal.text.toString()
            val alamat = etAlamat.text.toString()
            val catatan = etCatatan.text.toString()

            // Cek jika semua field telah diisi
            if (nama.isEmpty() || berat.isEmpty() || tanggal.isEmpty() || alamat.isEmpty()) {
                Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Mendapatkan kategori yang dipilih
            val kategori = when (rgKategori.checkedRadioButtonId) {
                R.id.rbPlastik -> "Plastik"
                R.id.rbKertas -> "Kertas"
                else -> ""
            }

            // Validasi kategori yang dipilih
            if (kategori.isEmpty()) {
                Toast.makeText(this, "Pilih kategori sampah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Data sampah berhasil ditambahkan", Toast.LENGTH_SHORT).show()

            // Kosongkan form setelah tambah
            etNama.text.clear()
            etBerat.text.clear()
            etTanggal.text.clear()
            etAlamat.text.clear()
            etCatatan.text.clear()
            rgKategori.clearCheck() // Clear pilihan kategori
        }
    }
}