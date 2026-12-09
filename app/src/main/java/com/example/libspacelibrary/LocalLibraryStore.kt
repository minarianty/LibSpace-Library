package com.example.libspacelibrary

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Penyimpanan lokal prototipe LibSpace.
 * Data hanya tersimpan pada perangkat ini; belum tersinkron ke perangkat lain.
 */
object LocalLibraryStore {
    private const val PREFS = "libspace_local_library"
    private const val KEY_LOANS = "loans"
    private const val KEY_NOTICES = "notices"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_REVIEWS = "reviews"
    private const val KEY_FINE_AMOUNT = "fine_amount"
    private const val KEY_PDF_PREFIX = "pdf_"
    private const val DAY = 24L * 60L * 60L * 1000L

    data class OperationResult(
        val success: Boolean,
        val message: String,
        val loanId: String? = null
    )

    data class Loan(
        val id: String,
        val userEmail: String,
        val bookId: String,
        val title: String,
        val type: String,
        var status: String,
        val requestedAt: Long,
        var borrowedAt: Long,
        var dueAt: Long,
        var returnedAt: Long,
        var extensionCount: Int,
        var note: String = "",
        var reminder3Sent: Boolean = false,
        var reminder1Sent: Boolean = false,
        var reminderDueSent: Boolean = false
    )

    data class Notice(
        val id: String,
        val title: String,
        val body: String,
        val category: String,
        val createdAt: Long,
        val userEmail: String,
        var read: Boolean
    )

    data class Review(
        val id: String,
        val userEmail: String,
        val bookId: String,
        val rating: Int,
        val comment: String,
        val createdAt: Long
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun currentEmail(context: Context) =
        if (UserSession.isLoggedIn(context)) UserSession.email(context).trim().lowercase(Locale.ROOT) else ""

    private fun loans(context: Context): MutableList<Loan> {
        val array = JSONArray(prefs(context).getString(KEY_LOANS, "[]"))
        val result = mutableListOf<Loan>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            result.add(
                Loan(
                    id = o.optString("id"),
                    userEmail = o.optString("userEmail"),
                    bookId = o.optString("bookId"),
                    title = o.optString("title"),
                    type = o.optString("type"),
                    status = o.optString("status"),
                    requestedAt = o.optLong("requestedAt"),
                    borrowedAt = o.optLong("borrowedAt"),
                    dueAt = o.optLong("dueAt"),
                    returnedAt = o.optLong("returnedAt"),
                    extensionCount = o.optInt("extensionCount"),
                    note = o.optString("note"),
                    reminder3Sent = o.optBoolean("reminder3Sent"),
                    reminder1Sent = o.optBoolean("reminder1Sent"),
                    reminderDueSent = o.optBoolean("reminderDueSent")
                )
            )
        }
        return result
    }

    private fun saveLoans(context: Context, items: List<Loan>) {
        val array = JSONArray()
        items.forEach { loan ->
            array.put(
                JSONObject().apply {
                    put("id", loan.id)
                    put("userEmail", loan.userEmail)
                    put("bookId", loan.bookId)
                    put("title", loan.title)
                    put("type", loan.type)
                    put("status", loan.status)
                    put("requestedAt", loan.requestedAt)
                    put("borrowedAt", loan.borrowedAt)
                    put("dueAt", loan.dueAt)
                    put("returnedAt", loan.returnedAt)
                    put("extensionCount", loan.extensionCount)
                    put("note", loan.note)
                    put("reminder3Sent", loan.reminder3Sent)
                    put("reminder1Sent", loan.reminder1Sent)
                    put("reminderDueSent", loan.reminderDueSent)
                }
            )
        }
        prefs(context).edit().putString(KEY_LOANS, array.toString()).apply()
    }

