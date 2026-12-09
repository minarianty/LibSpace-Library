package com.example.libspacelibrary.membership

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.UserSession

class MembershipActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership)
        findViewById<TextView>(R.id.tvMemberName).text = UserSession.name(this)
        findViewById<TextView>(R.id.tvMemberEmail).text = UserSession.email(this)

        val tvStatus = findViewById<TextView>(R.id.tvMembershipStatus)
        val tvDescription = findViewById<TextView>(R.id.tvMembershipDescription)
        val tvValidity = findViewById<TextView>(R.id.tvMembershipValidity)
        val btnAction = findViewById<Button>(R.id.btnMembershipAction)
        val btnApplication = findViewById<Button>(R.id.btnApplicationStatus)

        when (UserSession.membershipStatus(this)) {
            "ACTIVE" -> {
                tvStatus.text = "MEMBER AKTIF"
                tvDescription.text = "Keanggotaan aktif. Anda dapat meminjam buku fisik dan E-book sesuai ketentuan."
                tvValidity.text = "Masa berlaku: 1 tahun sejak disetujui petugas"
                btnAction.text = "Perpanjang Keanggotaan"
                btnAction.setOnClickListener { openApplication() }
                btnApplication.text = "Informasi Masa Berlaku"
                btnApplication.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Masa Berlaku Member")
                        .setMessage("Masa keanggotaan Member berlaku selama 1 tahun sejak disetujui Petugas. Perpanjangan dapat diajukan sebelum atau setelah masa berlaku berakhir.")
                        .setPositiveButton("Tutup", null)
                        .show()
                }
            }
            "PENDING" -> {
                tvStatus.text = "MENUNGGU VERIFIKASI"
                tvDescription.text = "Pengajuan keanggotaan sedang diperiksa oleh petugas."
                tvValidity.text = "Estimasi pemeriksaan maksimal 1 × 24 jam kerja"
                btnAction.text = "Lihat Status Pengajuan"
                btnAction.setOnClickListener { startActivity(Intent(this, MembershipSubmittedActivity::class.java)) }
                btnApplication.text = "Hubungi Petugas"
                btnApplication.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Verifikasi Keanggotaan")
                        .setMessage("Pengajuan Anda sedang menunggu pemeriksaan Petugas. Status akan berubah setelah Petugas menyelesaikan verifikasi.")
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
            }
            "EXPIRED" -> {
                tvStatus.text = "STATUS KARTU: NONAKTIF"
                tvDescription.text = "Masa keanggotaan telah berakhir. Ajukan perpanjangan untuk mengaktifkan kembali fasilitas Member."
                tvValidity.text = "Masa berlaku telah berakhir"
                btnAction.text = "Perpanjang Keanggotaan Sekarang"
                btnAction.setOnClickListener { openApplication() }
                btnApplication.text = "Riwayat Keanggotaan Sebelumnya"
                btnApplication.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Perpanjangan Keanggotaan")
                        .setMessage("Ajukan perpanjangan melalui tombol di atas. Persetujuan dan tanggal aktif kembali ditetapkan oleh Petugas.")
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
            }
            else -> {
                tvStatus.text = "NON-MEMBER / PENGGUNA UMUM"
                tvDescription.text = "Akun terdaftar sebagai Non-Member. Anda tetap dapat meminjam E-book dan membaca buku fisik di tempat."
                tvValidity.text = "Pendaftaran Member gratis"
                btnAction.text = "Daftar Menjadi Anggota Sekarang"
                btnAction.setOnClickListener { openApplication() }
                btnApplication.text = "Syarat & Ketentuan"
                btnApplication.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Syarat & Ketentuan Member")
                        .setMessage("Pendaftaran Member gratis dan berlaku selama 1 tahun setelah disetujui Petugas. Member Aktif dapat meminjam maksimal 3 buku fisik selama 7 hari, dengan satu kali perpanjangan selama 7 hari. Semua akun terdaftar dapat meminjam maksimal 3 E-book selama 14 hari.")
                        .setPositiveButton("Tutup", null)
                        .show()
                }
            }
        }
        findViewById<Button>(R.id.btnMembershipBack).setOnClickListener { finish() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "profile")
    }

    private fun openApplication() {
        startActivity(Intent(this, MembershipApplicationActivity::class.java))
    }
}
