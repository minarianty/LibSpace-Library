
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
import java.util.Locale

class DetailPembayaranActivity : AppCompatActivity() {

    private lateinit var tvNama: TextView
    private lateinit var tvIdDenda: TextView
    private lateinit var tvNominal: TextView
    private lateinit var tvStatus: TextView

    private lateinit var spinnerMetode: Spinner

    private lateinit var layoutTunai: LinearLayout
    private lateinit var layoutQRIS: LinearLayout

    private lateinit var etUangDiterima: EditText
    private lateinit var etCatatan: EditText

    private lateinit var tvKembalian: TextView

    private var nominalDenda = 12000
    private var uangDiterima = 0L
    private var pembayaranTerverifikasi = false
    private var buktiQRISDiperiksa = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_pembayaran)

        initViews()
        ambilDataIntent()
        setupSpinner()
        setupButtons()
    }

    private fun initViews() {
        tvNama = findViewById(R.id.tvNamaPembayaran)
        tvIdDenda = findViewById(R.id.tvIdDendaPembayaran)
        tvNominal = findViewById(R.id.tvNominalPembayaran)
        tvStatus = findViewById(R.id.tvStatusPembayaran)

        spinnerMetode = findViewById(R.id.spinnerMetodePembayaran)

        layoutTunai = findViewById(R.id.layoutPembayaranTunai)
        layoutQRIS = findViewById(R.id.layoutPembayaranQRIS)

        etUangDiterima = findViewById(R.id.etUangDiterima)
        etCatatan = findViewById(R.id.etCatatanPembayaran)

        tvKembalian = findViewById(R.id.tvKembalian)
    }

    private fun ambilDataIntent() {
        val nama = intent.getStringExtra("nama_member")
        val id = intent.getStringExtra("id_denda")
        val nominal = intent.getIntExtra("nominal_denda", 12000)

        if (!nama.isNullOrBlank()) {
            tvNama.text = nama
        }

        if (!id.isNullOrBlank()) {
            tvIdDenda.text = "ID Denda: $id"
        }

        nominalDenda = nominal

        tvNominal.text = "Rp${formatRupiah(nominalDenda)}"
    }

    private fun setupSpinner() {
        val metode = listOf(
            "Tunai / Kasir",
            "QRIS"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            metode
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerMetode.adapter = adapter

        spinnerMetode.onItemSelectedListener =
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
                    if (position == 0) {
                        layoutTunai.visibility = View.VISIBLE
                        layoutQRIS.visibility = View.GONE
                    } else {
                        layoutTunai.visibility = View.GONE
                        layoutQRIS.visibility = View.VISIBLE
                    }
                }
            }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnKembaliDenda).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnHitungKembalian).setOnClickListener {
            hitungKembalian()
        }

        findViewById<Button>(R.id.btnPeriksaQRIS).setOnClickListener {
            periksaQRIS()
        }

        findViewById<Button>(R.id.btnKonfirmasiPembayaran).setOnClickListener {
            konfirmasiPembayaran()
        }
    }

    private fun hitungKembalian() {
        val input = etUangDiterima.text.toString().trim()

        if (input.isEmpty()) {
            etUangDiterima.error = "Masukkan uang yang diterima"
            return
        }

        uangDiterima = input.toLongOrNull() ?: 0L

        if (uangDiterima < nominalDenda) {
            tvKembalian.text = "Uang masih kurang"

            Toast.makeText(
                this,
                "Uang yang diterima belum mencukupi",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val kembalian = uangDiterima - nominalDenda

        tvKembalian.text =
            "Kembalian: Rp${formatRupiah(kembalian)}"
    }

    private fun periksaQRIS() {
        AlertDialog.Builder(this)
            .setTitle("Verifikasi Bukti QRIS")
            .setMessage(
                """
                Pastikan bukti pembayaran QRIS telah diperiksa.

                Periksa:
                1. Nominal pembayaran sesuai tagihan.
                2. Status transaksi berhasil.
                3. Bukti pembayaran sesuai dengan tagihan anggota.

                Lanjutkan verifikasi simulasi?
                """.trimIndent()
            )
            .setPositiveButton("Bukti Sesuai") { _, _ ->
                buktiQRISDiperiksa = true

                Toast.makeText(
                    this,
                    "Pemeriksaan bukti QRIS simulasi berhasil",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiPembayaran() {
        if (pembayaranTerverifikasi) {
            Toast.makeText(
                this,
                "Pembayaran sudah diverifikasi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val metode = spinnerMetode.selectedItem.toString()

        if (spinnerMetode.selectedItemPosition == 0) {
            val input = etUangDiterima.text.toString().trim()

            if (input.isEmpty()) {
                etUangDiterima.error = "Masukkan nominal uang"
                return
            }

            uangDiterima = input.toLongOrNull() ?: 0L

            if (uangDiterima < nominalDenda) {
                Toast.makeText(
                    this,
                    "Uang yang diterima belum mencukupi",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        } else {
            if (!buktiQRISDiperiksa) {
                Toast.makeText(
                    this,
                    "Periksa bukti QRIS terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        val pesan = """
            Nama: ${tvNama.text}

            ID Denda: ${tvIdDenda.text}

            Total: Rp${formatRupiah(nominalDenda)}

            Metode: $metode

            Catatan: ${etCatatan.text.toString().ifBlank { "-" }}

            Konfirmasi pembayaran ini?
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pembayaran")
            .setMessage(pesan)
            .setPositiveButton("Verifikasi") { _, _ ->
                pembayaranTerverifikasi = true
                tampilkanBuktiPembayaran(metode)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun tampilkanBuktiPembayaran(metode: String) {
        tvStatus.text = "Status: Sudah dibayar"

        tvStatus.setTextColor(
            android.graphics.Color.rgb(46, 125, 50)
        )

        val kembalian = if (metode == "Tunai / Kasir") {
            uangDiterima - nominalDenda
        } else {
            0L
        }

        val bukti = """
            LIBSPACE - BUKTI PEMBAYARAN

            Nama Anggota:
            ${tvNama.text}

            ${tvIdDenda.text}

            Nominal:
            Rp${formatRupiah(nominalDenda)}

            Metode Pembayaran:
            $metode

            Kembalian:
            Rp${formatRupiah(kembalian)}

            Status:
            LUNAS

            Petugas:
            Siti Aminah

            Terima kasih telah melakukan pembayaran.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Pembayaran Berhasil")
            .setMessage(bukti)
            .setPositiveButton("Selesai") { _, _ ->
                Toast.makeText(
                    this,
                    "Pembayaran berhasil diverifikasi",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .setNeutralButton("Tutup", null)
            .show()
    }

    private fun formatRupiah(nilai: Long): String {
        return String.format(
            Locale("id", "ID"),
            "%,d",
            nilai
        ).replace(',', '.')
    }

    private fun formatRupiah(nilai: Int): String {
        return formatRupiah(nilai.toLong())
    }
}
