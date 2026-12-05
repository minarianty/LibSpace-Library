package com.example.libspacepetugas

import java.util.Locale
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

class PengembalianPerpanjanganActivity : AppCompatActivity() {

    private lateinit var layoutPengembalian: LinearLayout
    private lateinit var layoutPerpanjangan: LinearLayout

    private lateinit var etCariTransaksi: EditText
    private lateinit var spinnerKondisi: Spinner
    private lateinit var etCatatan: EditText

    private lateinit var tvInfoTransaksi: TextView
    private lateinit var tvRincianDenda: TextView
    private lateinit var tvStatusPerpanjangan: TextView

    private var transaksiDitemukan = false
    private var transaksiSudahDiproses = false
    private var perpanjanganDiproses = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengembalian_perpanjangan)

        initViews()
        setupSpinner()
        setupTabs()
        setupButtons()
    }

    private fun initViews() {
        layoutPengembalian = findViewById(R.id.layoutPengembalian)
        layoutPerpanjangan = findViewById(R.id.layoutPerpanjangan)

        etCariTransaksi = findViewById(R.id.etCariTransaksiKembali)
        spinnerKondisi = findViewById(R.id.spinnerKondisiBuku)
        etCatatan = findViewById(R.id.etCatatanPengembalian)

        tvInfoTransaksi = findViewById(R.id.tvInfoTransaksiKembali)
        tvRincianDenda = findViewById(R.id.tvRincianDendaKembali)
        tvStatusPerpanjangan = findViewById(R.id.tvStatusPerpanjanganBudi)
    }

    private fun setupSpinner() {
        val kondisiBuku = listOf(
            "Baik - Tidak ada denda",
            "Rusak Ringan - Rp10.000",
            "Rusak Berat - Rp25.000",
            "Hilang - Biaya penggantian"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            kondisiBuku
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerKondisi.adapter = adapter

        spinnerKondisi.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                }

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    hitungDenda()
                }
            }
    }

    private fun setupTabs() {
        findViewById<Button>(R.id.btnTabPengembalian).setOnClickListener {
            layoutPengembalian.visibility = View.VISIBLE
            layoutPerpanjangan.visibility = View.GONE
        }

        findViewById<Button>(R.id.btnTabPerpanjangan).setOnClickListener {
            layoutPengembalian.visibility = View.GONE
            layoutPerpanjangan.visibility = View.VISIBLE
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnKembaliDashboard).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnCariTransaksiKembali).setOnClickListener {
            cariTransaksi()
        }

        findViewById<Button>(R.id.btnProsesPengembalian).setOnClickListener {
            prosesPengembalian()
        }

        findViewById<Button>(R.id.btnSetujuiPerpanjangan).setOnClickListener {
            prosesPerpanjangan(true)
        }

        findViewById<Button>(R.id.btnTolakPerpanjangan).setOnClickListener {
            prosesPerpanjangan(false)
        }
    }

    private fun cariTransaksi() {
        val keyword = etCariTransaksi.text.toString().trim()

        if (keyword.isEmpty()) {
            etCariTransaksi.error = "Masukkan ID transaksi atau anggota"
            return
        }

        // Data transaksi contoh untuk simulasi.
        transaksiDitemukan = true
        transaksiSudahDiproses = false

        tvInfoTransaksi.text = """
            ID Transaksi: TRX-2024-001

            Anggota: Budi Prasetyo
            ID Anggota: MEM-2024-001

            Buku: Pemrograman Android untuk Pemula
            Tanggal Pinjam: 1 Oktober 2024
            Jatuh Tempo: 8 Oktober 2024

            Keterlambatan: 6 hari
            Denda Keterlambatan: Rp12.000
        """.trimIndent()

        hitungDenda()

        Toast.makeText(
            this,
            "Transaksi berhasil ditemukan",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun hitungDenda() {
        val dendaKeterlambatan = if (transaksiDitemukan) 12000 else 0

        val dendaKondisi = when (spinnerKondisi.selectedItemPosition) {
            1 -> 10000
            2 -> 25000
            3 -> 0
            else -> 0
        }

        val keteranganKondisi = when (spinnerKondisi.selectedItemPosition) {
            1 -> "Rusak ringan"
            2 -> "Rusak berat"
            3 -> "Hilang - biaya penggantian belum dihitung"
            else -> "Baik"
        }

        val total = dendaKeterlambatan + dendaKondisi

        tvRincianDenda.text = """
            RINCIAN DENDA

            Keterlambatan: Rp${formatRupiah(dendaKeterlambatan)}
            Kondisi buku ($keteranganKondisi): Rp${formatRupiah(dendaKondisi)}

            Total sementara: Rp${formatRupiah(total)}
        """.trimIndent()
    }

    private fun prosesPengembalian() {
        if (!transaksiDitemukan) {
            Toast.makeText(
                this,
                "Cari transaksi terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (transaksiSudahDiproses) {
            Toast.makeText(
                this,
                "Transaksi ini sudah diproses",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val kondisi = spinnerKondisi.selectedItem.toString()
        val catatan = etCatatan.text.toString().trim()

        val posisiKondisi = spinnerKondisi.selectedItemPosition

        if (posisiKondisi == 3) {
            AlertDialog.Builder(this)
                .setTitle("Buku Hilang")
                .setMessage(
                    "Buku dinyatakan hilang. Biaya penggantian dan administrasi harus ditentukan sesuai ketentuan perpustakaan oleh petugas yang berwenang."
                )
                .setPositiveButton("Lanjutkan") { _, _ ->
                    tampilkanKonfirmasiPengembalian(
                        kondisi,
                        catatan,
                        "Biaya penggantian belum dihitung"
                    )
                }
                .setNegativeButton("Batal", null)
                .show()
            return
        }

        val dendaKondisi = when (posisiKondisi) {
            1 -> 10000
            2 -> 25000
            else -> 0
        }

        val totalDenda = 12000 + dendaKondisi

        tampilkanKonfirmasiPengembalian(
            kondisi,
            catatan,
            "Rp${formatRupiah(totalDenda)}"
        )
    }

    private fun tampilkanKonfirmasiPengembalian(
        kondisi: String,
        catatan: String,
        totalDenda: String
    ) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pengembalian")
            .setMessage(
                """
                Kondisi: $kondisi

                Catatan: ${if (catatan.isEmpty()) "-" else catatan}

                Total denda: $totalDenda

                Lanjutkan proses pengembalian?
                """.trimIndent()
            )
            .setPositiveButton("Proses") { _, _ ->
                transaksiSudahDiproses = true

                AlertDialog.Builder(this)
                    .setTitle("Pengembalian Berhasil")
                    .setMessage(
                        """
                        Buku berhasil dicatat sebagai dikembalikan.

                        Total denda: $totalDenda

                        Status transaksi: Selesai
                        """.trimIndent()
                    )
                    .setPositiveButton("Selesai", null)
                    .show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun prosesPerpanjangan(disetujui: Boolean) {
        if (perpanjanganDiproses) {
            Toast.makeText(
                this,
                "Permohonan sudah diproses",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val judul = if (disetujui) {
            "Setujui Perpanjangan"
        } else {
            "Tolak Perpanjangan"
        }

        val pesan = if (disetujui) {
            "Setujui tambahan masa peminjaman selama 7 hari untuk Budi Prasetyo?"
        } else {
            "Apakah kamu yakin ingin menolak permohonan perpanjangan Budi Prasetyo?"
        }

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("Ya, Lanjutkan") { _, _ ->

                perpanjanganDiproses = true

                if (disetujui) {
                    tvStatusPerpanjangan.text =
                        "Status: Disetujui - Tambahan 7 hari"

                    tvStatusPerpanjangan.setTextColor(
                        android.graphics.Color.rgb(46, 125, 50)
                    )
                } else {
                    tvStatusPerpanjangan.text =
                        "Status: Ditolak"

                    tvStatusPerpanjangan.setTextColor(
                        android.graphics.Color.rgb(185, 74, 72)
                    )
                }

                Toast.makeText(
                    this,
                    if (disetujui) {
                        "Perpanjangan berhasil disetujui"
                    } else {
                        "Permohonan berhasil ditolak"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatRupiah(nilai: Int): String {
        return String.format(
            Locale("id", "ID"),
            "%,d",
            nilai
        ).replace(',', '.')
    }
}
