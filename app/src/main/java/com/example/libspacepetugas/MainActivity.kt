
package com.example.libspacepetugas

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // AKSI CEPAT
        findViewById<TextView>(R.id.btnAksiVerifikasi).setOnClickListener {
            bukaHalaman(DaftarPengajuanMemberActivity::class.java)
        }

        findViewById<TextView>(R.id.btnAksiPeminjaman).setOnClickListener {
            bukaHalaman(TransaksiPeminjamanActivity::class.java)
        }

        findViewById<TextView>(R.id.btnAksiKembali).setOnClickListener {
            bukaHalaman(PengembalianPerpanjanganActivity::class.java)
        }

        findViewById<TextView>(R.id.btnAksiDenda).setOnClickListener {
            bukaHalaman(PengelolaanDendaActivity::class.java)
        }

        // LAPORAN
        findViewById<TextView>(R.id.btnLaporan).setOnClickListener {
            bukaHalaman(LaporanEksporCsvActivity::class.java)
        }

        // ANTREAN MEMBER
        findViewById<TextView>(R.id.btnTinjauBudi).setOnClickListener {
            bukaHalaman(DetailVerifikasiMemberActivity::class.java)
        }

        findViewById<TextView>(R.id.btnTinjauRina).setOnClickListener {
            bukaHalaman(DetailVerifikasiMemberActivity::class.java)
        }

        // PERPANJANGAN
        findViewById<TextView>(R.id.btnSetujuiPerpanjanganDashboard)
            .setOnClickListener {
                tampilkanKonfirmasiPerpanjangan(true)
            }

        findViewById<TextView>(R.id.btnTolakPerpanjanganDashboard)
            .setOnClickListener {
                tampilkanKonfirmasiPerpanjangan(false)
            }

        // NAVIGASI BAWAH
        findViewById<TextView>(R.id.navDashboard).setOnClickListener {
            Toast.makeText(this, "Kamu sedang berada di Dashboard", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.navMember).setOnClickListener {
            bukaHalaman(DaftarPengajuanMemberActivity::class.java)
        }

        findViewById<TextView>(R.id.navTransaksi).setOnClickListener {
            bukaHalaman(TransaksiPeminjamanActivity::class.java)
        }

        findViewById<TextView>(R.id.navDenda).setOnClickListener {
            bukaHalaman(PengelolaanDendaActivity::class.java)
        }

        findViewById<TextView>(R.id.navProfil).setOnClickListener {
            Toast.makeText(
                this,
                "Halaman profil belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun bukaHalaman(activity: Class<*>) {
        val intent = Intent(this, activity)
        startActivity(intent)
    }

    private fun tampilkanKonfirmasiPerpanjangan(disetujui: Boolean) {

        val judul = if (disetujui) {
            "Setujui Perpanjangan?"
        } else {
            "Tolak Perpanjangan?"
        }

        val pesan = if (disetujui) {
            "Apakah kamu yakin ingin menyetujui perpanjangan buku Ahmad Fauzi selama 7 hari?"
        } else {
            "Apakah kamu yakin ingin menolak permintaan perpanjangan buku Ahmad Fauzi?"
        }

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ ->

                val hasil = if (disetujui) {
                    "Perpanjangan berhasil disetujui"
                } else {
                    "Permintaan perpanjangan ditolak"
                }

                Toast.makeText(this, hasil, Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
