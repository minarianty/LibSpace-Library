package com.example.libspacelibrary.borrowing

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.google.android.material.card.MaterialCardView

class BorrowHistoryActivity : AppCompatActivity() {
    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_borrow_history)
        container = findViewById(R.id.historyLoanContainer)
        findViewById<Button>(R.id.btnHistoryBack).setOnClickListener { finish() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "borrow")
        renderHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::container.isInitialized) renderHistory()
    }

    private fun renderHistory() {
        container.removeAllViews()
        val history = LocalLibraryStore.getLoans(this).filter {
            it.status in setOf("RETURNED", "EXPIRED", "REJECTED")
        }
        if (history.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Belum ada transaksi yang selesai.\nPeminjaman yang sudah dikembalikan atau berakhir akan tercatat di sini."
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                setPadding(24, 40, 24, 40)
            })
            return
        }

        history.forEach { loan ->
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
            val kind = when (loan.type) {
                "EBOOK" -> "E-BOOK"
                "PHYSICAL" -> "BUKU FISIK"
                else -> "BACA DI TEMPAT"
            }
            val status = when (loan.status) {
                "RETURNED" -> "SELESAI"
                "EXPIRED" -> "MASA AKSES BERAKHIR"
                else -> "TIDAK DISETUJUI"
            }
            content.addView(TextView(this).apply {
                text = "$kind • $status"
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
            content.addView(TextView(this).apply {
                text = "ID: ${loan.id}\nTanggal transaksi: ${LocalLibraryStore.formatDate(loan.returnedAt.takeIf { it > 0 } ?: loan.requestedAt)}"
                textSize = 10f
                setTextColor(android.graphics.Color.parseColor("#64748B"))
            })
            content.addView(Button(this).apply {
                text = "Lihat Detail"
                isAllCaps = false
                setOnClickListener {
                    startActivity(Intent(this@BorrowHistoryActivity, BorrowDetailActivity::class.java).apply {
                        putExtra(BorrowDetailActivity.EXTRA_LOAN_ID, loan.id)
                    })
                }
            })
            if (loan.status == "RETURNED" && !LocalLibraryStore.hasReviewed(this, loan.bookId)) {
                content.addView(Button(this).apply {
                    text = "Berikan Ulasan"
                    isAllCaps = false
                    setOnClickListener { showReviewDialog(loan.bookId, loan.title) }
                })
            } else if (loan.status == "RETURNED") {
                content.addView(TextView(this).apply {
                    text = "Ulasan sudah diberikan"
                    textSize = 10f
                    setTextColor(android.graphics.Color.parseColor("#64748B"))
                    setPadding(0, 6, 0, 0)
                })
            }
            card.addView(content)
            container.addView(card)
        }
    }

    private fun showReviewDialog(bookId: String, title: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 12, 36, 0)
        }
        val rating = RatingBar(this).apply {
            numStars = 5
            stepSize = 1f
            rating = 5f
        }
        val comment = EditText(this).apply {
            hint = "Tulis ulasan buku (opsional)"
            minLines = 3
            maxLines = 5
            gravity = Gravity.TOP
        }
        box.addView(TextView(this).apply {
            text = title
            textSize = 13f
            setTextColor(android.graphics.Color.DKGRAY)
        })
        box.addView(rating)
        box.addView(comment)
        AlertDialog.Builder(this)
            .setTitle("Ulasan Buku")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val result = LocalLibraryStore.addReview(
                            this,
                            bookId,
                            rating.rating.toInt().coerceIn(1, 5),
                            comment.text.toString()
                        )
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                        if (result.success) {
                            dialog.dismiss()
                            renderHistory()
                        }
                    }
                }
                dialog.show()
            }
    }
}
