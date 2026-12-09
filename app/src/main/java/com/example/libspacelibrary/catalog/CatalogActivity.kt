package com.example.libspacelibrary.catalog

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.libspacelibrary.R
import com.example.libspacelibrary.detail.BookDetailActivity
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.auth.LoginActivity
import com.example.libspacelibrary.borrowing.BorrowingActivity
import com.example.libspacelibrary.notification.NotificationsActivity
import com.example.libspacelibrary.profile.ProfileActivity
import com.example.libspacelibrary.user.UserDashboardActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.Locale

class CatalogActivity : AppCompatActivity() {

    // ================= VARIABLES =================

    private lateinit var bookAdapter: BookAdapter
    private lateinit var rvBooks: RecyclerView
    private lateinit var etSearch: EditText

    private lateinit var tvResultCount: TextView
    private lateinit var tvTotalBooks: TextView
    private lateinit var progressCatalog: ProgressBar

    private lateinit var btnSort: MaterialButton
    private lateinit var btnFilter: MaterialButton
    private lateinit var btnLoadMore: MaterialButton

    private lateinit var scrollCatalog: NestedScrollView

    private lateinit var categoryGroup: ChipGroup
    private lateinit var formatGroup: ChipGroup
    private lateinit var statusGroup: ChipGroup

    private var allBooks: List<Book> = emptyList()

    private var currentSort = "Terbaru"


    // ================= ON CREATE =================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_catalog)

        setupViews()
        setupRecyclerView()
        loadBooks()

        setupSearch()
        setupFilterChips()
        setupSorting()
        setupFilterButton()
        setupLoadMore()
        setupHeaderActions()
        setupBottomNavigation()

