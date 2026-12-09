package com.example.libspacelibrary.reader

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R

class EbookReaderActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TITLE = "reader_title"
        const val EXTRA_BOOK_ID = "reader_book_id"
        private const val REQUEST_PDF = 401
    }

    private var textSize = 15f
    private var bookId = ""
    private var pageIndex = 0
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    private lateinit var root: View
    private lateinit var tvContent: TextView
    private lateinit var ivPage: ImageView
    private lateinit var tvPage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ebook_reader)

        root = findViewById(R.id.readerRoot)
        tvContent = findViewById(R.id.tvReaderContent)
        ivPage = findViewById(R.id.ivPdfPage)
        tvPage = findViewById(R.id.tvReaderPage)
        bookId = intent.getStringExtra(EXTRA_BOOK_ID).orEmpty()
        findViewById<TextView>(R.id.tvReaderTitle).text =
            intent.getStringExtra(EXTRA_TITLE) ?: "Pembaca E-book"

        findViewById<Button>(R.id.btnReaderBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnReaderOpenPdf).setOnClickListener { choosePdf() }
        findViewById<Button>(R.id.btnReaderPrevPage).setOnClickListener { showPage(pageIndex - 1) }
        findViewById<Button>(R.id.btnReaderNextPage).setOnClickListener { showPage(pageIndex + 1) }
        findViewById<Button>(R.id.btnTextSmaller).setOnClickListener {
            textSize = (textSize - 1f).coerceAtLeast(12f)
            tvContent.textSize = textSize
        }
        findViewById<Button>(R.id.btnTextLarger).setOnClickListener {
            textSize = (textSize + 1f).coerceAtMost(24f)
            tvContent.textSize = textSize
        }
        findViewById<Button>(R.id.btnReaderBookmark).setOnClickListener {
            LocalLibraryStore.saveBookmarkPage(this, bookId, pageIndex)
            Toast.makeText(this, "Penanda disimpan pada halaman ${pageIndex + 1}.", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnReaderTheme).setOnClickListener {
            val night = root.tag == "night"
            if (night) {
                root.setBackgroundColor(Color.parseColor("#FDFDF5"))
                tvContent.setTextColor(Color.parseColor("#1E293B"))
                root.tag = "day"
            } else {
                root.setBackgroundColor(Color.parseColor("#1E293B"))
                tvContent.setTextColor(Color.parseColor("#FDFDF5"))
                root.tag = "night"
            }
        }

        val savedUri = LocalLibraryStore.pdfUri(this, bookId)
        if (!savedUri.isNullOrBlank()) {
            try {
                openPdf(Uri.parse(savedUri), LocalLibraryStore.bookmarkPage(this, bookId))
            } catch (_: Exception) {
                closePdf()
                ivPage.visibility = View.GONE
                tvContent.visibility = View.VISIBLE
                tvPage.text = "PDF tersimpan tidak dapat dibuka. Pilih ulang file PDF."
            }
        }
    }

    private fun choosePdf() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_PDF)
    }

    @Deprecated("Deprecated in Android API; retained for compatibility with the current project.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PDF && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable permission.
            }
            LocalLibraryStore.savePdfUri(this, bookId, uri.toString())
            try {
                openPdf(uri, LocalLibraryStore.bookmarkPage(this, bookId))
            } catch (error: Exception) {
                closePdf()
                ivPage.visibility = View.GONE
                tvContent.visibility = View.VISIBLE
                tvPage.text = "File PDF gagal dibuka."
                Toast.makeText(this, error.message ?: "File PDF tidak dapat dibuka.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openPdf(uri: Uri, startPage: Int) {
        closePdf()
        fileDescriptor = contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("File PDF tidak dapat dibuka.")
        pdfRenderer = PdfRenderer(fileDescriptor!!)
        val pageCount = pdfRenderer?.pageCount ?: 0
        if (pageCount == 0) throw IllegalStateException("PDF tidak memiliki halaman.")
        ivPage.visibility = View.VISIBLE
        tvContent.visibility = View.GONE
        showPage(startPage.coerceIn(0, pageCount - 1))
    }

    private fun showPage(index: Int) {
        val renderer = pdfRenderer
        if (renderer == null) {
            tvPage.text = "PDF belum dipilih"
            Toast.makeText(this, "Pilih file PDF terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return
        }
        if (index !in 0 until renderer.pageCount) return

        val page = renderer.openPage(index)
        try {
            val maxWidth = resources.displayMetrics.widthPixels - (32 * resources.displayMetrics.density).toInt()
            val scale = maxWidth.toFloat() / page.width.toFloat()
            val width = maxWidth.coerceAtLeast(1)
            val height = (page.height * scale).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            ivPage.setImageBitmap(bitmap)
            pageIndex = index
            tvPage.text = "Halaman ${pageIndex + 1} dari ${renderer.pageCount}"
            LocalLibraryStore.saveBookmarkPage(this, bookId, pageIndex)
            findViewById<Button>(R.id.btnReaderPrevPage).isEnabled = pageIndex > 0
            findViewById<Button>(R.id.btnReaderNextPage).isEnabled = pageIndex < renderer.pageCount - 1
        } finally {
            page.close()
        }
    }

    private fun closePdf() {
        try { pdfRenderer?.close() } catch (_: Exception) {}
        try { fileDescriptor?.close() } catch (_: Exception) {}
        pdfRenderer = null
        fileDescriptor = null
    }

    override fun onDestroy() {
        closePdf()
        super.onDestroy()
    }
}
