
package com.example.libspacepetugas

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DaftarPengajuanMemberActivity : AppCompatActivity() {

    private lateinit var etCariPengajuan: EditText
    private lateinit var tvJumlahPengajuan: TextView

    private lateinit var cardBudi: LinearLayout
    private lateinit var cardRina: LinearLayout
    private lateinit var cardDimas: LinearLayout
    private lateinit var cardSiti: LinearLayout

    private var filterStatus = "Semua"

    private data class Pengajuan(
        val nama: String,
        val nomor: String,
        val status: String
    )

    private val dataPengajuan = listOf(
        Pengajuan("Budi Prasetyo", "REG-2024-9105", "Pending"),
        Pengajuan("Rina Kusuma", "REG-2024-9104", "Pending"),
        Pengajuan("Dimas Anggara", "REG-2024-9103", "Disetujui"),
        Pengajuan("Siti Rahmawati", "REG-2024-9102", "Ditolak")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_pengajuan_member)

        etCariPengajuan = findViewById(R.id.etCariPengajuan)
        tvJumlahPengajuan = findViewById(R.id.tvJumlahPengajuan)

        cardBudi = findViewById(R.id.cardBudi)
        cardRina = findViewById(R.id.cardRina)
        cardDimas = findViewById(R.id.cardDimas)
        cardSiti = findViewById(R.id.cardSiti)

        // FILTER PERIODE
        val spinnerPeriode = findViewById<android.widget.Spinner>(
            R.id.spinnerPeriodePengajuan
        )

        val periode = arrayOf(
            "Semua Periode",
            "Hari Ini",
            "Minggu Ini",
            "Bulan Ini",
            "Kustom"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            periode
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerPeriode.adapter = adapter

        // PENCARIAN
        etCariPengajuan.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                tampilkanPengajuan()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // FILTER STATUS
        findViewById<Button>(R.id.btnFilterSemua).setOnClickListener {
            filterStatus = "Semua"
            tampilkanPengajuan()
        }

        findViewById<Button>(R.id.btnFilterPending).setOnClickListener {
            filterStatus = "Pending"
            tampilkanPengajuan()
        }

        findViewById<Button>(R.id.btnFilterDisetujui).setOnClickListener {
            filterStatus = "Disetujui"
            tampilkanPengajuan()
        }

        findViewById<Button>(R.id.btnFilterDitolak).setOnClickListener {
            filterStatus = "Ditolak"
            tampilkanPengajuan()
        }

        // DETAIL PENGAJUAN
        findViewById<Button>(R.id.btnDetailAndi).setOnClickListener {
            bukaDetail("Budi Prasetyo", "REG-2024-9105")
        }

        findViewById<Button>(R.id.btnDetailRina).setOnClickListener {
            bukaDetail("Rina Kusuma", "REG-2024-9104")
        }

        findViewById<Button>(R.id.btnDetailDimas).setOnClickListener {
            bukaDetail("Dimas Anggara", "REG-2024-9103")
        }

        findViewById<Button>(R.id.btnDetailSiti).setOnClickListener {
            bukaDetail("Siti Rahmawati", "REG-2024-9102")
        }

        // KEMBALI KE DASHBOARD
        findViewById<Button>(R.id.btnKembaliDashboard).setOnClickListener {
            finish()
        }

        tampilkanPengajuan()
    }

    private fun tampilkanPengajuan() {

        val kataKunci = etCariPengajuan.text.toString().trim()

        val hasil = dataPengajuan.filter { pengajuan ->

            val cocokPencarian =
                pengajuan.nama.contains(kataKunci, ignoreCase = true) ||
                        pengajuan.nomor.contains(kataKunci, ignoreCase = true)

            val cocokStatus =
                filterStatus == "Semua" ||
                        pengajuan.status == filterStatus

            cocokPencarian && cocokStatus
        }

        cardBudi.visibility =
            if (hasil.any { it.nama == "Budi Prasetyo" }) android.view.View.VISIBLE
            else android.view.View.GONE

        cardRina.visibility =
            if (hasil.any { it.nama == "Rina Kusuma" }) android.view.View.VISIBLE
            else android.view.View.GONE

        cardDimas.visibility =
            if (hasil.any { it.nama == "Dimas Anggara" }) android.view.View.VISIBLE
            else android.view.View.GONE

        cardSiti.visibility =
            if (hasil.any { it.nama == "Siti Rahmawati" }) android.view.View.VISIBLE
            else android.view.View.GONE

        tvJumlahPengajuan.text =
            "Menampilkan ${hasil.size} pengajuan"
    }

    private fun bukaDetail(nama: String, nomor: String) {

        val intent = Intent(
            this,
            DetailVerifikasiMemberActivity::class.java
        )

        intent.putExtra("nama_member", nama)
        intent.putExtra("nomor_registrasi", nomor)

        startActivity(intent)
    }
}
