
package com.example.libspacepetugas

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PengelolaanDendaActivity : AppCompatActivity() {

    private lateinit var spinnerFilter: Spinner
    private lateinit var etCariDenda: EditText

    private lateinit var cardBudi: LinearLayout
    private lateinit var cardRina: LinearLayout

    private lateinit var tvStatusBudi: TextView
    private lateinit var tvStatusRina: TextView

    private data class DataDenda(
        val nama: String,
        val id: String,
        val nominal: Int,
        val status: String
    )

    private val daftarDenda = listOf(
        DataDenda(
            "Budi Prasetyo",
            "DND-2024-001",
            12000,
            "Menunggu pembayaran"
        ),
        DataDenda(
            "Rina Amelia",
            "DND-2024-002",
            10000,
            "Menunggu verifikasi"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengelolaan_denda)

        initViews()
        setupSpinner()
        setupButtons()
    }

    private fun initViews() {
        spinnerFilter = findViewById(R.id.spinnerFilterDenda)
        etCariDenda = findViewById(R.id.etCariDenda)

        cardBudi = findViewById(R.id.cardDendaBudi)
        cardRina = findViewById(R.id.cardDendaRina)

        tvStatusBudi = findViewById(R.id.tvStatusDendaBudi)
        tvStatusRina = findViewById(R.id.tvStatusDendaRina)
    }

    private fun setupSpinner() {
        val filter = listOf(
            "Semua Status",
            "Belum Dibayar",
            "Menunggu Verifikasi",
            "Sudah Dibayar"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filter
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerFilter.adapter = adapter

        spinnerFilter.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {
                }

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    filterDenda()
                }
            }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnKembaliDashboard).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnCariDenda).setOnClickListener {
            filterDenda()
        }

        findViewById<Button>(R.id.btnDetailDendaBudi).setOnClickListener {
            tampilkanDetailDenda(
                "Budi Prasetyo",
                "DND-2024-001",
                12000,
                tvStatusBudi
            )
        }

        findViewById<Button>(R.id.btnDetailDendaRina).setOnClickListener {
            tampilkanDetailDenda(
                "Rina Amelia",
                "DND-2024-002",
                10000,
                tvStatusRina
            )
        }
    }

    private fun filterDenda() {
        val keyword = etCariDenda.text.toString().trim().lowercase()

        val filter = spinnerFilter.selectedItemPosition

        val budiCocok =
            ("budi prasetyo".contains(keyword) ||
                    "dnd-2024-001".contains(keyword) ||
                    "mem-2024-001".contains(keyword))

        val rinaCocok =
            ("rina amelia".contains(keyword) ||
                    "dnd-2024-002".contains(keyword) ||
                    "mem-2024-002".contains(keyword))

        val budiStatusCocok = when (filter) {
            1 -> tvStatusBudi.text.contains("Menunggu pembayaran")
            2 -> tvStatusBudi.text.contains("Menunggu verifikasi")
            3 -> tvStatusBudi.text.contains("Sudah dibayar")
            else -> true
        }

        val rinaStatusCocok = when (filter) {
            1 -> tvStatusRina.text.contains("Menunggu pembayaran")
            2 -> tvStatusRina.text.contains("Menunggu verifikasi")
            3 -> tvStatusRina.text.contains("Sudah dibayar")
            else -> true
        }

        cardBudi.visibility =
            if (budiCocok && budiStatusCocok) View.VISIBLE else View.GONE

        cardRina.visibility =
            if (rinaCocok && rinaStatusCocok) View.VISIBLE else View.GONE

        if (cardBudi.visibility == View.GONE &&
            cardRina.visibility == View.GONE
        ) {
            Toast.makeText(
                this,
                "Data denda tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun tampilkanDetailDenda(
        nama: String,
        id: String,
        nominal: Int,
        statusView: TextView
    ) {
        val detail = """
            Nama Anggota: $nama

            ID Denda: $id

            Nominal: Rp${formatRupiah(nominal)}

            Status: ${statusView.text}

            Silakan periksa bukti pembayaran atau lanjutkan ke halaman pembayaran.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Detail Denda")
            .setMessage(detail)
            .setPositiveButton("Buka Pembayaran") { _, _ ->
                val intent = android.content.Intent(
                    this,
                    DetailPembayaranActivity::class.java
                )

                intent.putExtra("nama_member", nama)
                intent.putExtra("id_denda", id)
                intent.putExtra("nominal_denda", nominal)

                startActivity(intent)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun formatRupiah(nilai: Int): String {
        return String.format(
            java.util.Locale("id", "ID"),
            "%,d",
            nilai
        ).replace(',', '.')
    }
}
