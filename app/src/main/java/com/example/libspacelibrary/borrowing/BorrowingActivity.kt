package com.example.libspacelibrary.borrowing

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.fines.FinesActivity
import com.google.android.material.card.MaterialCardView

class BorrowingActivity : AppCompatActivity() {
    private lateinit var panelEbook: LinearLayout
    private lateinit var panelPhysical: LinearLayout
    private lateinit var panelHistory: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!UserSession.isLoggedIn(this)) {
            startActivity(Intent(this, com.example.libspacelibrary.auth.LoginActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_borrowing)

        panelEbook = findViewById(R.id.panelEbook)
        panelPhysical = findViewById(R.id.panelPhysical)
        panelHistory = findViewById(R.id.panelBorrowHistory)

        findViewById<Button>(R.id.btnTabEbook).setOnClickListener { showPanel(panelEbook) }
        findViewById<Button>(R.id.btnTabPhysical).setOnClickListener { showPanel(panelPhysical) }
        findViewById<Button>(R.id.btnTabBorrowHistory).setOnClickListener { showPanel(panelHistory) }
        findViewById<Button>(R.id.btnOpenFineDetail).setOnClickListener {
            startActivity(Intent(this, FinesActivity::class.java))
        }

        findViewById<TextView>(R.id.tvBorrowGreeting).text = "Peminjaman Saya, ${UserSession.name(this)}"
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "borrow")
        showPanel(panelEbook)
        renderLoans()
    }

    override fun onResume() {
        super.onResume()
        if (::panelEbook.isInitialized) renderLoans()
    }

    private fun showPanel(panel: View) {
        panelEbook.visibility = if (panel == panelEbook) View.VISIBLE else View.GONE
        panelPhysical.visibility = if (panel == panelPhysical) View.VISIBLE else View.GONE
        panelHistory.visibility = if (panel == panelHistory) View.VISIBLE else View.GONE
    }

    private fun renderLoans() {
        val loans = LocalLibraryStore.getLoans(this)
        val ebookLoans = loans.filter { it.type == "EBOOK" && it.status == "ACTIVE" }
        val physicalLoans = loans.filter {
            it.type == "PHYSICAL" && it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
        } + loans.filter { it.type == "ONSITE" && it.status in setOf("PENDING", "APPROVED") }
        val historyLoans = loans.filter { it.status in setOf("RETURNED", "EXPIRED", "REJECTED") }

        findViewById<TextView>(R.id.tvBorrowEbookCount).text = "${ebookLoans.size} / 3"
        findViewById<TextView>(R.id.tvBorrowPhysicalCount).text =
            "${physicalLoans.count { it.type == "PHYSICAL" }} / 3"
        findViewById<View>(R.id.borrowFineBanner).visibility =
            if (UserSession.hasUnpaidFines(this)) View.VISIBLE else View.GONE

        renderLoanPanel(panelEbook, ebookLoans, "Belum ada E-book aktif", "E-book yang berhasil dipinjam akan muncul di sini.")
        renderLoanPanel(panelPhysical, physicalLoans, "Belum ada pengajuan buku fisik", "Pengajuan peminjaman fisik dan baca di tempat akan muncul di sini.")
        renderLoanPanel(panelHistory, historyLoans, "Riwayat masih kosong", "Transaksi yang sudah selesai akan muncul di sini.")
    }

    private fun renderLoanPanel(container: LinearLayout, items: List<LocalLibraryStore.Loan>, emptyTitle: String, emptyBody: String) {
        container.removeAllViews()
        if (items.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "$emptyTitle\n$emptyBody"
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                setPadding(28, 36, 28, 36)
            })
            return
        }

        items.forEach { loan ->
            val status = when (loan.status) {
                "ACTIVE" -> "Aktif"
                "PENDING" -> "Menunggu verifikasi Petugas"
                "EXTENSION_PENDING" -> "Menunggu persetujuan perpanjangan"
                "RETURN_REQUESTED" -> "Menunggu konfirmasi pengembalian"
                "APPROVED" -> "Disetujui"
                "RETURNED" -> "Dikembalikan"
                "EXPIRED" -> "Masa akses berakhir"
                "REJECTED" -> "Tidak disetujui"
                else -> loan.status
            }
            val type = when (loan.type) {
                "EBOOK" -> "E-BOOK"
                "PHYSICAL" -> "BUKU FISIK"
                else -> "BACA DI TEMPAT"
            }
            val card = MaterialCardView(this).apply {
                radius = 16f
                cardElevation = 1f
                strokeWidth = 1
                strokeColor = android.graphics.Color.parseColor("#E2E8F0")
                setCardBackgroundColor(android.graphics.Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
            }
            val content = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 14, 16, 14)
            }
            content.addView(TextView(this).apply {
                text = "$type • $status"
                textSize = 10f
                setTextColor(android.graphics.Color.parseColor("#3D568F"))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            content.addView(TextView(this).apply {
                text = loan.title
                textSize = 14f
                setTextColor(android.graphics.Color.parseColor("#1E293B"))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 6, 0, 4)
            })
            val dateText = if (loan.dueAt > 0L) {
                "Jatuh tempo: ${LocalLibraryStore.formatDate(loan.dueAt)}"
            } else {
                "Diajukan: ${LocalLibraryStore.formatDate(loan.requestedAt)}"
            }
            content.addView(TextView(this).apply {
                text = "$dateText\n${loan.note}".trim()
                textSize = 10f
                setTextColor(android.graphics.Color.parseColor("#64748B"))
            })
            content.addView(Button(this).apply {
                text = "Lihat Detail"
                isAllCaps = false
                setOnClickListener {
                    startActivity(Intent(this@BorrowingActivity, BorrowDetailActivity::class.java).apply {
                        putExtra(BorrowDetailActivity.EXTRA_LOAN_ID, loan.id)
                    })
                }
            })
            card.addView(content)
            container.addView(card)
        }
    }
}
