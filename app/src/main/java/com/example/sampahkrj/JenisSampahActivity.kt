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
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class JenisSampahActivity : AppCompatActivity() {

    private lateinit var rvJenisSampah: RecyclerView
    private lateinit var adapter: JenisSampahAdapter
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private val setoranList = mutableListOf<Setoran>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jenis_sampah)

        rvJenisSampah = findViewById(R.id.rvJenisSampah)
        val btnKeluar: Button = findViewById(R.id.btnKeluar)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://banksampahkrj-78f0d-default-rtdb.asia-southeast1.firebasedatabase.app/").reference

        adapter = JenisSampahAdapter(setoranList)
        rvJenisSampah.layoutManager = LinearLayoutManager(this)
        rvJenisSampah.adapter = adapter

        val currentUser = auth.currentUser
        if (currentUser != null) {
            tampilkanDataSetoran(currentUser.uid)
        } else {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
        }

        btnKeluar.setOnClickListener {
            finish()
        }
    }

    private fun tampilkanDataSetoran(userId: String) {
        val setoranRef = database.child("setoran").child(userId)

        setoranRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                setoranList.clear()
                for (data in snapshot.children) {
                    val setoran = data.getValue(Setoran::class.java)
                    if (setoran != null) {
                        setoranList.add(setoran)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@JenisSampahActivity, "Gagal mengambil data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    class JenisSampahAdapter(private val setoranList: List<Setoran>) :
        RecyclerView.Adapter<JenisSampahAdapter.ViewHolder>() {

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvKategori: TextView = itemView.findViewById(android.R.id.text1)
            val tvBeratHarga: TextView = itemView.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val setoran = setoranList[position]
            holder.tvKategori.text = setoran.kategori
            holder.tvBeratHarga.text = "Berat: ${setoran.berat} kg | ${setoran.harga}"
        }

        override fun getItemCount() = setoranList.size
    }
}
