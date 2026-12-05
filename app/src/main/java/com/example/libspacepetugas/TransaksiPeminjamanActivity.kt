
package com.example.libspacepetugas

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransaksiPeminjamanActivity : AppCompatActivity() {

    private lateinit var spinnerJenisPeminjaman: Spinner
    private lateinit var etNomorMember: EditText
    private lateinit var etNamaMember: EditText
    private lateinit var etKodeBuku: EditText
    private lateinit var etJudulBuku: EditText
    private lateinit var etTanggalPinjam: EditText
    private lateinit var etTanggalKembali: EditText

    private lateinit var tvStatusMember: TextView
    private lateinit var tvKuotaMember: TextView
    private lateinit var tvStokBuku: TextView

    private var memberValid = false
    private var bukuValid = false

    private val dateFormat = SimpleDateFormat(
        "dd-MM-yyyy",
        Locale("id", "ID")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaksi_peminjaman)

        initViews()
        setupSpinner()
        setupTanggal()
        setupButtons()
    }

    private fun initViews() {
        spinnerJenisPeminjaman = findViewById(R.id.spinnerJenisPeminjaman)

        etNomorMember = findViewById(R.id.etNomorMember)
        etNamaMember = findViewById(R.id.etNamaMember)
        etKodeBuku = findViewById(R.id.etKodeBuku)
        etJudulBuku = findViewById(R.id.etJudulBuku)

        etTanggalPinjam = findViewById(R.id.etTanggalPinjam)
        etTanggalKembali = findViewById(R.id.etTanggalKembali)

        tvStatusMember = findViewById(R.id.tvStatusMember)
        tvKuotaMember = findViewById(R.id.tvKuotaMember)
        tvStokBuku = findViewById(R.id.tvStokBuku)
    }

    private fun setupSpinner() {
        val jenisPeminjaman = listOf(
            "Pinjam Pulang",
            "Baca di Tempat"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            jenisPeminjaman
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerJenisPeminjaman.adapter = adapter
    }

    private fun setupTanggal() {
        val hariIni = Calendar.getInstance()

        val tanggalPinjam = dateFormat.format(hariIni.time)

        val tanggalKembali = Calendar.getInstance()
        tanggalKembali.add(Calendar.DAY_OF_MONTH, 7)

        etTanggalPinjam.setText(tanggalPinjam)
        etTanggalKembali.setText(dateFormat.format(tanggalKembali.time))

        etTanggalPinjam.setOnClickListener {
            tampilkanDatePicker(etTanggalPinjam)
        }

        etTanggalKembali.setOnClickListener {
            tampilkanDatePicker(etTanggalKembali)
        }
    }

    private fun tampilkanDatePicker(target: EditText) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                val tanggal = Calendar.getInstance()
                tanggal.set(year, month, dayOfMonth)

                target.setText(dateFormat.format(tanggal.time))

            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun setupButtons() {

        findViewById<Button>(R.id.btnKembaliDashboard).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnValidasiMember).setOnClickListener {
            validasiMember()
        }

        findViewById<Button>(R.id.btnCariBuku).setOnClickListener {
            cariBuku()
        }

        findViewById<Button>(R.id.btnScanBuku).setOnClickListener {
            simulasiScanBuku()
        }

        findViewById<Button>(R.id.btnSimpanPeminjaman).setOnClickListener {
            konfirmasiPeminjaman()
        }
    }

    private fun validasiMember() {
        val nomorMember = etNomorMember.text.toString().trim()

        if (nomorMember.isEmpty()) {
            etNomorMember.error = "Nomor anggota harus diisi"
            return
        }

        // Contoh validasi anggota untuk simulasi aplikasi.
        memberValid = true

        etNamaMember.setText("Budi Prasetyo")

        tvStatusMember.text = "Status anggota: Aktif"
        tvStatusMember.setTextColor(
            android.graphics.Color.rgb(46, 125, 50)
        )

        tvKuotaMember.text = "Kuota peminjaman: 1 dari 3 buku"

        Toast.makeText(
            this,
            "Anggota berhasil divalidasi",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun cariBuku() {
        val kodeBuku = etKodeBuku.text.toString().trim()

        if (kodeBuku.isEmpty()) {
            etKodeBuku.error = "Kode buku harus diisi"
            return
        }

        // Contoh data buku untuk simulasi.
        bukuValid = true

        etJudulBuku.setText("Pemrograman Android untuk Pemula")

        tvStokBuku.text = "Stok tersedia: 5 buku | Lokasi: Rak A-03"

        Toast.makeText(
            this,
            "Buku berhasil ditemukan",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun simulasiScanBuku() {
        val input = EditText(this)
        input.hint = "Masukkan kode barcode buku"

        AlertDialog.Builder(this)
            .setTitle("Scan Barcode Buku")
            .setMessage("Masukkan kode barcode secara manual untuk simulasi.")
            .setView(input)
            .setPositiveButton("Gunakan Kode") { _, _ ->

                val kode = input.text.toString().trim()

                if (kode.isNotEmpty()) {
                    etKodeBuku.setText(kode)
                    cariBuku()
                } else {
                    Toast.makeText(
                        this,
                        "Kode barcode belum diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiPeminjaman() {
        val nomorMember = etNomorMember.text.toString().trim()
        val kodeBuku = etKodeBuku.text.toString().trim()
        val namaMember = etNamaMember.text.toString().trim()
        val judulBuku = etJudulBuku.text.toString().trim()

        if (nomorMember.isEmpty() || !memberValid) {
            Toast.makeText(
                this,
                "Silakan validasi anggota terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (kodeBuku.isEmpty() || !bukuValid) {
            Toast.makeText(
                this,
                "Silakan cari buku terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (etTanggalPinjam.text.isNullOrBlank() ||
            etTanggalKembali.text.isNullOrBlank()
        ) {
            Toast.makeText(
                this,
                "Tanggal peminjaman dan pengembalian harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val jenis = spinnerJenisPeminjaman.selectedItem.toString()

        val tanggalPinjam = etTanggalPinjam.text.toString()
        val tanggalKembali = etTanggalKembali.text.toString()

        val pesan = """
            Pastikan data peminjaman sudah benar.

            Jenis: $jenis
            ID Anggota: $nomorMember
            Nama Anggota: $namaMember
            Kode Buku: $kodeBuku
            Judul Buku: $judulBuku
            Tanggal Pinjam: $tanggalPinjam
            Tanggal Kembali: $tanggalKembali

            Lanjutkan transaksi?
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Peminjaman")
            .setMessage(pesan)
            .setPositiveButton("Konfirmasi") { _, _ ->
                tampilkanBuktiPeminjaman(
                    jenis,
                    nomorMember,
                    namaMember,
                    kodeBuku,
                    judulBuku,
                    tanggalPinjam,
                    tanggalKembali
                )
            }
            .setNegativeButton("Periksa Kembali", null)
            .show()
    }

    private fun tampilkanBuktiPeminjaman(
        jenis: String,
        nomorMember: String,
        namaMember: String,
        kodeBuku: String,
        judulBuku: String,
        tanggalPinjam: String,
        tanggalKembali: String
    ) {

        val bukti = """
            TRANSAKSI PEMINJAMAN LIBSPACE

            Jenis Peminjaman : $jenis

            ID Anggota : $nomorMember
            Nama Anggota : $namaMember

            Kode Buku : $kodeBuku
            Judul Buku : $judulBuku

            Tanggal Pinjam : $tanggalPinjam
            Tanggal Kembali : $tanggalKembali

            Petugas : Siti Aminah

            Status : Berhasil dicatat

            Terima kasih telah menggunakan
            layanan perpustakaan LibSpace.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Bukti Peminjaman")
            .setMessage(bukti)
            .setPositiveButton("Selesai") { _, _ ->
                Toast.makeText(
                    this,
                    "Transaksi simulasi berhasil",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
            .setNeutralButton("Tutup", null)
            .show()
    }
}
