package com.example.libspacelibrary.detail

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.auth.LoginActivity
import com.example.libspacelibrary.borrowing.BorrowDetailActivity
import com.example.libspacelibrary.borrowing.BorrowingActivity
import com.google.android.material.button.MaterialButton
import java.util.Locale

class BookDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BOOK_ID = "book_id"
        const val EXTRA_TITLE = "book_title"
        const val EXTRA_AUTHOR = "book_author"
        const val EXTRA_ISBN = "book_isbn"
        const val EXTRA_CATEGORY = "book_category"
        const val EXTRA_FORMATS = "book_formats"
        const val EXTRA_AVAILABLE_FORMATS = "book_available_formats"
        const val EXTRA_COVER = "book_cover"
        const val EXTRA_RATING = "book_rating"
        const val EXTRA_REVIEW_COUNT = "book_review_count"
    }

    private lateinit var ivBookCover: ImageView

    private lateinit var tvBookTitle: TextView
    private lateinit var tvBookAuthor: TextView
    private lateinit var tvBookCategory: TextView
    private lateinit var tvBookFormat: TextView
    private lateinit var tvAvailability: TextView
    private lateinit var tvShelfInfo: TextView

    private lateinit var tvRating: TextView
    private lateinit var tvReviewCount: TextView

    private lateinit var tvPublisher: TextView
    private lateinit var tvYear: TextView
    private lateinit var tvPages: TextView
    private lateinit var tvLanguage: TextView
    private lateinit var tvIsbn: TextView

    private lateinit var tvSynopsis: TextView
    private lateinit var tvReviewSummary: TextView

    private lateinit var tvRoleStatus: TextView

    private lateinit var btnFavorite: MaterialButton
    private lateinit var btnShare: MaterialButton
    private lateinit var btnBack: MaterialButton

    private lateinit var btnRoleActive: MaterialButton
    private lateinit var btnRoleNonMember: MaterialButton
    private lateinit var btnRoleExpired: MaterialButton
    private lateinit var btnRoleGuest: MaterialButton
    private lateinit var btnRoleFines: MaterialButton

    private lateinit var btnBorrowEbook: MaterialButton
    private lateinit var btnBorrowPhysical: MaterialButton

    private var bookId = ""
    private var bookTitle = ""
    private var bookAuthor = ""

    private var formats: List<String> = emptyList()
    private var availableFormats: List<String> = emptyList()
    private var sourceAvailableFormats: List<String> = emptyList()

    private var isFavorite = false

    private enum class PreviewRole {
        ACTIVE,
        NON_MEMBER,
        EXPIRED,
        GUEST,
        FINES
    }

    private var currentRole = PreviewRole.ACTIVE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_book_detail)

        bindViews()
        readBookData()

        setupHeaderActions()
        setupBorrowActions()

        // Tombol pemilih role hanya untuk mockup desain, bukan kontrol akun pengguna.
        listOf(btnRoleActive, btnRoleNonMember, btnRoleExpired, btnRoleGuest, btnRoleFines)
            .forEach { it.visibility = View.GONE }

        isFavorite = LocalLibraryStore.isFavorite(this, bookId)
        btnFavorite.text = if (isFavorite) "♥ Favorit" else "♡ Favorit"
        currentRole = actualRole()
        updateRolePreview(currentRole)
    }

    override fun onResume() {
        super.onResume()
        if (::tvRoleStatus.isInitialized) {
            currentRole = actualRole()
            availableFormats = sourceAvailableFormats.filter { format ->
                !format.equals("Fisik", true) || LocalLibraryStore.isPhysicalAvailable(this, bookId)
            }
            isFavorite = LocalLibraryStore.isFavorite(this, bookId)
            btnFavorite.text = if (isFavorite) "♥ Favorit" else "♡ Favorit"
            updateRolePreview(currentRole)
        }
    }

    // ================= BIND VIEWS =================

    private fun bindViews() {

        ivBookCover = findViewById(R.id.ivBookCover)

        tvBookTitle = findViewById(R.id.tvBookTitle)
        tvBookAuthor = findViewById(R.id.tvBookAuthor)
        tvBookCategory = findViewById(R.id.tvBookCategory)
        tvBookFormat = findViewById(R.id.tvBookFormat)
        tvAvailability = findViewById(R.id.tvAvailability)
        tvShelfInfo = findViewById(R.id.tvShelfInfo)

        tvRating = findViewById(R.id.tvRating)
        tvReviewCount = findViewById(R.id.tvReviewCount)

        tvPublisher = findViewById(R.id.tvPublisher)
        tvYear = findViewById(R.id.tvYear)
        tvPages = findViewById(R.id.tvPages)
        tvLanguage = findViewById(R.id.tvLanguage)
        tvIsbn = findViewById(R.id.tvIsbn)

        tvSynopsis = findViewById(R.id.tvSynopsis)
        tvReviewSummary = findViewById(R.id.tvReviewSummary)

        tvRoleStatus = findViewById(R.id.tvRoleStatus)

        btnBack = findViewById(R.id.btnBack)
        btnFavorite = findViewById(R.id.btnFavorite)
        btnShare = findViewById(R.id.btnShare)

        btnRoleActive = findViewById(R.id.btnRoleActive)
        btnRoleNonMember = findViewById(R.id.btnRoleNonMember)
        btnRoleExpired = findViewById(R.id.btnRoleExpired)
        btnRoleGuest = findViewById(R.id.btnRoleGuest)
        btnRoleFines = findViewById(R.id.btnRoleFines)

        btnBorrowEbook = findViewById(R.id.btnBorrowEbook)
        btnBorrowPhysical = findViewById(R.id.btnBorrowPhysical)
    }

    // ================= BOOK DATA =================

    private fun readBookData() {

        bookId = intent.getStringExtra(EXTRA_BOOK_ID).orEmpty()
        bookTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        bookAuthor = intent.getStringExtra(EXTRA_AUTHOR).orEmpty()

        val isbn = intent.getStringExtra(EXTRA_ISBN).orEmpty()
        val category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty()

        formats = intent.getStringArrayListExtra(EXTRA_FORMATS)
            ?.toList() ?: emptyList()

        availableFormats =
            intent.getStringArrayListExtra(EXTRA_AVAILABLE_FORMATS)
                ?.toList() ?: emptyList()
        sourceAvailableFormats = availableFormats.toList()

        if (formats.any { it.equals("Fisik", true) } &&
            !LocalLibraryStore.isPhysicalAvailable(this, bookId)
        ) {
            availableFormats = sourceAvailableFormats.filterNot { it.equals("Fisik", true) }
        }

        val coverResId = intent.getIntExtra(EXTRA_COVER, 0)

        val suppliedRating = intent.getDoubleExtra(EXTRA_RATING, 0.0)
        val suppliedReviewCount = intent.getIntExtra(EXTRA_REVIEW_COUNT, 0)
        val localReviewStats = LocalLibraryStore.reviewStats(this, bookId)
        val rating = if (localReviewStats.second > 0) localReviewStats.first else suppliedRating
        val reviewCount = suppliedReviewCount + localReviewStats.second

        if (bookTitle.isBlank()) {
            Toast.makeText(
                this,
                "Data buku tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        tvBookTitle.text = bookTitle
        tvBookAuthor.text = bookAuthor
        tvBookCategory.text = category.ifBlank { "Kategori belum tersedia" }

        tvBookFormat.text =
            formats.joinToString(" & ")
                .ifBlank { "Format belum diatur" }

        tvShelfInfo.text = "Kode koleksi: $bookId"

        if (coverResId != 0) {
            ivBookCover.setImageResource(coverResId)
        }

        tvAvailability.text =
            if (availableFormats.isNotEmpty()) {
                "Tersedia"
            } else {
                "Sedang tidak tersedia"
            }

        tvRating.text =
            if (rating > 0) {
                String.format(Locale.getDefault(), "%.1f", rating)
            } else {
                "—"
            }

        tvReviewCount.text =
            if (reviewCount > 0) {
                "($reviewCount ulasan pengguna)"
            } else {
                "Belum ada ulasan"
            }

        // Metadata belum tersedia pada model Book saat ini.

        tvPublisher.text = "Belum tersedia"
        tvYear.text = "Belum tersedia"
        tvPages.text = "Belum tersedia"
        tvLanguage.text = "Belum tersedia"

        tvIsbn.text =
            isbn.ifBlank { "Belum tersedia" }

        tvSynopsis.text =
            "Sinopsis belum tersedia untuk buku ini."

        val recentReviews = LocalLibraryStore.getReviews(this, bookId).take(3)
        tvReviewSummary.text = if (recentReviews.isNotEmpty()) {
            recentReviews.joinToString("\n\n") { review ->
                "★ ${review.rating}/5\n${review.comment.ifBlank { "Tanpa komentar." }}"
            }
        } else if (reviewCount > 0) {
            "Terdapat $reviewCount ulasan pengguna."
        } else {
            "Belum ada pengguna yang memberikan ulasan."
        }
    }

    // ================= HEADER ACTIONS =================

    private fun setupHeaderActions() {

        btnBack.setOnClickListener {
            finish()
        }

        btnFavorite.setOnClickListener {
            isFavorite = LocalLibraryStore.toggleFavorite(this, bookId)
            btnFavorite.text = if (isFavorite) "♥ Favorit" else "♡ Favorit"
            showMessage(if (isFavorite) "Buku ditambahkan ke favorit." else "Buku dihapus dari favorit.")
        }

        btnShare.setOnClickListener {

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"

                putExtra(
                    Intent.EXTRA_TEXT,
                    "Buku: $bookTitle\nPenulis: $bookAuthor\nLibSpace Library"
                )
            }

            startActivity(
                Intent.createChooser(
                    shareIntent,
                    "Bagikan Buku"
                )
            )
        }

    }

    private fun actualRole(): PreviewRole {
        if (!UserSession.isLoggedIn(this)) return PreviewRole.GUEST
        if (UserSession.hasUnpaidFines(this)) return PreviewRole.FINES
        return when (UserSession.membershipStatus(this)) {
            "ACTIVE" -> PreviewRole.ACTIVE
            "EXPIRED" -> PreviewRole.EXPIRED
            else -> PreviewRole.NON_MEMBER
        }
    }

    // ================= BORROW ACTION BUTTONS =================

    private fun setupBorrowActions() {
        btnBorrowEbook.setOnClickListener { handleEbookAction() }
        btnBorrowPhysical.setOnClickListener { handlePhysicalAction() }
    }

    // ================= UPDATE ROLE =================

    private fun updateRolePreview(role: PreviewRole) {

        currentRole = role

        styleRoleButton(btnRoleActive, role == PreviewRole.ACTIVE)
        styleRoleButton(btnRoleNonMember, role == PreviewRole.NON_MEMBER)
        styleRoleButton(btnRoleExpired, role == PreviewRole.EXPIRED)
        styleRoleButton(btnRoleGuest, role == PreviewRole.GUEST)
        styleRoleButton(btnRoleFines, role == PreviewRole.FINES)

        val hasEbook = formats.any {
            it.equals("E-book", true)
        }

        val hasPhysical = formats.any {
            it.equals("Fisik", true)
        }

        val ebookAvailable = availableFormats.any {
            it.equals("E-book", true)
        }

        val physicalAvailable = availableFormats.any {
            it.equals("Fisik", true)
        }

        when (role) {

            PreviewRole.ACTIVE -> {

                tvRoleStatus.text =
                    "Member Aktif: dapat meminjam E-book dan buku fisik."

                configureActionButton(
                    btnBorrowEbook,
                    availabilityLabel("E-book", hasEbook, ebookAvailable),
                    hasEbook && ebookAvailable,
                    true
                )

                configureActionButton(
                    btnBorrowPhysical,
                    availabilityLabel("Buku Fisik", hasPhysical, physicalAvailable)
                        .let {
                            if (hasPhysical && physicalAvailable) "Pinjam Buku" else it
                        },
                    hasPhysical && physicalAvailable,
                    false
                )
            }

            PreviewRole.NON_MEMBER -> {

                tvRoleStatus.text =
                    "Non-Member terdaftar: dapat meminjam E-book dan mengajukan baca di tempat."

                configureActionButton(
                    btnBorrowEbook,
                    availabilityLabel("E-book", hasEbook, ebookAvailable),
                    hasEbook && ebookAvailable,
                    true
                )

                configureActionButton(
                    btnBorrowPhysical,
                    if (hasPhysical && physicalAvailable)
                        "Ajukan Baca di Tempat"
                    else
                        availabilityLabel("Buku Fisik", hasPhysical, physicalAvailable),
                    hasPhysical && physicalAvailable,
                    false
                )
            }

            PreviewRole.EXPIRED -> {

                tvRoleStatus.text =
                    "Member Expired: akun tetap dapat meminjam E-book. Buku fisik hanya baca di tempat."

                configureActionButton(
                    btnBorrowEbook,
                    availabilityLabel("E-book", hasEbook, ebookAvailable),
                    hasEbook && ebookAvailable,
                    true
                )

                configureActionButton(
                    btnBorrowPhysical,
                    if (hasPhysical && physicalAvailable)
                        "Ajukan Baca di Tempat"
                    else
                        availabilityLabel("Buku Fisik", hasPhysical, physicalAvailable),
                    hasPhysical && physicalAvailable,
                    false
                )
            }

            PreviewRole.GUEST -> {

                tvRoleStatus.text =
                    "Tamu: harus login untuk meminjam E-book. Buku fisik dapat dibaca di tempat."

                configureActionButton(
                    btnBorrowEbook,
                    "Login untuk E-book",
                    true,
                    true
                )

                configureActionButton(
                    btnBorrowPhysical,
                    if (hasPhysical && physicalAvailable)
                        "Baca di Tempat"
                    else
                        availabilityLabel("Buku Fisik", hasPhysical, physicalAvailable),
                    hasPhysical && physicalAvailable,
                    false
                )
            }

            PreviewRole.FINES -> {

                tvRoleStatus.text =
                    "Denda belum lunas: seluruh peminjaman baru diblokir sampai pembayaran dilunasi."

                configureActionButton(
                    btnBorrowEbook,
                    "Denda Belum Lunas",
                    false,
                    true
                )

                configureActionButton(
                    btnBorrowPhysical,
                    "Denda Belum Lunas",
                    false,
                    false
                )
            }
        }
    }

    // ================= BUTTON STYLE =================

    private fun styleRoleButton(
        button: MaterialButton,
        selected: Boolean
    ) {

        button.backgroundTintList =
            ColorStateList.valueOf(
                if (selected) {
                    Color.parseColor("#3D568F")
                } else {
                    Color.parseColor("#E7EEFF")
                }
            )

        button.setTextColor(
            if (selected) Color.WHITE
            else Color.parseColor("#243E76")
        )
    }

    private fun configureActionButton(
        button: MaterialButton,
        label: String,
        enabled: Boolean,
        primary: Boolean
    ) {

        button.text = label
        button.isEnabled = enabled
        button.alpha = if (enabled) 1f else 0.55f

        button.backgroundTintList =
            ColorStateList.valueOf(
                if (primary) {
                    Color.parseColor("#3D568F")
                } else {
                    Color.parseColor("#D7E2FF")
                }
            )

        button.setTextColor(
            if (primary) Color.WHITE
            else Color.parseColor("#243E76")
        )
    }

    private fun availabilityLabel(
        format: String,
        exists: Boolean,
        available: Boolean
    ): String {

        return when {
            !exists -> "$format Tidak Tersedia"
            !available -> "$format Sedang Dipinjam"
            else -> format
        }
    }

    // ================= BORROW ACTIONS =================

    private fun handleEbookAction() {
        if (!UserSession.isLoggedIn(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            return
        }
        if (UserSession.hasUnpaidFines(this)) {
            showMessage("Selesaikan pembayaran denda terlebih dahulu.")
            return
        }

        val existing = LocalLibraryStore.existingActiveEbook(this, bookId)
        if (existing != null) {
            openLoanDetail(existing.id)
            return
        }

        val result = LocalLibraryStore.requestEbook(this, bookId, bookTitle)
        if (result.success) {
            showMessage(result.message)
            result.loanId?.let { openLoanDetail(it) }
        } else {
            showMessage(result.message)
        }
    }

    private fun handlePhysicalAction() {
        if (UserSession.hasUnpaidFines(this)) {
            showMessage("Selesaikan pembayaran denda terlebih dahulu.")
            return
        }

        val result = when (currentRole) {
            PreviewRole.ACTIVE -> LocalLibraryStore.requestPhysical(this, bookId, bookTitle)
            PreviewRole.NON_MEMBER, PreviewRole.EXPIRED, PreviewRole.GUEST ->
                LocalLibraryStore.requestOnsite(this, bookId, bookTitle)
            PreviewRole.FINES -> LocalLibraryStore.OperationResult(false, "Selesaikan pembayaran denda terlebih dahulu.")
        }

        if (result.success) {
            if (UserSession.isLoggedIn(this)) {
                showMessage(result.message)
                startActivity(Intent(this, BorrowingActivity::class.java))
            } else {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Pengajuan Baca di Tempat")
                    .setMessage("${result.message}\nKode pengajuan: ${result.loanId ?: "-"}\nTunjukkan kode ini kepada Petugas.")
                    .setPositiveButton("Mengerti", null)
                    .show()
            }
        } else {
            showMessage(result.message)
        }
    }

    private fun openLoanDetail(loanId: String) {
        startActivity(Intent(this, BorrowDetailActivity::class.java).apply {
            putExtra(BorrowDetailActivity.EXTRA_LOAN_ID, loanId)
        })
    }

    // ================= MESSAGE =================

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
