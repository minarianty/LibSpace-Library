package com.example.libspacelibrary

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class EbookActivity : AppCompatActivity() {

    private data class Ebook(
        var judul: String,
        var penulis: String,
        var meta: String,
        var kategori: String,
        var ukuran: String,
        var status: String,
        var ref: String
    )

    private val semuaEbook = mutableListOf(
        Ebook("Algoritma & Struktur Data Modern", "Dr. Hendra Wijaya, M.Kom",
            "Penerbit Informatika â€¢ 2024 â€¢ ISBN 978-623-01-4421-9", "Ilmu Komputer",
            "4.2 MB", "Tersedia", "ebooks/2024/algoritma.pdf"),
        Ebook("Ekonomi Makro & Kebijakan Digital", "Prof. Sari Kusumawardani",
            "Salemba Empat â€¢ 2023 â€¢ ISBN 978-602-12-8890-4", "Ekonomi",
            "11.8 MB", "E-book", "ebooks/2023/ekonomi_makro.pdf"),
        Ebook("Metodologi Penelitian Kuantitatif", "Dr. Bambang Prasetyo",
            "Rajawali Pers â€¢ 2022 â€¢ ISBN 978-602-42-5102-1", "Metodologi",
            "6.5 MB", "Diarsipkan", "ebooks/2022/metodologi_kuantitatif.pdf")
    )

    private val tampilEbook = mutableListOf<Ebook>()
    private lateinit var adapter: EbookAdapter
    private var kataKunci = ""

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        handlePdf(uri, false)
    }
    private val replaceLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        handlePdf(uri, true)
    }
    private val coverLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            findViewById<TextView>(R.id.tvNamaCover).text = fileName(uri)
            AdminUi.toast(this, "Gambar sampul dipilih")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ebook)

        AdminUi.setup(this, "Koleksi", "koleksi")
        AdminUi.setupKoleksiSubnav(this, "ebook")

        adapter = EbookAdapter(tampilEbook)
        findViewById<RecyclerView>(R.id.rvEbook).apply {
            layoutManager = LinearLayoutManager(this@EbookActivity)
            this.adapter = this@EbookActivity.adapter
        }

        findViewById<EditText>(R.id.etCariEbook).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataKunci = s.toString().trim().lowercase()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val chips = listOf(
            R.id.chipSemuaEbook, R.id.chipKategoriEbook,
            R.id.chipTahunEbook, R.id.chipKetersediaanEbook
        )
        chips.forEach { id ->
            findViewById<View>(id).setOnClickListener {
                AdminUi.setActiveChip(this, chips, id)
                val label = findViewById<TextView>(id).text.toString().replace("â–¾", "").trim()
                AdminUi.toast(this, "Filter diterapkan: $label")
            }
        }

        findViewById<View>(R.id.btnFilterEbook).setOnClickListener {
            AdminUi.toast(this, "Filter lanjutan dibuka")
        }

        findViewById<View>(R.id.btnPilihPdf).setOnClickListener { pdfLauncher.launch("application/pdf") }
        findViewById<View>(R.id.btnPilihCover).setOnClickListener { coverLauncher.launch("image/*") }
        findViewById<Button>(R.id.btnPublikasiEbook).setOnClickListener {
            findViewById<ProgressBar>(R.id.progressUpload).progress = 100
            findViewById<TextView>(R.id.tvPersenUpload).text = "100%"
            findViewById<TextView>(R.id.tvStatusUpload).text =
                "100% Selesai â€¢ Tersimpan di Firebase Storage"
            AdminUi.toast(this, "E-book berhasil dipublikasikan ke koleksi digital")
        }

        applyFilters()

        if (intent.getBooleanExtra("focus_form", false)) {
            findViewById<android.widget.ScrollView>(R.id.scrollEbook).post {
                findViewById<View>(R.id.btnPilihPdf).let {
                    findViewById<android.widget.ScrollView>(R.id.scrollEbook)
                        .smoothScrollTo(0, it.top - 100)
                }
            }
        }
    }

    private fun applyFilters() {
        tampilEbook.clear()
        tampilEbook.addAll(semuaEbook.filter { ebook ->
            kataKunci.isEmpty() ||
                    ebook.judul.lowercase().contains(kataKunci) ||
                    ebook.penulis.lowercase().contains(kataKunci) ||
                    ebook.meta.lowercase().contains(kataKunci)
        })
        findViewById<TextView>(R.id.tvJumlahEbook).text = "${tampilEbook.size} Ditampilkan"
        adapter.notifyDataSetChanged()
    }

    private fun fileName(uri: Uri): String {
        var name = "berkas.pdf"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) name = cursor.getString(idx)
        }
        return name
    }

    private fun fileSize(uri: Uri): Long {
        var size = 0L
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst()) size = cursor.getLong(idx)
        }
        return size
    }

    private fun handlePdf(uri: Uri?, replace: Boolean) {
        if (uri == null) return
        val name = fileName(uri)
        if (!name.lowercase().endsWith(".pdf")) {
            AdminUi.toast(this, "Format tidak valid: hanya berkas .pdf yang diizinkan.")
            return
        }
        val sizeMb = fileSize(uri) / (1024f * 1024f)
        if (sizeMb > 50f) {
            AdminUi.toast(this, "Ukuran berkas melebihi batas maksimal 50MB.")
            return
        }
        if (replace) {
            AdminUi.toast(this, "Berkas PDF pengganti dipilih: $name")
        } else {
            findViewById<TextView>(R.id.tvNamaPdf).text =
                "$name (${String.format("%.1f", sizeMb)} MB)"
            AdminUi.toast(this, "Berkas PDF siap diunggah.")
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun editMetadata(ebook: Ebook) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@EbookActivity, R.color.on_surface))
                setPadding(0, dp(8), 0, 0)
            })
            val et = EditText(this).apply {
                setText(value)
                textSize = 14f
                setPadding(0, dp(4), 0, dp(4))
            }
            box.addView(et)
            return et
        }
        val judul = field("Judul", ebook.judul)
        val penulis = field("Penulis", ebook.penulis)

        AlertDialog.Builder(this)
            .setTitle("Edit Metadata")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                if (judul.text.isBlank()) {
                    AdminUi.toast(this, "Judul wajib diisi")
                    return@setPositiveButton
                }
                ebook.judul = judul.text.toString().trim()
                ebook.penulis = penulis.text.toString().trim()
                adapter.notifyDataSetChanged()
                AdminUi.toast(this, "Metadata E-book diperbarui")
            }
            .show()
    }

    private inner class EbookAdapter(private val items: MutableList<Ebook>) :
        RecyclerView.Adapter<EbookAdapter.EbookViewHolder>() {

        inner class EbookViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val judul: TextView = view.findViewById(R.id.tvJudulEbook)
            val penulis: TextView = view.findViewById(R.id.tvPenulisEbook)
            val meta: TextView = view.findViewById(R.id.tvMetaEbook)
            val kategori: TextView = view.findViewById(R.id.tvKategoriEbook)
            val ukuran: TextView = view.findViewById(R.id.tvUkuranEbook)
            val status: TextView = view.findViewById(R.id.tvStatusEbook)
            val ref: TextView = view.findViewById(R.id.tvStorageRef)
            val edit: Button = view.findViewById(R.id.btnEditEbook)
            val replace: Button = view.findViewById(R.id.btnReplacePdf)
            val preview: Button = view.findViewById(R.id.btnPreviewEbook)
            val archive: Button = view.findViewById(R.id.btnArchiveEbook)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): EbookViewHolder =
            EbookViewHolder(layoutInflater.inflate(R.layout.item_ebook, parent, false))

        override fun onBindViewHolder(holder: EbookViewHolder, position: Int) {
            val ebook = items[position]
            holder.judul.text = ebook.judul
            holder.penulis.text = ebook.penulis
            holder.meta.text = ebook.meta
            holder.kategori.text = ebook.kategori
            holder.ukuran.text = "âœ“ PDF Terunggah â€¢ ${ebook.ukuran}"
            holder.status.text = ebook.status
            holder.ref.text = "â–£ Firebase Storage Ref: ${ebook.ref}"
            holder.status.setBackgroundResource(
                when (ebook.status) {
                    "Diarsipkan" -> R.drawable.bg_pill_neutral
                    "E-book" -> R.drawable.bg_pill_secondary
                    else -> R.drawable.bg_pill_lime
                }
            )
            holder.archive.text = if (ebook.status == "Diarsipkan")
                "â†© Pulihkan" else "â–§ Archive E-book"
            holder.archive.setBackgroundResource(
                if (ebook.status == "Diarsipkan") R.drawable.bg_pill_lime
                else R.drawable.bg_btn_error
            )

            holder.edit.setOnClickListener { editMetadata(ebook) }
            holder.replace.setOnClickListener { replaceLauncher.launch("application/pdf") }
            holder.preview.setOnClickListener {
                AlertDialog.Builder(this@EbookActivity)
                    .setTitle("Pratinjau Dokumen")
                    .setMessage(
                        "${ebook.judul}\n${ebook.penulis}\n\n" +
                                "Pratinjau aman dibuka dari ${ebook.ref}. " +
                                "Tautan unduh PDF asli tidak diekspos ke pengguna umum."
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }
            holder.archive.setOnClickListener {
                if (ebook.status == "Diarsipkan") {
                    ebook.status = "Tersedia"
                    AdminUi.toast(this@EbookActivity, "E-book dipulihkan ke katalog aktif")
                } else {
                    AlertDialog.Builder(this@EbookActivity)
                        .setTitle("Arsipkan E-book")
                        .setMessage("Arsipkan \"${ebook.judul}\" dari katalog aktif?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Ya, Arsipkan") { _, _ ->
                            ebook.status = "Diarsipkan"
                            AdminUi.toast(this@EbookActivity, "E-book diarsipkan dari katalog aktif")
                        }
                        .show()
                }
                notifyItemChanged(position)
            }
        }

        override fun getItemCount() = items.size
    }
}