    private fun notices(context: Context): MutableList<Notice> {
        val array = JSONArray(prefs(context).getString(KEY_NOTICES, "[]"))
        val result = mutableListOf<Notice>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            result.add(
                Notice(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    category = o.optString("category"),
                    createdAt = o.optLong("createdAt"),
                    userEmail = o.optString("userEmail"),
                    read = o.optBoolean("read")
                )
            )
        }
        return result
    }

    private fun saveNotices(context: Context, items: List<Notice>) {
        val array = JSONArray()
        items.forEach { n ->
            array.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("category", n.category)
                    put("createdAt", n.createdAt)
                    put("userEmail", n.userEmail)
                    put("read", n.read)
                }
            )
        }
        prefs(context).edit().putString(KEY_NOTICES, array.toString()).apply()
    }

    private fun reviews(context: Context): MutableList<Review> {
        val array = JSONArray(prefs(context).getString(KEY_REVIEWS, "[]"))
        val result = mutableListOf<Review>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            result.add(
                Review(
                    id = o.optString("id"),
                    userEmail = o.optString("userEmail"),
                    bookId = o.optString("bookId"),
                    rating = o.optInt("rating"),
                    comment = o.optString("comment"),
                    createdAt = o.optLong("createdAt")
                )
            )
        }
        return result
    }

    private fun saveReviews(context: Context, items: List<Review>) {
        val array = JSONArray()
        items.forEach { r ->
            array.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("userEmail", r.userEmail)
                    put("bookId", r.bookId)
                    put("rating", r.rating)
                    put("comment", r.comment)
                    put("createdAt", r.createdAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_REVIEWS, array.toString()).apply()
    }

    private fun addNotice(context: Context, title: String, body: String, category: String) {
        val all = notices(context)
        all.add(
            0,
            Notice(UUID.randomUUID().toString(), title, body, category, System.currentTimeMillis(), currentEmail(context), false)
        )
        saveNotices(context, all.take(100))
    }

    fun addNotification(context: Context, title: String, body: String, category: String = "Informasi") {
        addNotice(context, title, body, category)
    }

    fun getNotifications(context: Context): List<Notice> =
        notices(context).filter { it.userEmail == currentEmail(context) }.sortedByDescending { it.createdAt }

    fun unreadNotificationCount(context: Context): Int =
        notices(context).count { it.userEmail == currentEmail(context) && !it.read }

    fun markNotificationRead(context: Context, id: String) {
        val all = notices(context)
        all.find { it.id == id && it.userEmail == currentEmail(context) }?.read = true
        saveNotices(context, all)
    }

    fun markAllNotificationsRead(context: Context) {
        val all = notices(context)
        all.filter { it.userEmail == currentEmail(context) }.forEach { it.read = true }
        saveNotices(context, all)
    }

    fun toggleFavorite(context: Context, bookId: String): Boolean {
        val p = prefs(context)
        val favoriteKey = KEY_FAVORITES + "_" + currentEmail(context)
        val favorites = p.getStringSet(favoriteKey, emptySet<String>())?.toMutableSet() ?: mutableSetOf<String>()
        val nowFavorite = if (favorites.contains(bookId)) {
            favorites.remove(bookId)
            false
        } else {
            favorites.add(bookId)
            true
        }
        p.edit().putStringSet(favoriteKey, favorites).apply()
        return nowFavorite
    }

    fun isFavorite(context: Context, bookId: String): Boolean =
        prefs(context).getStringSet(KEY_FAVORITES + "_" + currentEmail(context), emptySet())?.contains(bookId) == true

    fun getFavoriteIds(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_FAVORITES + "_" + currentEmail(context), emptySet())?.toSet() ?: emptySet()

    private fun refreshEbookLoans(context: Context) {
        val all = loans(context)
        val now = System.currentTimeMillis()
        var changed = false
        all.filter { it.userEmail == currentEmail(context) && it.type == "EBOOK" && it.status == "ACTIVE" && it.dueAt > 0 && it.dueAt <= now }
            .forEach { loan ->
                if (loan.extensionCount == 0) {
                    loan.dueAt += 7L * DAY
                    loan.extensionCount = 1
                    loan.reminder3Sent = false
                    loan.reminder1Sent = false
                    loan.reminderDueSent = false
                    addNotice(
                        context,
                        "Perpanjangan E-book Otomatis",
                        "Masa baca \"${loan.title}\" diperpanjang otomatis selama 7 hari.",
                        "Peminjaman E-book"
                    )
                    if (loan.dueAt <= now) {
                        loan.status = "EXPIRED"
                        loan.returnedAt = now
                    }
                } else {
                    loan.status = "EXPIRED"
                    loan.returnedAt = now
                }
                if (loan.status == "EXPIRED") {
                    addNotice(
                        context,
                        "Masa Peminjaman E-book Berakhir",
                        "Masa akses \"${loan.title}\" telah berakhir.",
                        "Peminjaman E-book"
                    )
                }
                changed = true
            }
        if (changed) saveLoans(context, all)
    }

    private fun refreshDueReminders(context: Context) {
        val all = loans(context)
        val now = System.currentTimeMillis()
        var changed = false
        all.filter {
            it.userEmail == currentEmail(context) &&
                it.status == "ACTIVE" &&
                it.type in setOf("EBOOK", "PHYSICAL") &&
                it.dueAt > 0L
        }.forEach { loan ->
            val remaining = loan.dueAt - now
            if (remaining <= 3L * DAY && remaining > DAY && !loan.reminder3Sent) {
                addNotice(
                    context,
                    "Pengingat H-3 Pengembalian",
                    "\"${loan.title}\" akan jatuh tempo dalam 3 hari.",
                    if (loan.type == "EBOOK") "Peminjaman E-book" else "Buku Fisik"
                )
                loan.reminder3Sent = true
                changed = true
            } else if (remaining <= DAY && remaining > 0L && !loan.reminder1Sent) {
                addNotice(
                    context,
                    "Pengingat H-1 Pengembalian",
                    "\"${loan.title}\" akan jatuh tempo besok.",
                    if (loan.type == "EBOOK") "Peminjaman E-book" else "Buku Fisik"
                )
                loan.reminder1Sent = true
                changed = true
            } else if (remaining <= 0L && !loan.reminderDueSent) {
                addNotice(
                    context,
                    "Batas Pengembalian Tercapai",
                    "\"${loan.title}\" telah mencapai tanggal jatuh tempo.",
                    if (loan.type == "EBOOK") "Peminjaman E-book" else "Buku Fisik"
                )
                loan.reminderDueSent = true
                changed = true
            }
        }
        if (changed) saveLoans(context, all)
    }

    fun getLoans(context: Context): List<Loan> {
        refreshEbookLoans(context)
        refreshDueReminders(context)
        return loans(context)
            .filter { it.userEmail == currentEmail(context) }
            .sortedByDescending { it.requestedAt }
    }

    fun getLoan(context: Context, id: String): Loan? =
        getLoans(context).firstOrNull { it.id == id }

    fun activeEbookCount(context: Context): Int =
        getLoans(context).count { it.type == "EBOOK" && it.status == "ACTIVE" }

    fun activePhysicalCount(context: Context): Int =
        getLoans(context).count {
            it.type == "PHYSICAL" && it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
        }

    fun isPhysicalAvailable(context: Context, bookId: String): Boolean {
        // Ketersediaan eksemplar fisik merupakan inventaris bersama pada perangkat ini.
        val unavailable = loans(context).any {
            it.bookId == bookId && it.type == "PHYSICAL" &&
                it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
        }
        return !unavailable
    }

    fun existingActiveEbook(context: Context, bookId: String): Loan? =
        getLoans(context).firstOrNull {
            it.bookId == bookId && it.type == "EBOOK" && it.status == "ACTIVE"
        }

    fun requestEbook(context: Context, bookId: String, title: String): OperationResult {
        if (!UserSession.isLoggedIn(context)) {
            return OperationResult(false, "Silakan masuk ke akun terlebih dahulu.")
        }
        if (UserSession.hasUnpaidFines(context)) {
            return OperationResult(false, "Lunasi denda terlebih dahulu sebelum membuat peminjaman baru.")
        }
        refreshEbookLoans(context)
        val all = loans(context)
        val email = currentEmail(context)
        if (all.count { it.userEmail == email && it.type == "EBOOK" && it.status == "ACTIVE" } >= 3) {
            return OperationResult(false, "Batas maksimal 3 E-book aktif sudah tercapai.")
        }
        if (all.any { it.userEmail == email && it.bookId == bookId && it.type == "EBOOK" && it.status == "ACTIVE" }) {
            return OperationResult(false, "E-book ini sudah ada dalam daftar peminjaman aktif Anda.")
        }
        val now = System.currentTimeMillis()
        val loan = Loan(
            id = "EB-${UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)}",
            userEmail = email,
            bookId = bookId,
            title = title,
            type = "EBOOK",
            status = "ACTIVE",
            requestedAt = now,
            borrowedAt = now,
            dueAt = now + 14L * DAY,
            returnedAt = 0L,
            extensionCount = 0
        )
        all.add(loan)
        saveLoans(context, all)
        addNotice(context, "Peminjaman E-book Berhasil", "Akses baca \"${title}\" aktif selama 14 hari. Perpanjangan otomatis dapat diberikan satu kali selama 7 hari.", "Peminjaman E-book")
        return OperationResult(true, "E-book berhasil dipinjam. Masa akses 14 hari.", loan.id)
    }

    fun requestPhysical(context: Context, bookId: String, title: String): OperationResult {
        if (!UserSession.isLoggedIn(context)) {
            return OperationResult(false, "Silakan masuk ke akun terlebih dahulu.")
        }
        if (UserSession.membershipStatus(context) != "ACTIVE") {
            return OperationResult(false, "Peminjaman buku fisik hanya tersedia untuk Member Aktif. Anda dapat mengajukan baca di tempat.")
        }
        if (UserSession.hasUnpaidFines(context)) {
            return OperationResult(false, "Lunasi denda terlebih dahulu sebelum membuat peminjaman baru.")
        }
        val all = loans(context)
        val email = currentEmail(context)
        val currentCount = all.count {
            it.userEmail == email && it.type == "PHYSICAL" &&
                it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
        }
        if (currentCount >= 3) return OperationResult(false, "Batas maksimal 3 buku fisik sedang dipinjam atau menunggu persetujuan.")
        if (all.any {
                it.userEmail == email && it.bookId == bookId && it.type == "PHYSICAL" &&
                    it.status in setOf("PENDING", "ACTIVE", "EXTENSION_PENDING", "RETURN_REQUESTED")
            }) {
            return OperationResult(false, "Buku ini sudah ada dalam daftar peminjaman Anda.")
        }
        if (!isPhysicalAvailable(context, bookId)) {
            return OperationResult(false, "Buku fisik sedang tidak tersedia.")
        }
        val now = System.currentTimeMillis()
        val loan = Loan(
            id = "BK-${UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)}",
            userEmail = email,
            bookId = bookId,
            title = title,
            type = "PHYSICAL",
            status = "PENDING",
            requestedAt = now,
            borrowedAt = 0L,
            dueAt = 0L,
            returnedAt = 0L,
            extensionCount = 0,
            note = "Menunggu validasi Petugas"
        )
        all.add(loan)
        saveLoans(context, all)
        addNotice(context, "Pengajuan Buku Fisik Dikirim", "Pengajuan peminjaman \"${title}\" menunggu validasi Petugas.", "Peminjaman Buku Fisik")
        return OperationResult(true, "Pengajuan berhasil dikirim dan menunggu validasi Petugas.", loan.id)
    }

    fun requestOnsite(context: Context, bookId: String, title: String): OperationResult {
        val all = loans(context)
        val email = currentEmail(context)
        val hasRequest = all.any {
            it.userEmail == email && it.bookId == bookId && it.type == "ONSITE" &&
                it.status in setOf("PENDING", "APPROVED")
        }
        if (hasRequest) return OperationResult(false, "Pengajuan baca di tempat untuk buku ini masih aktif.")
        if (!isPhysicalAvailable(context, bookId)) {
            return OperationResult(false, "Buku fisik sedang tidak tersedia.")
        }
        val now = System.currentTimeMillis()
        val loan = Loan(
            id = "RD-${UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)}",
            userEmail = email,
            bookId = bookId,
            title = title,
            type = "ONSITE",
            status = "PENDING",
            requestedAt = now,
            borrowedAt = 0L,
            dueAt = 0L,
            returnedAt = 0L,
            extensionCount = 0,
            note = "Menunggu konfirmasi Petugas"
        )
        all.add(loan)
        saveLoans(context, all)
        addNotice(context, "Pengajuan Baca di Tempat", "Pengajuan membaca \"${title}\" di perpustakaan menunggu konfirmasi Petugas.", "Baca di Tempat")
        return OperationResult(true, "Pengajuan baca di tempat berhasil dikirim.", loan.id)
    }

    // Dipanggil modul Petugas saat permintaan buku fisik disetujui.
    fun approvePhysicalLoan(context: Context, loanId: String): Boolean {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.type == "PHYSICAL" && it.status == "PENDING" } ?: return false
        val now = System.currentTimeMillis()
        loan.status = "ACTIVE"
        loan.borrowedAt = now
        loan.dueAt = now + 7L * DAY
        loan.note = ""
        saveLoans(context, all)
        addNotice(context, "Peminjaman Buku Fisik Disetujui", "Peminjaman \"${loan.title}\" disetujui. Batas pengembalian 7 hari sejak persetujuan.", "Peminjaman Buku Fisik")
        return true
    }

    fun rejectLoan(context: Context, loanId: String, reason: String = "Permintaan tidak dapat disetujui."): Boolean {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.status == "PENDING" } ?: return false
        loan.status = "REJECTED"
        loan.note = reason
        loan.returnedAt = System.currentTimeMillis()
        saveLoans(context, all)
        addNotice(context, "Pengajuan Tidak Disetujui", "\"${loan.title}\": $reason", "Peminjaman")
        return true
    }

    fun requestPhysicalReturn(context: Context, loanId: String): OperationResult {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.userEmail == currentEmail(context) } 
            ?: return OperationResult(false, "Data peminjaman tidak ditemukan.")
        if (loan.type != "PHYSICAL" || loan.status != "ACTIVE") {
            return OperationResult(false, "Peminjaman ini tidak dapat diajukan untuk pengembalian.")
        }
        loan.status = "RETURN_REQUESTED"
        loan.note = "Menunggu konfirmasi pengembalian oleh Petugas"
        saveLoans(context, all)
        addNotice(context, "Pengembalian Diajukan", "Pengembalian \"${loan.title}\" menunggu konfirmasi Petugas.", "Pengembalian")
        return OperationResult(true, "Pengajuan pengembalian dikirim. Tunggu konfirmasi Petugas.", loan.id)
    }

    fun returnEbook(context: Context, loanId: String): OperationResult {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.userEmail == currentEmail(context) }
            ?: return OperationResult(false, "Data peminjaman tidak ditemukan.")
        if (loan.type != "EBOOK" || loan.status != "ACTIVE") {
            return OperationResult(false, "E-book ini tidak dapat dikembalikan.")
        }
        loan.status = "RETURNED"
        loan.returnedAt = System.currentTimeMillis()
        saveLoans(context, all)
        addNotice(context, "E-book Dikembalikan", "\"${loan.title}\" berhasil dikembalikan.", "Pengembalian")
        return OperationResult(true, "E-book berhasil dikembalikan.")
    }

    fun requestPhysicalExtension(context: Context, loanId: String): OperationResult {
        if (UserSession.hasUnpaidFines(context)) {
            return OperationResult(false, "Lunasi denda terlebih dahulu.")
        }
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.userEmail == currentEmail(context) }
            ?: return OperationResult(false, "Data peminjaman tidak ditemukan.")
        if (loan.type != "PHYSICAL" || loan.status != "ACTIVE") {
            return OperationResult(false, "Hanya peminjaman buku fisik aktif yang dapat diperpanjang.")
        }
        if (loan.extensionCount >= 1) {
            return OperationResult(false, "Buku ini sudah pernah diperpanjang.")
        }
        loan.status = "EXTENSION_PENDING"
        loan.note = "Menunggu persetujuan perpanjangan Petugas"
        saveLoans(context, all)
        addNotice(context, "Pengajuan Perpanjangan Dikirim", "Perpanjangan buku \"${loan.title}\" selama 7 hari menunggu persetujuan Petugas.", "Perpanjangan")
        return OperationResult(true, "Pengajuan perpanjangan dikirim dan menunggu persetujuan Petugas.")
    }

    // Dipanggil modul Petugas setelah perpanjangan disetujui.
    fun approvePhysicalExtension(context: Context, loanId: String): Boolean {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.type == "PHYSICAL" && it.status == "EXTENSION_PENDING" } ?: return false
        loan.dueAt += 7L * DAY
        loan.extensionCount = 1
        loan.status = "ACTIVE"
        loan.note = ""
        saveLoans(context, all)
        addNotice(context, "Perpanjangan Disetujui", "Masa peminjaman \"${loan.title}\" diperpanjang selama 7 hari.", "Perpanjangan")
        return true
    }

    // Dipanggil modul Petugas setelah buku fisik diterima kembali.
    fun confirmPhysicalReturn(context: Context, loanId: String): Boolean {
        val all = loans(context)
        val loan = all.firstOrNull { it.id == loanId && it.type == "PHYSICAL" && it.status == "RETURN_REQUESTED" } ?: return false
        loan.status = "RETURNED"
        loan.returnedAt = System.currentTimeMillis()
        loan.note = ""
        saveLoans(context, all)
        addNotice(context, "Buku Fisik Dikembalikan", "\"${loan.title}\" telah dicatat kembali oleh Petugas.", "Pengembalian")
        return true
    }

    fun addReview(context: Context, bookId: String, rating: Int, comment: String): OperationResult {
        if (!UserSession.isLoggedIn(context)) return OperationResult(false, "Masuk ke akun untuk memberikan ulasan.")
        val eligible = getLoans(context).any {
            it.bookId == bookId && it.status == "RETURNED"
        }
        if (!eligible) return OperationResult(false, "Ulasan hanya dapat diberikan setelah transaksi selesai.")
        val all = reviews(context)
        if (all.any { it.bookId == bookId && it.userEmail == currentEmail(context) }) {
            return OperationResult(false, "Anda sudah memberikan ulasan untuk buku ini.")
        }
        all.add(Review(UUID.randomUUID().toString(), currentEmail(context), bookId, rating.coerceIn(1, 5), comment.trim(), System.currentTimeMillis()))
        saveReviews(context, all)
        addNotice(context, "Ulasan Berhasil Dikirim", "Terima kasih telah memberikan ulasan.", "Ulasan")
        return OperationResult(true, "Ulasan berhasil disimpan.")
    }

    fun reviewStats(context: Context, bookId: String): Pair<Double, Int> {
        val items = reviews(context).filter { it.bookId == bookId }
        return if (items.isEmpty()) 0.0 to 0 else items.map { it.rating }.average() to items.size
    }

    fun getReviews(context: Context, bookId: String): List<Review> =
        reviews(context).filter { it.bookId == bookId }.sortedByDescending { it.createdAt }

    fun hasReviewed(context: Context, bookId: String): Boolean =
        reviews(context).any { it.bookId == bookId && it.userEmail == currentEmail(context) }

    private fun fineKey(context: Context) = KEY_FINE_AMOUNT + "_" + currentEmail(context)

    fun fineAmount(context: Context): Long =
        prefs(context).getLong(fineKey(context), 0L)

    fun setFineAmount(context: Context, amount: Long) {
        prefs(context).edit().putLong(fineKey(context), amount.coerceAtLeast(0L)).apply()
        UserSession.setUnpaidFines(context, amount > 0L)
    }

    fun clearFine(context: Context) {
        prefs(context).edit().putLong(fineKey(context), 0L).apply()
        UserSession.setUnpaidFines(context, false)
        addNotice(context, "Pembayaran Denda Dicatat", "Status denda pada perangkat ini telah diperbarui menjadi lunas.", "Denda")
    }

    fun savePdfUri(context: Context, bookId: String, uri: String) {
        prefs(context).edit().putString(KEY_PDF_PREFIX + bookId, uri).apply()
    }

    fun pdfUri(context: Context, bookId: String): String? =
        prefs(context).getString(KEY_PDF_PREFIX + bookId, null)

    fun saveBookmarkPage(context: Context, bookId: String, page: Int) {
        prefs(context).edit().putInt("bookmark_$bookId", page.coerceAtLeast(0)).apply()
    }

    fun bookmarkPage(context: Context, bookId: String): Int =
        prefs(context).getInt("bookmark_$bookId", 0)

    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0L) return "Belum ditetapkan"
        return SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(timestamp))
    }
}
