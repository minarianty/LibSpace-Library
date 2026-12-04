package com.example.libspacelibrary

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BlacklistActivity : AppCompatActivity() {

    private data class Blacklist(
        var nama: String,
        val id: String,
        val jenis: String,
        var dibatasi: Boolean,
        val alasan: String,
        val tanggal: String,
        val trx: String,
        val inisial: String
    )

    private val semua = mutableListOf(
        Blacklist("Raka Pratama", "USR-2023-0419", "Anggota Reguler", true,
            "Keterlambatan pengembalian berulang >30 hari & belum menyelesaikan denda",
            "12 Okt 2024", "#TRX-2024-8812", "RP"),
        Blacklist("Siti Nurhaliza", "USR-2022-1184", "Anggota Mahasiswa", true,
            "Kerusakan berat pada 2 buku referensi & belum ada penggantian",
            "03 Nov 2024", "#TRX-2024-9104", "SN")
    )

    private val tampil = mutableListOf<Blacklist>()
    private lateinit var adapter: BlacklistAdapter
    private var filter = "all"
    private var query = ""

    private val chips = listOf(
        R.id.chipSemuaBlacklist to "all",
        R.id.chipDibatasi to "restricted",
        R.id.chipDicabut to "revoked"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blacklist)

        AdminUi.setup(this, "Pengguna", "pengguna")
        AdminUi.setupPenggunaSubnav(this, "blacklist")

        adapter = BlacklistAdapter(tampil)
        findViewById<RecyclerView>(R.id.rvBlacklist).apply {
            layoutManager = LinearLayoutManager(this@BlacklistActivity)
            this.adapter = this@BlacklistActivity.adapter
        }

        chips.forEach { (id, key) ->
            findViewById<View>(id).setOnClickListener {
                filter = key
                AdminUi.setActiveChip(this, chips.map { it.first }, id)
                applyFilters()
            }
        }

        findViewById<EditText>(R.id.etCariBlacklist).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s.toString().trim().lowercase()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        findViewById<View>(R.id.btnHapusCariBlacklist).setOnClickListener {
            findViewById<EditText>(R.id.etCariBlacklist).text.clear()
        }
        findViewById<Button>(R.id.btnTambahBlacklist).setOnClickListener { showAddDialog() }

        applyFilters()
    }

    private fun updateCounts() {
        val restricted = semua.count { it.dibatasi }
        val revoked = semua.size - restricted
        findViewById<TextView>(R.id.tvCountRestricted).text = "$restricted Dibatasi"
        findViewById<TextView>(R.id.tvCountRevoked).text = "$revoked Dicabut"
    }

    private fun applyFilters() {
        updateCounts()
        tampil.clear()
        tampil.addAll(semua.filter { item ->
            val cocokFilter = filter == "all" ||
                    (filter == "restricted" && item.dibatasi) ||
                    (filter == "revoked" && !item.dibatasi)
            val teks = "${item.nama} ${item.id} ${item.trx}".lowercase()
            cocokFilter && (query.isEmpty() || teks.contains(query))
        })
        adapter.notifyDataSetChanged()
        findViewById<View>(R.id.emptyBlacklist).visibility =
            if (tampil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun showAddDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun field(label: String, hint: String, multiline: Boolean = false): EditText {
            box.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@BlacklistActivity, R.color.on_surface))
                setPadding(0, dp(8), 0, 0)
            })
            val et = EditText(this).apply {
                this.hint = hint
                textSize = 14f
                minLines = if (multiline) 3 else 1
                setPadding(0, dp(4), 0, dp(4))
            }
            box.addView(et)
            return et
        }
        val nama = field("Nama / ID Pengguna", "Contoh: Budi Santoso (USR-2024-0192)")
        val alasan = field("Alasan Pembatasan (Wajib)", "Tuliskan alasan administratif secara jelas...", true)

        AlertDialog.Builder(this)
            .setTitle("Tambahkan ke Blacklist")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Pembatasan") { _, _ ->
                when {
                    nama.text.isBlank() -> AdminUi.toast(this, "Nama / ID wajib diisi")
                    alasan.text.isBlank() -> AdminUi.toast(this, "Alasan pembatasan wajib diisi")
                    else -> {
                        semua.add(0, Blacklist(
                            nama.text.toString().trim(),
                            "USR-BARU", "Anggota Reguler", true,
                            alasan.text.toString().trim(), "Hari ini", "-", "BR"
                        ))
                        applyFilters()
                        AdminUi.toast(this, "Pembatasan berhasil dicatat")
                    }
                }
            }
            .show()
    }

    private fun revoke(item: Blacklist) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Cabut Pembatasan")
            .setMessage(
                "Apakah Anda yakin ingin mencabut pembatasan akses akun ${item.nama}? " +
                        "Tindakan ini akan dicatat dalam riwayat administratif."
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Cabut") { _, _ ->
                item.dibatasi = false
                applyFilters()
                AdminUi.toast(this, "Pembatasan ${item.nama} dicabut")
            }
            .show()
    }

    private inner class BlacklistAdapter(private val items: MutableList<Blacklist>) :
        RecyclerView.Adapter<BlacklistAdapter.BlacklistViewHolder>() {

        inner class BlacklistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val avatar: TextView = view.findViewById(R.id.tvAvatarBlacklist)
            val nama: TextView = view.findViewById(R.id.tvNamaBlacklist)
            val id: TextView = view.findViewById(R.id.tvIdBlacklist)
            val status: TextView = view.findViewById(R.id.tvStatusBlacklist)
            val alasan: TextView = view.findViewById(R.id.tvAlasanBlacklist)
            val tanggal: TextView = view.findViewById(R.id.tvTanggalBlacklist)
            val trx: TextView = view.findViewById(R.id.tvTrxBlacklist)
            val detail: Button = view.findViewById(R.id.btnDetailBlacklist)
            val review: Button = view.findViewById(R.id.btnReviewBlacklist)
            val cabut: Button = view.findViewById(R.id.btnCabutBlacklist)
            val riwayat: Button = view.findViewById(R.id.btnRiwayatBlacklist)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): BlacklistViewHolder =
            BlacklistViewHolder(layoutInflater.inflate(R.layout.item_blacklist, parent, false))

        override fun onBindViewHolder(holder: BlacklistViewHolder, position: Int) {
            val item = items[position]
            holder.avatar.text = item.inisial
            holder.nama.text = item.nama
            holder.id.text = "${item.id} â€¢ ${item.jenis}"
            holder.status.text = if (item.dibatasi) "Dibatasi" else "Dicabut"
            holder.status.setBackgroundResource(
                if (item.dibatasi) R.drawable.bg_pill_error else R.drawable.bg_pill_neutral
            )
            holder.alasan.text = item.alasan
            holder.tanggal.text = "â–£  ${item.tanggal}"
            holder.trx.text = "â–£ ${item.trx}"
            holder.cabut.text = if (item.dibatasi) "âš¿ Cabut Pembatasan" else "âš¿ Pulihkan Pembatasan"

            holder.detail.setOnClickListener {
                AlertDialog.Builder(this@BlacklistActivity)
                    .setTitle(item.nama)
                    .setMessage(
                        "${item.id} â€¢ ${item.jenis}\nStatus: " +
                                "${if (item.dibatasi) "Dibatasi" else "Dicabut"}\n\n" +
                                "Alasan: ${item.alasan}\nTanggal: ${item.tanggal}\nTransaksi: ${item.trx}"
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }
            holder.review.setOnClickListener {
                AdminUi.toast(this@BlacklistActivity, "Meninjau status ${item.nama}")
            }
            holder.cabut.setOnClickListener {
                if (item.dibatasi) revoke(item)
                else {
                    item.dibatasi = true
                    applyFilters()
                    AdminUi.toast(this@BlacklistActivity, "Pembatasan ${item.nama} dipulihkan")
                }
            }
            holder.riwayat.setOnClickListener {
                AdminUi.toast(this@BlacklistActivity, "Riwayat administratif ${item.nama} dibuka")
            }
        }

        override fun getItemCount() = items.size
    }
}