        updateFooter()
    }


    override fun onResume() {
        super.onResume()
        if (::bookAdapter.isInitialized) loadBooks()
    }

    // ================= INITIALIZE VIEWS =================

    private fun setupViews() {

        rvBooks = findViewById(R.id.rvBooks)
        etSearch = findViewById(R.id.etSearch)

        tvResultCount = findViewById(R.id.tvResultCount)
        tvTotalBooks = findViewById(R.id.tvTotalBooks)

        progressCatalog = findViewById(R.id.progressCatalog)

        btnSort = findViewById(R.id.btnSort)
        btnFilter = findViewById(R.id.btnFilter)
        btnLoadMore = findViewById(R.id.btnLoadMore)

        scrollCatalog = findViewById(R.id.scrollCatalog)

        categoryGroup = findViewById(R.id.chipGroupCategory)
        formatGroup = findViewById(R.id.chipGroupFormat)
        statusGroup = findViewById(R.id.chipGroupStatus)
    }


    // ================= RECYCLERVIEW =================

    private fun setupRecyclerView() {

        bookAdapter = BookAdapter { book ->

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

        rvBooks.apply {

            layoutManager = GridLayoutManager(
                this@CatalogActivity,
                2
            )

            adapter = bookAdapter

            setHasFixedSize(false)
        }
    }


    // ================= BOOK DATA =================

    private fun loadBooks() {

        // DATA SEMENTARA UNTUK PENGUJIAN
        // Timestamp dibuat berbeda agar sorting "Terbaru" dapat diuji.
        // Saat data sudah berasal dari Firebase, addedAt harus diisi
        // dengan timestamp asli ketika buku pertama kali ditambahkan.

        val currentTime = System.currentTimeMillis()
        val oneDayMillis = 24L * 60L * 60L * 1000L

        allBooks = listOf(

            // BK001 - FISIK (paling lama: 7 hari lalu)

            Book(
                id = "BK001",
                title = "Cantik Itu Luka",
                author = "Eka Kurniawan",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_cantik_itu_luka,
                addedAt = currentTime - (7L * oneDayMillis),
                borrowCount = 35
            ),

            // BK002 - FISIK (1 hari lalu)

            Book(
                id = "BK002",
                title = "Janji",
                author = "Tere Liye",
                isbn = "TEST-ISBN-BK002",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = emptyList(),
                coverResId = R.drawable.cover_janji,
                addedAt = currentTime - (1L * oneDayMillis),
                borrowCount = 42
            ),

            // BK003 - E-BOOK (6 hari lalu)

            Book(
                id = "BK003",
                title = "Laut Bercerita",
                author = "Leila S. Chudori",
                isbn = "",
                category = "Fiksi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.cover_laut_bercerita,
                addedAt = currentTime - (6L * oneDayMillis),
                borrowCount = 38
            ),

            // BK004 - FISIK + E-BOOK (2 hari lalu)

            Book(
                id = "BK004",
                title = "As Long as the Lemon Trees Grow",
                author = "Zoulfa Katouh",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik", "E-book"),
                availableFormats = listOf("Fisik", "E-book"),
                coverResId = R.drawable.cover_lemon_tree,
                addedAt = currentTime - (2L * oneDayMillis),
                borrowCount = 21
            ),

            // BK005 - FISIK (5 hari lalu)

            Book(
                id = "BK005",
                title = "Namaku Alam",
                author = "Leila S. Chudori",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_namaku_alam,
                addedAt = currentTime - (5L * oneDayMillis),
                borrowCount = 18
            ),

            // BK006 - E-BOOK (3 hari lalu)

            Book(
                id = "BK006",
                title = "Perempuan di Titik Nol",
                author = "Nawal As-Sa'dawi",
                isbn = "",
                category = "Fiksi",
                formats = listOf("E-book"),
                availableFormats = listOf("E-book"),
                coverResId = R.drawable.cover_perempuan_nol,
                addedAt = currentTime - (3L * oneDayMillis),
                borrowCount = 15
            ),

            // BK007 - FISIK (4 hari lalu)

            Book(
                id = "BK007",
                title = "Pulang",
                author = "Leila S. Chudori",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_pulang,
                addedAt = currentTime - (4L * oneDayMillis),
                borrowCount = 29
            ),

            // BK008 - FISIK (paling baru)

            Book(
                id = "BK008",
                title = "Ronggeng Dukuh Paruk",
                author = "Ahmad Tohari",
                isbn = "",
                category = "Fiksi",
                formats = listOf("Fisik"),
                availableFormats = listOf("Fisik"),
                coverResId = R.drawable.cover_ronggeng_dukuh_paruk,
                addedAt = currentTime,
                borrowCount = 25
            )
        ).map { book ->
            val refreshedAvailability = book.availableFormats.filter { format ->
                !format.equals("Fisik", true) || LocalLibraryStore.isPhysicalAvailable(this, book.id)
            }
            book.copy(availableFormats = refreshedAvailability)
        }

        // Terapkan sorting dan filter awal ketika katalog pertama kali dibuka.
        // Dengan currentSort = "Terbaru", buku yang timestamp-nya paling besar
        // akan tampil di urutan pertama.
        applyFilters()
    }


    // ================= SEARCH =================

    private fun setupSearch() {

        etSearch.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                applyFilters()
            }

            override fun afterTextChanged(s: Editable?) {}

        })
    }


    // ================= FILTER CHIPS =================

    private fun setupFilterChips() {

        configureChipGroup(categoryGroup)
        configureChipGroup(formatGroup)
        configureChipGroup(statusGroup)
    }


    private fun configureChipGroup(group: ChipGroup) {

        group.setOnCheckedChangeListener { changedGroup, _ ->

            updateChipAppearance(changedGroup)

            applyFilters()
        }

        updateChipAppearance(group)
    }


    // ================= CHIP APPEARANCE =================

    private fun updateChipAppearance(group: ChipGroup) {

        for (i in 0 until group.childCount) {

            val chip = group.getChildAt(i) as? Chip ?: continue

            if (chip.isChecked) {

                chip.chipBackgroundColor =
                    ColorStateList.valueOf(
                        Color.parseColor("#3D568F")
                    )

                chip.setTextColor(Color.WHITE)

                chip.chipStrokeColor =
                    ColorStateList.valueOf(
                        Color.parseColor("#3D568F")
                    )

                chip.chipStrokeWidth = 0f

            } else {

                chip.chipBackgroundColor =
                    ColorStateList.valueOf(
                        Color.WHITE
                    )

                chip.setTextColor(
                    Color.parseColor("#3D568F")
                )

                chip.chipStrokeColor =
                    ColorStateList.valueOf(
                        Color.parseColor("#DCE3F2")
                    )

                chip.chipStrokeWidth = dp(1f)
            }
        }
    }


    // ================= DP CONVERSION =================

    private fun dp(value: Float): Float {

        return value * resources.displayMetrics.density
    }


    // ================= APPLY FILTERS =================

    private fun applyFilters() {

        val keyword = etSearch.text.toString().trim()

        val selectedCategory =
            getSelectedChipText(categoryGroup)

        val selectedFormat =
            getSelectedChipText(formatGroup)

        val selectedStatus =
            getSelectedChipText(statusGroup)

        val filteredBooks = allBooks.filter { book ->

            // SEARCH

            val matchesSearch =
                keyword.isEmpty() ||
                        book.title.contains(keyword, true) ||
                        book.author.contains(keyword, true) ||
                        book.isbn.contains(keyword, true)


            // CATEGORY

            val matchesCategory =
                selectedCategory == "Semua" ||
                        book.category.equals(
                            selectedCategory,
                            ignoreCase = true
                        )


            // FORMAT

            val matchesFormat =
                selectedFormat == "Semua" ||
                        book.formats.any {
                            it.equals(
                                selectedFormat,
                                ignoreCase = true
                            )
                        }


            // AVAILABILITY

            val matchesStatus = when (selectedStatus) {

                "Tersedia" ->
                    book.availableFormats.isNotEmpty()

                "Sedang Dipinjam" ->
                    book.availableFormats.isEmpty()

                else -> true
            }

            matchesSearch &&
                    matchesCategory &&
                    matchesFormat &&
                    matchesStatus
        }


        // ================= SORTING =================

        val sortedBooks = when (currentSort) {

            "Terbaru" ->
                filteredBooks.sortedWith(
                    compareByDescending<Book> { it.addedAt }
                        .thenBy { it.title.lowercase(Locale.getDefault()) }
                )

            "Terpopuler" ->
                filteredBooks.sortedWith(
                    compareByDescending<Book> { it.borrowCount }
                        .thenBy { it.title.lowercase(Locale.getDefault()) }
                )

            "Judul A–Z" ->
                filteredBooks.sortedBy {
                    it.title.lowercase(Locale.getDefault())
                }

            "Judul Z–A" ->
                filteredBooks.sortedByDescending {
                    it.title.lowercase(Locale.getDefault())
                }

            else -> filteredBooks
        }

        bookAdapter.submitList(sortedBooks)

        updateResultCount(sortedBooks.size)
    }


    // ================= GET SELECTED CHIP =================

    private fun getSelectedChipText(group: ChipGroup): String {

        val selectedId = group.checkedChipId

        if (selectedId == View.NO_ID) {
            return "Semua"
        }

        return findViewById<Chip>(selectedId)
            .text.toString()
    }


    // ================= RESULT COUNT =================

    private fun updateResultCount(total: Int) {

        tvResultCount.text = if (total == 0) {

            "Tidak ada buku yang cocok"

        } else {

            "Menampilkan $total dari ${allBooks.size} buku"
        }
    }


    // ================= SORTING =================

    private fun setupSorting() {

        btnSort.setOnClickListener {

            val popupMenu = PopupMenu(
                this,
                btnSort
            )

            popupMenu.menu.add("Terbaru")
            popupMenu.menu.add("Terpopuler")
            popupMenu.menu.add("Judul A–Z")
            popupMenu.menu.add("Judul Z–A")

            popupMenu.setOnMenuItemClickListener { item ->

                currentSort = item.title.toString()

                btnSort.text = "$currentSort  ▾"

                applyFilters()

                true
            }

            popupMenu.show()
        }
    }


    // ================= FILTER BUTTON =================

    private fun setupFilterButton() {

        btnFilter.setOnClickListener {

            val summary = """
                Kategori: ${getSelectedChipText(categoryGroup)}
                Format: ${getSelectedChipText(formatGroup)}
                Status: ${getSelectedChipText(statusGroup)}
                Urutan: $currentSort
            """.trimIndent()

            AlertDialog.Builder(this)
                .setTitle("Filter Katalog")
                .setMessage(summary)
                .setNegativeButton("Reset Semua") { _, _ ->
                    resetAllFilters()
                }
                .setPositiveButton("Tutup", null)
                .show()
        }
    }


    // ================= RESET FILTER =================

    private fun resetAllFilters() {

        etSearch.text.clear()

        categoryGroup.check(R.id.chipAll)
        formatGroup.check(R.id.chipFormatAll)
        statusGroup.check(R.id.chipStatusAll)

        currentSort = "Terbaru"

        btnSort.text = "Terbaru  ▾"

        applyFilters()

        Toast.makeText(
            this,
            "Semua filter berhasil direset",
            Toast.LENGTH_SHORT
        ).show()
    }


    // ================= LOAD MORE =================

    private fun setupLoadMore() {

        btnLoadMore.setOnClickListener {

            Toast.makeText(
                this,
                "Semua ${allBooks.size} buku sementara sudah ditampilkan.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    // ================= FOOTER =================

    private fun updateFooter() {

        tvTotalBooks.text =
            "Total koleksi: ${allBooks.size} buku"

        progressCatalog.progress = 100
    }


    // ================= HEADER =================

    private fun setupHeaderActions() {
        findViewById<View>(R.id.btnNotifications).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                NotificationsActivity::class.java
            } else LoginActivity::class.java
            startActivity(Intent(this, target))
        }

        findViewById<View>(R.id.btnProfile).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                ProfileActivity::class.java
            } else LoginActivity::class.java
            startActivity(Intent(this, target))
        }
    }

    // ================= BOTTOM NAVIGATION =================

    private fun setupBottomNavigation() {
        findViewById<View>(R.id.navHome).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                UserDashboardActivity::class.java
            } else com.example.libspacelibrary.landing_page::class.java
            startActivity(Intent(this, target))
            finish()
        }

        findViewById<View>(R.id.navCatalog).setOnClickListener {
            scrollCatalog.smoothScrollTo(0, 0)
        }

        findViewById<View>(R.id.navBorrow).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                BorrowingActivity::class.java
            } else LoginActivity::class.java
            startActivity(Intent(this, target))
        }

        findViewById<View>(R.id.navNotifications).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                NotificationsActivity::class.java
            } else LoginActivity::class.java
            startActivity(Intent(this, target))
        }

        findViewById<View>(R.id.navProfile).setOnClickListener {
            val target = if (UserSession.isLoggedIn(this)) {
                ProfileActivity::class.java
            } else LoginActivity::class.java
            startActivity(Intent(this, target))
        }
    }



}
