
package com.example.libspacepetugas

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LaporanEksporCsvActivity : AppCompatActivity() {

    private lateinit var spinnerKategori: Spinner
    private lateinit var spinnerStatus: Spinner

    private lateinit var etTanggalMulai: EditText
    private lateinit var etTanggalAkhir: EditText

    private lateinit var tableLaporan: TableLayout
    private lateinit var tvJumlahData: TextView

    private val dateFormat = SimpleDateFormat(
        "dd-MM-yyyy",
        Locale("id", "ID")
    )

    private data class Transaksi(
        val id: String,
        val memberId: String,
        val nama: String,
        val kodeBuku: String,
        val judul: String,
        val tanggalPinjam: String,
        val jatuhTempo: String,
        val tanggalKembali: String,
        val status: String,
        val dendaId: String,
        val petugas: String
    )

    private val daftarTransaksi = listOf(
        Transaksi(
            "TRX-001",
            "MEM-001",
            "Budi Prasetyo",
            "BK-001",
            "Pemrograman Android",
            "01-10-2024",
            "08-10-2024",
            "14-10-2024",
            "Terlambat",
            "DND-001",
            "Siti Aminah"
        ),
        Transaksi(
            "TRX-002",
            "MEM-002",
            "Rina Amelia",
            "BK-002",
            "Basis Data",
            "02-10-2024",
            "09-10-2024",
            "08-10-2024",
            "Tepat Waktu",
            "-",
            "Siti Aminah"
        ),
        Transaksi(
            "TRX-003",
            "MEM-003",
            "Dimas Saputra",
            "BK-003",
            "Analisis Sistem",
            "03-10-2024",
            "10-10-2024",
            "10-10-2024",
            "Tepat Waktu",
            "-",
            "Siti Aminah"
        )
    )

    private var dataDitampilkan = daftarTransaksi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan_ekspor_csv)

        initViews()
        setupSpinner()
        setupTanggal()
        setupButtons()
        tampilkanTabel(dataDitampilkan)
    }

    private fun initViews() {
        spinnerKategori = findViewById(R.id.spinnerKategoriLaporan)
        spinnerStatus = findViewById(R.id.spinnerStatusLaporan)

        etTanggalMulai = findViewById(R.id.etTanggalMulaiLaporan)
        etTanggalAkhir = findViewById(R.id.etTanggalAkhirLaporan)

        tableLaporan = findViewById(R.id.tableLaporan)
        tvJumlahData = findViewById(R.id.tvJumlahDataLaporan)
    }

    private fun setupSpinner() {
        val kategori = listOf(
            "Transaksi Peminjaman",
            "Pengembalian Buku",
            "Pendaftaran Anggota",
            "Perpanjangan Peminjaman",
            "Denda dan Keuangan",
            "Baca di Tempat"
        )

        val status = listOf(
            "Semua Status",
            "Tepat Waktu",
            "Terlambat"
        )

        spinnerKategori.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            kategori
        ).also {
            it.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }

        spinnerStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            status
        ).also {
            it.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    private fun setupTanggal() {
        val calendar = Calendar.getInstance()

        val akhir = dateFormat.format(calendar.time)

        calendar.add(Calendar.DAY_OF_MONTH, -30)

        val mulai = dateFormat.format(calendar.time)

        etTanggalMulai.setText(mulai)
        etTanggalAkhir.setText(akhir)

        etTanggalMulai.setOnClickListener {
            tampilkanDatePicker(etTanggalMulai)
        }

        etTanggalAkhir.setOnClickListener {
            tampilkanDatePicker(etTanggalAkhir)
        }
    }

    private fun tampilkanDatePicker(target: EditText) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                val tanggal = Calendar.getInstance()
                tanggal.set(year, month, day)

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

        findViewById<Button>(R.id.btnTampilkanLaporan).setOnClickListener {
            filterLaporan()
        }

        findViewById<Button>(R.id.btnEksporCSV).setOnClickListener {
            eksporCSV()
        }
    }

    private fun filterLaporan() {
        val status = spinnerStatus.selectedItem.toString()

        val mulai = etTanggalMulai.text.toString()
        val akhir = etTanggalAkhir.text.toString()

        if (mulai.isBlank() || akhir.isBlank()) {
            Toast.makeText(
                this,
                "Tanggal laporan harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val format = SimpleDateFormat(
            "dd-MM-yyyy",
            Locale("id", "ID")
        )

        val tanggalMulai = format.parse(mulai)
        val tanggalAkhir = format.parse(akhir)

        if (tanggalMulai == null || tanggalAkhir == null) {
            Toast.makeText(
                this,
                "Format tanggal tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tanggalMulai.after(tanggalAkhir)) {
            Toast.makeText(
                this,
                "Tanggal mulai tidak boleh melewati tanggal akhir",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        dataDitampilkan = daftarTransaksi.filter { transaksi ->

            val tanggalTransaksi = format.parse(transaksi.tanggalPinjam)

            val sesuaiTanggal = tanggalTransaksi != null &&
                    !tanggalTransaksi.before(tanggalMulai) &&
                    !tanggalTransaksi.after(tanggalAkhir)

            val sesuaiStatus = when (status) {
                "Tepat Waktu" -> transaksi.status == "Tepat Waktu"
                "Terlambat" -> transaksi.status == "Terlambat"
                else -> true
            }

            sesuaiTanggal && sesuaiStatus
        }

        tampilkanTabel(dataDitampilkan)

        Toast.makeText(
            this,
            "Laporan berhasil diperbarui",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun tampilkanTabel(data: List<Transaksi>) {
        tableLaporan.removeAllViews()

        val header = listOf(
            "ID Transaksi",
            "Nama Anggota",
            "Judul Buku",
            "Tgl Pinjam",
            "Jatuh Tempo",
            "Tgl Kembali",
            "Status"
        )

        tambahBaris(header, true)

        data.forEach { transaksi ->
            tambahBaris(
                listOf(
                    transaksi.id,
                    transaksi.nama,
                    transaksi.judul,
                    transaksi.tanggalPinjam,
                    transaksi.jatuhTempo,
                    transaksi.tanggalKembali,
                    transaksi.status
                ),
                false
            )
        }

        if (data.isEmpty()) {
            tambahBaris(
                listOf(
                    "-",
                    "Tidak ada data",
                    "-",
                    "-",
                    "-",
                    "-",
                    "-"
                ),
                false
            )
        }

        tvJumlahData.text =
            "Menampilkan ${data.size} data transaksi"
    }

    private fun tambahBaris(
        isi: List<String>,
        header: Boolean
    ) {
        val row = TableRow(this)

        isi.forEach { nilai ->
            val cell = TextView(this)

            cell.text = nilai
            cell.textSize = 12f
            cell.setPadding(14, 14, 14, 14)
            cell.gravity = Gravity.CENTER_VERTICAL

            if (header) {
                cell.setBackgroundColor(
                    Color.rgb(36, 62, 118)
                )
                cell.setTextColor(Color.WHITE)
                cell.setTypeface(null, android.graphics.Typeface.BOLD)
            } else {
                cell.setBackgroundColor(Color.WHITE)
                cell.setTextColor(
                    Color.rgb(70, 70, 70)
                )
            }

            row.addView(cell)
        }

        tableLaporan.addView(row)
    }

    private fun eksporCSV() {
        if (dataDitampilkan.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada data untuk diekspor",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val namaFile = "laporan_sirkulasi_libspace_okt_2024.csv"

        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, namaFile)
        }

        startActivityForResult(intent, 1001)
    }

    @Deprecated("Menggunakan hasil pemilihan dokumen Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return

            simpanCSV(uri)
        }
    }

    private fun simpanCSV(uri: Uri) {
        try {
            val outputStream = contentResolver.openOutputStream(uri)

            if (outputStream == null) {
                Toast.makeText(
                    this,
                    "File tidak dapat dibuat",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->

                writer.write(
                    "\uFEFFID_Transaksi,Member_ID,Nama_Peminjam,Kode_Buku,Judul_Buku,Tgl_Pinjam,Jatuh_Tempo,Tgl_Kembali,Status,Denda_ID,Petugas_Pencatat"
                )

                writer.newLine()

                dataDitampilkan.forEach { transaksi ->

                    val baris = listOf(
                        transaksi.id,
                        transaksi.memberId,
                        transaksi.nama,
                        transaksi.kodeBuku,
                        transaksi.judul,
                        transaksi.tanggalPinjam,
                        transaksi.jatuhTempo,
                        transaksi.tanggalKembali,
                        transaksi.status,
                        transaksi.dendaId,
                        transaksi.petugas
                    )

                    writer.write(
                        baris.joinToString(",") {
                            "\"${it.replace("\"", "\"\"")}\""
                        }
                    )

                    writer.newLine()
                }
            }

            Toast.makeText(
                this,
                "Laporan CSV berhasil disimpan",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Gagal menyimpan CSV: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
