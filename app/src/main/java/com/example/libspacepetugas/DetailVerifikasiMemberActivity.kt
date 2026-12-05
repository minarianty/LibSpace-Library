
package com.example.libspacepetugas

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class DetailVerifikasiMemberActivity : AppCompatActivity() {

    private lateinit var tvNamaMember: TextView
    private lateinit var tvNomorRegistrasi: TextView
    private lateinit var tvStatusVerifikasi: TextView

    private lateinit var cbIdentitas: CheckBox
    private lateinit var cbDokumen: CheckBox
    private lateinit var cbDataLengkap: CheckBox

    private lateinit var etCatatanVerifikasi: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_verifikasi_member)

        tvNamaMember = findViewById(R.id.tvNamaMember)
        tvNomorRegistrasi = findViewById(R.id.tvNomorRegistrasi)
        tvStatusVerifikasi = findViewById(R.id.tvStatusVerifikasi)

        cbIdentitas = findViewById(R.id.cbIdentitas)
        cbDokumen = findViewById(R.id.cbDokumen)
        cbDataLengkap = findViewById(R.id.cbDataLengkap)

        etCatatanVerifikasi = findViewById(R.id.etCatatanVerifikasi)

        // MENERIMA DATA DARI HALAMAN SEBELUMNYA
        val nama = intent.getStringExtra("nama_member")
            ?: "Budi Prasetyo"

        val nomor = intent.getStringExtra("nomor_registrasi")
            ?: "REG-2024-9105"

        tvNamaMember.text = nama
        tvNomorRegistrasi.text = nomor

        // MENYESUAIKAN DATA CONTOH
        when (nama) {
            "Rina Kusuma" -> {
                findViewById<TextView>(R.id.tvNimMember).text = "-"
                findViewById<TextView>(R.id.tvEmailMember).text = "rina@email.com"
                findViewById<TextView>(R.id.tvTeleponMember).text = "082234567890"
                findViewById<TextView>(R.id.tvAlamatMember).text = "Bandung, Jawa Barat"
            }

            "Dimas Anggara" -> {
                findViewById<TextView>(R.id.tvNimMember).text = "3224003"
                findViewById<TextView>(R.id.tvEmailMember).text = "dimas@email.com"
            }

            "Siti Rahmawati" -> {
                findViewById<TextView>(R.id.tvNimMember).text = "-"
                findViewById<TextView>(R.id.tvEmailMember).text = "siti@email.com"
            }
        }

        // LIHAT DOKUMEN
        findViewById<Button>(R.id.btnLihatDokumen).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Pratinjau Dokumen")
                .setMessage(
                    "Nama berkas: dokumen_identitas.jpg\n\n" +
                            "Ini merupakan tampilan simulasi dokumen. " +
                            "File gambar asli belum dihubungkan."
                )
                .setPositiveButton("Tutup", null)
                .show()
        }

        // SETUJUI MEMBER
        findViewById<Button>(R.id.btnSetujuiMember).setOnClickListener {

            if (!cbIdentitas.isChecked ||
                !cbDokumen.isChecked ||
                !cbDataLengkap.isChecked
            ) {
                Toast.makeText(
                    this,
                    "Lengkapi semua checklist pemeriksaan terlebih dahulu",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Setujui Pengajuan?")
                .setMessage(
                    "Apakah kamu yakin ingin menyetujui pendaftaran $nama?\n\n" +
                            "Nomor registrasi: $nomor\n\n" +
                            "Member akan mendapatkan status aktif setelah disetujui."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Setujui") { _, _ ->

                    tvStatusVerifikasi.text = "● DISETUJUI"
                    tvStatusVerifikasi.setBackgroundColor(
                        android.graphics.Color.rgb(225, 243, 232)
                    )
                    tvStatusVerifikasi.setTextColor(
                        android.graphics.Color.rgb(38, 112, 68)
                    )

                    Toast.makeText(
                        this,
                        "Pengajuan $nama berhasil disetujui",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
                .show()
        }

        // TOLAK MEMBER
        findViewById<Button>(R.id.btnTolakMember).setOnClickListener {

            val catatan = etCatatanVerifikasi.text.toString().trim()

            if (catatan.isEmpty()) {
                etCatatanVerifikasi.error =
                    "Isi alasan penolakan terlebih dahulu"
                etCatatanVerifikasi.requestFocus()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Tolak Pengajuan?")
                .setMessage(
                    "Apakah kamu yakin ingin menolak pendaftaran $nama?\n\n" +
                            "Alasan: $catatan"
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tolak") { _, _ ->

                    tvStatusVerifikasi.text = "● DITOLAK"
                    tvStatusVerifikasi.setBackgroundColor(
                        android.graphics.Color.rgb(252, 232, 232)
                    )
                    tvStatusVerifikasi.setTextColor(
                        android.graphics.Color.rgb(186, 26, 26)
                    )

                    Toast.makeText(
                        this,
                        "Pengajuan $nama ditolak",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
                .show()
        }

        // KEMBALI
        findViewById<Button>(R.id.btnKembaliPengajuan).setOnClickListener {
            finish()
        }
    }
}
