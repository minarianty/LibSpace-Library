package com.example.libspacelibrary

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.catalog.Book
import com.example.libspacelibrary.catalog.CatalogActivity
import com.example.libspacelibrary.auth.LoginActivity
import com.example.libspacelibrary.borrowing.BorrowingActivity
import com.example.libspacelibrary.notification.NotificationsActivity
import com.example.libspacelibrary.profile.ProfileActivity
import com.example.libspacelibrary.user.UserDashboardActivity
import com.example.libspacelibrary.detail.BookDetailActivity

class landing_page : AppCompatActivity() {

    private lateinit var scrollContent: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.landing_page)

        scrollContent = findViewById(R.id.scrollContent)

        setupHeroButtons()
        setupPopularBooks()
        setupLatestCollection()
        setupHeader()
        setupBottomNavigation()
    }

    // ================= HERO BUTTONS =================

    private fun setupHeroButtons() {

        findViewById<View>(R.id.btnExploreBooks)
            .setOnClickListener {
                openCatalog()
            }

        findViewById<View>(R.id.btnLogin)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    UserDashboardActivity::class.java
                } else {
                    LoginActivity::class.java
                }
                startActivity(Intent(this, target))
            }
    }

    // ================= POPULAR BOOKS =================

    private fun setupPopularBooks() {

        findViewById<View>(R.id.btnSeeAllPopular)
            .setOnClickListener {
                openCatalog()
            }

        val popularBooks = listOf(

            // BK001 - CANTIK ITU LUKA
            R.id.btnDetailLaskar to Book(
                id = "BK001",
                title = "Cantik Itu Luka",
                author = "Eka Kurniawan",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_cantik_itu_luka,
                addedAt = 0L
            ),

            // BK003 - LAUT BERCERITA
            R.id.btnDetailFilosofi to Book(
                id = "BK003",
                title = "Laut Bercerita",
                author = "Leila S. Chudori",
                isbn = "",
                category = "Fiksi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.cover_laut_bercerita,
                addedAt = 0L
            ),

            // BK007 - PULANG
            R.id.btnDetailBumi to Book(
                id = "BK007",
                title = "Pulang",
                author = "Leila S. Chudori",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_pulang,
                addedAt = 0L
            ),

            // BK008 - RONGGENG DUKUH PARUK
            R.id.btnDetailLaut to Book(
                id = "BK008",
                title = "Ronggeng Dukuh Paruk",
                author = "Ahmad Tohari",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_ronggeng_dukuh_paruk,
                addedAt = 0L
            )
        )

        popularBooks.forEach { (buttonId, book) ->

            findViewById<View>(buttonId)
                .setOnClickListener {
                    openBookDetail(book)
                }
        }
    }

    // ================= OPEN BOOK DETAIL =================

    private fun openBookDetail(book: Book) {

        val intent = Intent(
            this,
            BookDetailActivity::class.java
        ).apply {

            putExtra(
                BookDetailActivity.EXTRA_BOOK_ID,
                book.id
            )

            putExtra(
                BookDetailActivity.EXTRA_TITLE,
                book.title
            )

            putExtra(
                BookDetailActivity.EXTRA_AUTHOR,
                book.author
            )

            putExtra(
                BookDetailActivity.EXTRA_ISBN,
                book.isbn
            )

            putExtra(
                BookDetailActivity.EXTRA_CATEGORY,
                book.category
            )

            putStringArrayListExtra(
                BookDetailActivity.EXTRA_FORMATS,
                ArrayList(book.formats)
            )

            putStringArrayListExtra(
                BookDetailActivity.EXTRA_AVAILABLE_FORMATS,
                ArrayList(book.availableFormats)
            )

            putExtra(
                BookDetailActivity.EXTRA_COVER,
                book.coverResId
            )

            putExtra(
                BookDetailActivity.EXTRA_RATING,
                book.rating
            )

            putExtra(
                BookDetailActivity.EXTRA_REVIEW_COUNT,
                book.reviewCount
            )
        }

        startActivity(intent)
    }

    // ================= LATEST COLLECTION =================

    private fun setupLatestCollection() {

        findViewById<View>(R.id.btnSeeAllLatest)
            .setOnClickListener {
                openCatalog()
            }

        val latestBooks = listOf(

            // BK009 - METODOLOGI RISET AI MODERN
            R.id.btnLatestDetail1 to Book(
                id = "BK009",
                title = "Metodologi Riset AI Modern",
                author = "Dr. Bambang Sutrisno",
                isbn = "",
                category = "Teknologi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.ic_ai,
                addedAt = 0L
            ),

            // BK010 - SISTEM CERDAS & PEMBELAJARAN MESIN
            R.id.btnLatestDetail2 to Book(
                id = "BK010",
                title = "Sistem Cerdas & Pembelajaran Mesin",
                author = "Retno Wulandari, M.Kom",
                isbn = "",
                category = "Teknologi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.ic_computer,
                addedAt = 0L
            ),

            // BK011 - KUMPULAN ESAI SAINS NUSANTARA
            R.id.btnLatestDetail3 to Book(
                id = "BK011",
                title = "Kumpulan Esai Sains Nusantara",
                author = "Irfan Hakim, Ph.D",
                isbn = "",
                category = "Sains",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.ic_science,
                addedAt = 0L
            ),

            // BK012 - MANAJEMEN BASIS DATA TERDISTRIBUSI
            R.id.btnLatestDetail4 to Book(
                id = "BK012",
                title = "Manajemen Basis Data Terdistribusi",
                author = "Agus Kurniawan",
                isbn = "",
                category = "Teknologi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.ic_database,
                addedAt = 0L
            )
        )

        latestBooks.forEach { (buttonId, book) ->

            findViewById<View>(buttonId)
                .setOnClickListener {
                    openBookDetail(book)
                }
        }
    }

    // ================= HEADER =================

    private fun setupHeader() {

        findViewById<View>(R.id.btnNotifications)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    NotificationsActivity::class.java
                } else LoginActivity::class.java
                startActivity(Intent(this, target))
            }

        findViewById<View>(R.id.btnProfile)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    ProfileActivity::class.java
                } else LoginActivity::class.java
                startActivity(Intent(this, target))
            }
    }

    // ================= BOTTOM NAVIGATION =================

    private fun setupBottomNavigation() {

        // BERANDA
        findViewById<View>(R.id.navHome)
            .setOnClickListener {
                scrollContent.smoothScrollTo(0, 0)
            }

        // KATALOG
        findViewById<View>(R.id.navCatalog)
            .setOnClickListener {
                openCatalog()
            }

        // PEMINJAMAN
        findViewById<View>(R.id.navBorrow)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    BorrowingActivity::class.java
                } else LoginActivity::class.java
                startActivity(Intent(this, target))
            }

        // NOTIFIKASI
        findViewById<View>(R.id.navNotifications)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    NotificationsActivity::class.java
                } else LoginActivity::class.java
                startActivity(Intent(this, target))
            }

        // PROFIL
        findViewById<View>(R.id.navProfile)
            .setOnClickListener {
                val target = if (UserSession.isLoggedIn(this)) {
                    ProfileActivity::class.java
                } else LoginActivity::class.java
                startActivity(Intent(this, target))
            }
    }

    // ================= OPEN CATALOG =================

    private fun openCatalog() {

        val intent = Intent(
            this,
            CatalogActivity::class.java
        )

        startActivity(intent)
    }


}
