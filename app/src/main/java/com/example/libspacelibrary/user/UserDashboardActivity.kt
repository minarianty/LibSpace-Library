package com.example.libspacelibrary.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.borrowing.BorrowingActivity
import com.example.libspacelibrary.catalog.CatalogActivity
import com.example.libspacelibrary.membership.MembershipActivity
import com.example.libspacelibrary.notification.NotificationsActivity
import com.example.libspacelibrary.auth.LoginActivity

class UserDashboardActivity : AppCompatActivity() {
    private lateinit var tvStatus: TextView
    private lateinit var tvStatusDescription: TextView
    private lateinit var tvMemberCode: TextView
    private lateinit var btnMembership: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!UserSession.isLoggedIn(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_user_dashboard)

        findViewById<TextView>(R.id.tvGreeting).text = "Halo, ${UserSession.name(this)}!"
        tvStatus = findViewById(R.id.tvAccountStatus)
        tvStatusDescription = findViewById(R.id.tvStatusDescription)
        tvMemberCode = findViewById(R.id.tvMemberCode)
        btnMembership = findViewById(R.id.btnMembership)

        findViewById<Button>(R.id.btnBrowseCatalog).setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }
        findViewById<Button>(R.id.btnOpenBorrowing).setOnClickListener {
            startActivity(Intent(this, BorrowingActivity::class.java))
        }
        findViewById<Button>(R.id.btnOpenNotifications).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
        btnMembership.setOnClickListener {
            startActivity(Intent(this, MembershipActivity::class.java))
        }

        // Tombol simulasi status disembunyikan dari tampilan pengguna biasa.
        listOf(
            R.id.tvSimulationLabel,
            R.id.btnStateActive, R.id.btnStatePending,
            R.id.btnStateExpired, R.id.btnStateNonMember
        ).forEach { findViewById<View>(it)?.visibility = View.GONE }

        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "home")
        renderDashboard()
    }

    override fun onResume() {
        super.onResume()
        if (::tvStatus.isInitialized) renderDashboard()
    }

    private fun renderDashboard() {
        findViewById<TextView>(R.id.tvGreeting).text = "Halo, ${UserSession.name(this)}!"
        renderStatus()

        val loans = LocalLibraryStore.getLoans(this)
        val ebookCount = loans.count { it.type == "EBOOK" && it.status == "ACTIVE" }
        val physicalCount = loans.count {
            it.type == "PHYSICAL" && it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
        }
        findViewById<TextView>(R.id.tvDashboardEbookCount).text = "$ebookCount / 3"
        findViewById<TextView>(R.id.tvDashboardPhysicalCount).text = "$physicalCount / 3"
        findViewById<Button>(R.id.btnOpenNotifications).text =
            "Lihat Notifikasi (${LocalLibraryStore.unreadNotificationCount(this)} belum dibaca)"
    }

    private fun renderStatus() {
        when (UserSession.membershipStatus(this)) {
            "ACTIVE" -> {
                tvStatus.text = "Member Aktif"
                tvStatusDescription.text = "Keanggotaan aktif. Anda dapat mengajukan peminjaman E-book dan buku fisik."
                tvMemberCode.text = "LIB-${UserSession.email(this).hashCode().toString().takeLast(6)}"
                btnMembership.text = "Lihat Kartu Member"
            }
            "PENDING" -> {
                tvStatus.text = "Pengajuan Diproses"
                tvStatusDescription.text = "Berkas keanggotaan sedang diperiksa oleh Petugas."
                tvMemberCode.text = "Menunggu verifikasi"
                btnMembership.text = "Cek Status Pengajuan"
            }
            "EXPIRED" -> {
                tvStatus.text = "Member Expired"
                tvStatusDescription.text = "Masa keanggotaan berakhir. Anda dapat mengajukan perpanjangan."
                tvMemberCode.text = "Status: Kedaluwarsa"
                btnMembership.text = "Perpanjang Keanggotaan"
            }
            else -> {
                tvStatus.text = "Non-Member"
                tvStatusDescription.text = "Akun terdaftar. Anda tetap dapat meminjam E-book dan mengajukan baca di tempat."
                tvMemberCode.text = "Akun terdaftar"
                btnMembership.text = "Daftar Menjadi Member"
            }
        }
    }
}
