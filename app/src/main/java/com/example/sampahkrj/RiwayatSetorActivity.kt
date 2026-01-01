package com.example.sampahkrj

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RiwayatSetorActivity : AppCompatActivity() {

    private lateinit var rvRiwayatSetor: RecyclerView
    private lateinit var btnKeluar: Button
    private lateinit var adapter: RiwayatAdapter
    private val listRiwayat = mutableListOf<Setoran>() // Menggunakan data class Setoran

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_setor)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/")

        rvRiwayatSetor = findViewById(R.id.rvRiwayatSetor)
        btnKeluar = findViewById(R.id.btnKeluar)

        // Setup RecyclerView
        rvRiwayatSetor.layoutManager = LinearLayoutManager(this)
        adapter = RiwayatAdapter(listRiwayat)
        rvRiwayatSetor.adapter = adapter

        ambilDataRiwayatDariFirebase()

        btnKeluar.setOnClickListener {
            finish()
        }
    }

    private fun ambilDataRiwayatDariFirebase() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User tidak ditemukan, silakan login kembali.", Toast.LENGTH_SHORT).show()
            return
        }

        val riwayatRef = database.getReference("setoran").child(userId)

        riwayatRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listRiwayat.clear()
                for (dataSnapshot in snapshot.children) {
                    val riwayat = dataSnapshot.getValue(Setoran::class.java) // Menggunakan Setoran
                    if (riwayat != null) {
                        listRiwayat.add(riwayat)
                    }
                }
                adapter.notifyDataSetChanged()
                if(listRiwayat.isEmpty()){
                    Toast.makeText(this@RiwayatSetorActivity, "Belum ada riwayat setoran.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RiwayatSetorActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

// --- Adapter untuk RecyclerView ---
class RiwayatAdapter(private val listRiwayat: List<Setoran>) : RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val riwayat = listRiwayat[position]
        val text1 = "${riwayat.kategori} - ${riwayat.berat} kg"
        val text2 = "${riwayat.tanggal} - ${riwayat.harga}"
        holder.text1.text = text1
        holder.text2.text = text2
    }

    override fun getItemCount(): Int = listRiwayat.size

    class RiwayatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val text1: TextView = itemView.findViewById(android.R.id.text1)
        val text2: TextView = itemView.findViewById(android.R.id.text2)
    }
}
