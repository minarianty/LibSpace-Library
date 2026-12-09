package com.example.libspacelibrary.profile

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.catalog.Book
import com.example.libspacelibrary.detail.BookDetailActivity
import com.google.android.material.card.MaterialCardView

class FavoritesActivity : AppCompatActivity() {
    private lateinit var container: LinearLayout

    private fun catalogBooks(): List<Book> {
        val now = System.currentTimeMillis()
        return listOf(
            Book("BK001", "Cantik Itu Luka", "Eka Kurniawan", "", "Fiksi", listOf("Fisik"), listOf("Fisik"), R.drawable.cover_cantik_itu_luka, now),
            Book("BK002", "Janji", "Tere Liye", "TEST-ISBN-BK002", "Fiksi", listOf("Fisik"), emptyList(), R.drawable.cover_janji, now),
            Book("BK003", "Laut Bercerita", "Leila S. Chudori", "", "Fiksi", listOf("E-book"), listOf("E-book"), R.drawable.cover_laut_bercerita, now),
            Book("BK004", "As Long as the Lemon Trees Grow", "Zoulfa Katouh", "", "Fiksi", listOf("Fisik", "E-book"), listOf("Fisik", "E-book"), R.drawable.cover_lemon_tree, now),
            Book("BK005", "Namaku Alam", "Leila S. Chudori", "", "Fiksi", listOf("Fisik"), listOf("Fisik"), R.drawable.cover_namaku_alam, now),
            Book("BK006", "Perempuan di Titik Nol", "Nawal As-Sa'dawi", "", "Fiksi", listOf("E-book"), listOf("E-book"), R.drawable.cover_perempuan_nol, now),
            Book("BK007", "Pulang", "Leila S. Chudori", "", "Fiksi", listOf("Fisik"), listOf("Fisik"), R.drawable.cover_pulang, now),
            Book("BK008", "Ronggeng Dukuh Paruk", "Ahmad Tohari", "", "Fiksi", listOf("Fisik"), listOf("Fisik"), R.drawable.cover_ronggeng_dukuh_paruk, now),
            Book("BK009", "Metodologi Riset AI Modern", "Dr. Bambang Sutrisno", "", "Teknologi", listOf("E-book"), listOf("E-book"), R.drawable.ic_ai, now),
            Book("BK010", "Sistem Cerdas & Pembelajaran Mesin", "Retno Wulandari, M.Kom", "", "Teknologi", listOf("E-book"), listOf("E-book"), R.drawable.ic_computer, now),
            Book("BK011", "Kumpulan Esai Sains Nusantara", "Irfan Hakim, Ph.D", "", "Sains", listOf("E-book"), listOf("E-book"), R.drawable.ic_science, now),
            Book("BK012", "Manajemen Basis Data Terdistribusi", "Agus Kurniawan", "", "Teknologi", listOf("E-book"), listOf("E-book"), R.drawable.ic_database, now)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)
        container = findViewById(R.id.favoritesContainer)
        findViewById<Button>(R.id.btnFavoritesBack).setOnClickListener { finish() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "profile")
        renderFavorites()
    }

    override fun onResume() {
        super.onResume()
        if (::container.isInitialized) renderFavorites()
    }

    private fun renderFavorites() {
        container.removeAllViews()
        val ids = LocalLibraryStore.getFavoriteIds(this)
        val favorites = catalogBooks().filter { ids.contains(it.id) }
        if (favorites.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Belum ada buku favorit.\nBuka Detail Buku lalu tekan tombol Favorit untuk menyimpan buku."
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                setPadding(24, 40, 24, 40)
            })
            return
        }

        favorites.forEach { book ->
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
                text = book.title
                textSize = 14f
                setTextColor(android.graphics.Color.parseColor("#1E293B"))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            content.addView(TextView(this).apply {
                text = "${book.author} • ${book.formats.joinToString(" / ")}"
                textSize = 10f
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                setPadding(0, 4, 0, 8)
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(Button(this@FavoritesActivity).apply {
                text = "Lihat Detail"
                isAllCaps = false
                setOnClickListener { openDetail(book) }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            actions.addView(Button(this@FavoritesActivity).apply {
                text = "Hapus Favorit"
                isAllCaps = false
                setOnClickListener {
                    LocalLibraryStore.toggleFavorite(this@FavoritesActivity, book.id)
                    renderFavorites()
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            content.addView(actions)
            card.addView(content)
            container.addView(card)
        }
    }

    private fun openDetail(book: Book) {
        startActivity(Intent(this, BookDetailActivity::class.java).apply {
            putExtra(BookDetailActivity.EXTRA_BOOK_ID, book.id)
            putExtra(BookDetailActivity.EXTRA_TITLE, book.title)
            putExtra(BookDetailActivity.EXTRA_AUTHOR, book.author)
            putExtra(BookDetailActivity.EXTRA_ISBN, book.isbn)
            putExtra(BookDetailActivity.EXTRA_CATEGORY, book.category)
            putStringArrayListExtra(BookDetailActivity.EXTRA_FORMATS, ArrayList(book.formats))
            putStringArrayListExtra(BookDetailActivity.EXTRA_AVAILABLE_FORMATS, ArrayList(book.availableFormats))
            putExtra(BookDetailActivity.EXTRA_COVER, book.coverResId)
            putExtra(BookDetailActivity.EXTRA_RATING, book.rating)
            putExtra(BookDetailActivity.EXTRA_REVIEW_COUNT, book.reviewCount)
        })
    }
}
