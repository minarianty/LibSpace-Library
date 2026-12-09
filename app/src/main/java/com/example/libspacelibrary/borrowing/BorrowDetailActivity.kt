package com.example.libspacelibrary.borrowing

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.reader.EbookReaderActivity

class BorrowDetailActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TYPE = "loan_type"
        const val EXTRA_TITLE = "loan_title"
        const val EXTRA_LOAN_ID = "loan_id"
    }

    private var loanId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_borrow_detail)
        loanId = intent.getStringExtra(EXTRA_LOAN_ID).orEmpty()
        if (loanId.isBlank()) {
            Toast.makeText(this, "ID peminjaman tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<Button>(R.id.btnLoanBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnCopyLoanId).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("ID Peminjaman", loanId))
            Toast.makeText(this, "ID peminjaman disalin.", Toast.LENGTH_SHORT).show()
        }
        renderLoan()
    }

    override fun onResume() {
        super.onResume()
        if (loanId.isNotBlank()) renderLoan()
    }

    private fun renderLoan() {
        val loan = LocalLibraryStore.getLoan(this, loanId)
        if (loan == null) {
            Toast.makeText(this, "Data peminjaman tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val typeText = when (loan.type) {
            "EBOOK" -> "E-book"
            "PHYSICAL" -> "Buku Fisik"
            else -> "Baca di Tempat"
        }
        val statusText = when (loan.status) {
            "ACTIVE" -> "Aktif"
            "PENDING" -> "Menunggu verifikasi Petugas"
            "EXTENSION_PENDING" -> "Menunggu persetujuan perpanjangan"
            "RETURN_REQUESTED" -> "Menunggu konfirmasi pengembalian"
            "APPROVED" -> "Disetujui"
            "RETURNED" -> "Selesai / Dikembalikan"
            "EXPIRED" -> "Masa akses berakhir"
            "REJECTED" -> "Tidak disetujui"
            else -> loan.status
        }

        findViewById<TextView>(R.id.tvLoanDetailType).text = "$typeText • $statusText"
        findViewById<TextView>(R.id.tvLoanDetailTitle).text = loan.title
        findViewById<TextView>(R.id.tvLoanDetailId).text = "#${loan.id}"

        val dates = when {
            loan.type == "EBOOK" -> "Mulai akses: ${LocalLibraryStore.formatDate(loan.borrowedAt)}\nBatas akses: ${LocalLibraryStore.formatDate(loan.dueAt)}\nPerpanjangan otomatis: ${loan.extensionCount}/1"
            loan.type == "PHYSICAL" && loan.borrowedAt > 0L ->
                "Diajukan: ${LocalLibraryStore.formatDate(loan.requestedAt)}\nDipinjam: ${LocalLibraryStore.formatDate(loan.borrowedAt)}\nJatuh tempo: ${LocalLibraryStore.formatDate(loan.dueAt)}\nPerpanjangan: ${loan.extensionCount}/1"
            else -> "Tanggal pengajuan: ${LocalLibraryStore.formatDate(loan.requestedAt)}\n${loan.note}"
        }
        findViewById<TextView>(R.id.tvLoanDetailDates).text = dates

        val primary = findViewById<Button>(R.id.btnLoanPrimary)
        val secondary = findViewById<Button>(R.id.btnLoanSecondary)
        primary.setOnClickListener(null)
        secondary.setOnClickListener(null)
        secondary.visibility = View.GONE

        when (loan.type) {
            "EBOOK" -> {
                if (loan.status == "ACTIVE") {
                    primary.text = "Lanjut Baca Sekarang"
                    primary.isEnabled = true
                    primary.setOnClickListener {
                        startActivity(Intent(this, EbookReaderActivity::class.java).apply {
                            putExtra(EbookReaderActivity.EXTRA_TITLE, loan.title)
                            putExtra(EbookReaderActivity.EXTRA_BOOK_ID, loan.bookId)
                        })
                    }
                    secondary.visibility = View.VISIBLE
                    secondary.text = "Kembalikan E-book"
                    secondary.setOnClickListener {
                        AlertDialog.Builder(this)
                            .setTitle("Kembalikan E-book?")
                            .setMessage("Akses baca untuk buku ini akan diakhiri.")
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Kembalikan") { _, _ ->
                                val result = LocalLibraryStore.returnEbook(this, loan.id)
                                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                                renderLoan()
                            }.show()
                    }
                } else {
                    primary.text = statusText
                    primary.isEnabled = false
                }
            }
            "PHYSICAL" -> {
                when (loan.status) {
                    "ACTIVE" -> {
                        primary.text = "Ajukan Pengembalian"
                        primary.isEnabled = true
                        primary.setOnClickListener {
                            AlertDialog.Builder(this)
                                .setTitle("Ajukan Pengembalian?")
                                .setMessage("Petugas tetap perlu memeriksa dan mengonfirmasi buku yang dikembalikan.")
                                .setNegativeButton("Batal", null)
                                .setPositiveButton("Kirim") { _, _ ->
                                    val result = LocalLibraryStore.requestPhysicalReturn(this, loan.id)
                                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                                    renderLoan()
                                }.show()
                        }
                        if (loan.extensionCount == 0) {
                            secondary.visibility = View.VISIBLE
                            secondary.text = "Ajukan Perpanjangan 7 Hari"
                            secondary.setOnClickListener {
                                val result = LocalLibraryStore.requestPhysicalExtension(this, loan.id)
                                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                                renderLoan()
                            }
                        }
                    }
                    else -> {
                        primary.text = statusText
                        primary.isEnabled = false
                    }
                }
            }
            else -> {
                primary.text = statusText
                primary.isEnabled = false
            }
        }
    }
}
