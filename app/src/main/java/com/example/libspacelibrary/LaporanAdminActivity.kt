package com.example.libspacelibrary

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LaporanAdminActivity : AppCompatActivity() {

    private data class ReportData(
        val transaksi: String,
        val pengguna: String,
        val buku: String,
        val tanggal: String,
        val status: String,
        val kategori: String
    )

    private val reportData = listOf(
        ReportData("TRX-9041", "USR-112", "BK-4402", "24 Okt 2024", "Selesai", "Transaksi Peminjaman"),
        ReportData("TRX-9040", "USR-089", "BK-2190", "23 Okt 2024", "Dipinjam", "Transaksi Peminjaman"),
        ReportData("TRX-9039", "USR-204", "BK-1055", "22 Okt 2024", "Terlambat", "Transaksi Peminjaman"),
        ReportData("TRX-9038", "USR-315", "BK-8821", "21 Okt 2024", "Selesai", "Transaksi Peminjaman")
    )

    private var filteredData = listOf<ReportData>()

    private lateinit var spFilterKategori: Spinner
    private lateinit var spFilterStatus: Spinner
    private lateinit var etCariLaporan: EditText
    private lateinit var tvPeriode: TextView
    private lateinit var tvJumlahBaris: TextView
    private lateinit var tablePreview: TableLayout

    private lateinit var tvTotalTransaksi: TextView
    private lateinit var tvSedangDipinjam: TextView
    private lateinit var tvTepatWaktu: TextView
    private lateinit var tvTerlambat: TextView

    private val localeId = Locale.forLanguageTag("id-ID")
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", localeId)
    private val dataDateFormat = SimpleDateFormat("dd MMM yyyy", localeId)

    private var startDate = Calendar.getInstance().apply {
        set(2024, Calendar.OCTOBER, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    private var endDate = Calendar.getInstance().apply {
        set(2024, Calendar.OCTOBER, 24, 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
    }

    private val kategori = arrayOf(
        "Semua Kategori", "Koleksi Buku", "Koleksi E-book", "Pengguna & Member",
        "Aktivitas Petugas", "Transaksi Peminjaman", "Pengembalian",
        "Denda & Pembayaran", "Blacklist"
    )
    private val status = arrayOf(
        "Semua Status", "Selesai", "Dipinjam", "Terlambat", "Dibatalkan"
    )

    private val chunkIds = intArrayOf(
        R.id.btnKategoriBuku, R.id.btnKategoriEbook, R.id.btnKategoriPengguna,
        R.id.btnKategoriPetugas, R.id.btnKategoriTransaksi, R.id.btnKategoriPengembalian,
        R.id.btnKategoriDenda, R.id.btnKategoriBlacklist
    )

    private val csvLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) exportCSV(uri)
        else AdminUi.toast(this, "Ekspor dibatalkan")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan_admin)

        AdminUi.setup(this, "Laporan", "laporan")

        spFilterKategori = findViewById(R.id.spFilterKategori)
        spFilterStatus = findViewById(R.id.spFilterStatus)
        etCariLaporan = findViewById(R.id.etCariLaporan)
        tvPeriode = findViewById(R.id.tvPeriode)
        tvJumlahBaris = findViewById(R.id.tvJumlahBaris)
        tablePreview = findViewById(R.id.tablePreview)

        tvTotalTransaksi = findViewById(R.id.tvTotalTransaksi)
        tvSedangDipinjam = findViewById(R.id.tvSedangDipinjam)
        tvTepatWaktu = findViewById(R.id.tvTepatWaktu)
        tvTerlambat = findViewById(R.id.tvTerlambat)

        setupSpinners()
        setupChips()
        setupSearch()

        tvPeriode.setOnClickListener { showStartDatePicker() }
        findViewById<View>(R.id.btnResetFilter).setOnClickListener { resetFilter() }

        findViewById<Button>(R.id.btnExportCSV).setOnClickListener {
            findViewById<View>(R.id.cardKonfirmasiEkspor).post {
                findViewById<android.widget.ScrollView>(R.id.scrollLaporan).smoothScrollTo(
                    0, findViewById<View>(R.id.cardKonfirmasiEkspor).top - 40
                )
            }
            AdminUi.toast(this, "Konfirmasi ekspor laporan CSV")
        }
        findViewById<Button>(R.id.btnBatalExport).setOnClickListener {
            AdminUi.toast(this, "Ekspor dibatalkan")
        }
        findViewById<Button>(R.id.btnKonfirmasiExport).setOnClickListener {
            showExportConfirmation()
        }

        updateDateLabel()
        applyFilters()
    }

    private fun setupSpinners() {
        val adapterKategori = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategori)
        adapterKategori.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterKategori.adapter = adapterKategori

        val adapterStatus = ArrayAdapter(this, android.R.layout.simple_spinner_item, status)
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterStatus.adapter = adapterStatus

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val pos = spFilterKategori.selectedItemPosition
                AdminUi.setActiveChip(
                    this@LaporanAdminActivity,
                    chunkIds.toList(),
                    if (pos in 1..8) chunkIds[pos - 1] else -1
                )
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spFilterKategori.onItemSelectedListener = listener
        spFilterStatus.onItemSelectedListener = listener
    }

    private fun setupChips() {
        chunkIds.forEachIndexed { index, id ->
            findViewById<View>(id).setOnClickListener {
                spFilterKategori.setSelection(index + 1)
                AdminUi.setActiveChip(this, chunkIds.toList(), id)
            }
        }
    }

    private fun setupSearch() {
        etCariLaporan.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showStartDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, day ->
                startDate.set(year, month, day, 0, 0, 0)
                startDate.set(Calendar.MILLISECOND, 0)
                if (startDate.after(endDate)) {
                    endDate = startDate.clone() as Calendar
                    endDate.set(Calendar.HOUR_OF_DAY, 23)
                    endDate.set(Calendar.MINUTE, 59)
                    endDate.set(Calendar.SECOND, 59)
                    endDate.set(Calendar.MILLISECOND, 999)
                }
                updateDateLabel()
                applyFilters()
                showEndDatePicker()
            },
            startDate.get(Calendar.YEAR),
            startDate.get(Calendar.MONTH),
            startDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showEndDatePicker() {
        val picker = DatePickerDialog(
            this,
            { _, year, month, day ->
                endDate.set(year, month, day, 23, 59, 59)
                endDate.set(Calendar.MILLISECOND, 999)
                updateDateLabel()
                applyFilters()
            },
            endDate.get(Calendar.YEAR),
            endDate.get(Calendar.MONTH),
            endDate.get(Calendar.DAY_OF_MONTH)
        )
        picker.datePicker.minDate = startDate.timeInMillis
        picker.show()
    }

    private fun updateDateLabel() {
        tvPeriode.text =
            "â–£  Rentang Periode\n${dateFormat.format(startDate.time)} - ${dateFormat.format(endDate.time)}"
    }

    private fun resetFilter() {
        spFilterKategori.setSelection(0)
        spFilterStatus.setSelection(0)
        etCariLaporan.text.clear()
        startDate.set(2024, Calendar.OCTOBER, 1, 0, 0, 0)
        startDate.set(Calendar.MILLISECOND, 0)
        endDate.set(2024, Calendar.OCTOBER, 24, 23, 59, 59)
        endDate.set(Calendar.MILLISECOND, 999)
        updateDateLabel()
        applyFilters()
        AdminUi.toast(this, "Filter berhasil direset")
    }

    private fun applyFilters() {
        val kategoriFilter = spFilterKategori.selectedItem?.toString() ?: "Semua Kategori"
        val statusFilter = spFilterStatus.selectedItem?.toString() ?: "Semua Status"
        val kataKunci = etCariLaporan.text.toString().trim().lowercase()

        filteredData = reportData.filter { data ->
            val tanggal = dataDateFormat.parse(data.tanggal)
            val cocokTanggal = tanggal != null &&
                    tanggal.time >= startDate.timeInMillis && tanggal.time <= endDate.timeInMillis
            val cocokKategori = kategoriFilter == "Semua Kategori" ||
                    data.kategori == kategoriFilter
            val cocokStatus = statusFilter == "Semua Status" || data.status == statusFilter
            val cocokCari = kataKunci.isEmpty() ||
                    data.transaksi.lowercase().contains(kataKunci) ||
                    data.pengguna.lowercase().contains(kataKunci) ||
                    data.buku.lowercase().contains(kataKunci)
            cocokTanggal && cocokKategori && cocokStatus && cocokCari
        }

        tvTotalTransaksi.text = filteredData.size.toString()
        tvSedangDipinjam.text = filteredData.count { it.status == "Dipinjam" }.toString()
        tvTepatWaktu.text = filteredData.count { it.status == "Selesai" }.toString()
        tvTerlambat.text = filteredData.count { it.status == "Terlambat" }.toString()

        tvJumlahBaris.text = "Menampilkan ${filteredData.size} dari 1.284 baris"
        displayTable()
    }

    private fun displayTable() {
        if (tablePreview.childCount > 1) {
            tablePreview.removeViews(1, tablePreview.childCount - 1)
        }
        if (filteredData.isEmpty()) {
            val row = TableRow(this)
            val empty = TextView(this).apply {
                text = "Tidak ada data laporan"
                textSize = 12f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(24, 24, 24, 24)
            }
            row.addView(empty)
            tablePreview.addView(row)
            return
        }

        filteredData.forEachIndexed { index, data ->
            val row = TableRow(this)
            row.setBackgroundColor(
                if (index % 2 == 0) Color.parseColor("#F0F3FF") else Color.WHITE
            )
            val values = listOf(
                data.transaksi, data.pengguna, data.buku, data.tanggal, data.status
            )
            values.forEach { value ->
                row.addView(TextView(this).apply {
                    text = value
                    textSize = 11f
                    setTextColor(
                        if (value == data.transaksi) Color.parseColor("#243E76")
                        else Color.parseColor("#1E293B")
                    )
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(16, 16, 16, 16)
                })
            }
            tablePreview.addView(row)
        }
    }

    private fun showExportConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Ekspor Laporan")
            .setMessage("Ekspor ${filteredData.size} data laporan ke format CSV?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Ekspor") { _, _ -> startExport() }
            .show()
    }

    private fun startExport() {
        if (filteredData.isEmpty()) {
            AdminUi.toast(this, "Tidak ada data untuk diekspor")
            return
        }
        csvLauncher.launch("laporan_admin_libspace_okt2024.csv")
    }

    private fun exportCSV(uri: android.net.Uri) {
        try {
            val out = contentResolver.openOutputStream(uri)
                ?: throw Exception("File tidak dapat dibuka")
            OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                writer.write("ID Transaksi,ID Pengguna,ID Buku,Tanggal,Status\n")
                filteredData.forEach { data ->
                    writer.write(
                        "${data.transaksi},${data.pengguna},${data.buku}," +
                                "${data.tanggal},${data.status}\n"
                    )
                }
            }
            AdminUi.toast(this, "Laporan berhasil diekspor")
        } catch (e: Exception) {
            AdminUi.toast(this, "Gagal mengekspor laporan: ${e.message}")
        }
    }
}
