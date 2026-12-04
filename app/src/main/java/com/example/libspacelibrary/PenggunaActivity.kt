package com.example.libspacelibrary

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PenggunaActivity : AppCompatActivity() {

    private data class Pengguna(
        var nama: String,
        val id: String,
        val statusMember: String,
        val statusKey: String,
        val email: String,
        val phone: String,
        val tanggal: String,
        val inisial: String,
        val infoPinjam: String,
        val infoDenda: String,
        var aktif: Boolean
    )

    private val semuaPengguna = mutableListOf(
        Pengguna("Nadia Kusuma Putri", "USR-2024-0112", "Member Aktif", "member-aktif",
            "nadia.kusuma@email.id", "+62 812-3456-7890", "14 Jan 2024", "NK",
            "Riwayat peminjaman (12 buku)", "Riwayat denda: Rp 0 (Bersih)", true),
        Pengguna("Bima Pratama Wijaya", "USR-2025-0048", "Pending", "pending",
            "bima.pratama@email.id", "+62 857-9012-3344", "02 Feb 2025", "BP",
            "Belum ada riwayat peminjaman", "Riwayat denda: Rp 0", true),
        Pengguna("Ratna Dewi Sartika", "USR-2023-0891", "Expired", "expired dibatasi",
            "ratna.dewi@email.id", "+62 813-2244-5566", "09 Nov 2023", "RD",
            "Riwayat peminjaman (24 buku)", "Riwayat denda: Rp 15.000 (Lunas)", false)
    )

    private val tampil = mutableListOf<Pengguna>()
    private lateinit var adapter: PenggunaAdapter

    private var filter = "all"
    private var query = ""

    private val tabs = listOf(
        R.id.tabSemuaPengguna to "all",
        R.id.tabMemberAktif to "member-aktif",
        R.id.tabNonMember to "non-member",
        R.id.tabPending to "pending",
        R.id.tabExpired to "expired",
        R.id.tabDibatasi to "dibatasi"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengguna)

        AdminUi.setup(this, "Pengguna", "pengguna")
        AdminUi.setupPenggunaSubnav(this, "pengguna")

        adapter = PenggunaAdapter(tampil)
        findViewById<RecyclerView>(R.id.rvPengguna).apply {
            layoutManager = LinearLayoutManager(this@PenggunaActivity)
            this.adapter = this@PenggunaActivity.adapter
        }

        tabs.forEach { (id, key) ->
            findViewById<View>(id).setOnClickListener {
                filter = key
                AdminUi.setActiveChip(this, tabs.map { it.first }, id)
                applyFilters()
            }
        }

        findViewById<EditText>(R.id.etCariPengguna).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s.toString().trim().lowercase()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        findViewById<View>(R.id.btnHapusCariPengguna).setOnClickListener {
            findViewById<EditText>(R.id.etCariPengguna).text.clear()
            AdminUi.toast(this, "Pencarian dihapus")
        }
        findViewById<Button>(R.id.btnTambahPengguna).setOnClickListener {
            AdminUi.toast(this, "Membuka formulir tambah pemustaka baru")
        }

        applyFilters()
    }

    private fun applyFilters() {
        tampil.clear()
        tampil.addAll(semuaPengguna.filter { user ->
            val cocokFilter = filter == "all" || user.statusKey.contains(filter)
            val teks = "${user.nama} ${user.id} ${user.email}".lowercase()
            val cocokQuery = query.isEmpty() || teks.contains(query)
            cocokFilter && cocokQuery
        })
        adapter.notifyDataSetChanged()
        findViewById<View>(R.id.emptyPengguna).visibility =
            if (tampil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun toggleStatus(user: Pengguna) {
        AlertDialog.Builder(this)
            .setTitle(if (user.aktif) "Nonaktifkan Akun" else "Aktifkan Akun")
            .setMessage(
                "Yakin ingin ${if (user.aktif) "menonaktifkan" else "mengaktifkan kembali"} " +
                        "akun ${user.nama}?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ ->
                user.aktif = !user.aktif
                adapter.notifyDataSetChanged()
                AdminUi.toast(this,
                    if (user.aktif) "Akun ${user.nama} diaktifkan kembali"
                    else "Akun ${user.nama} dinonaktifkan")
            }
            .show()
    }

    private inner class PenggunaAdapter(private val items: MutableList<Pengguna>) :
        RecyclerView.Adapter<PenggunaAdapter.PenggunaViewHolder>() {

        inner class PenggunaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val avatar: TextView = view.findViewById(R.id.tvAvatarPengguna)
            val nama: TextView = view.findViewById(R.id.tvNamaPengguna)
            val statusAkun: TextView = view.findViewById(R.id.tvStatusAkun)
            val id: TextView = view.findViewById(R.id.tvIdPengguna)
            val statusMember: TextView = view.findViewById(R.id.tvStatusMember)
            val tanggal: TextView = view.findViewById(R.id.tvTanggalDaftar)
            val email: TextView = view.findViewById(R.id.tvEmailPengguna)
            val phone: TextView = view.findViewById(R.id.tvTeleponPengguna)
            val detail: Button = view.findViewById(R.id.btnDetailPengguna)
            val edit: Button = view.findViewById(R.id.btnEditPengguna)
            val pinjam: Button = view.findViewById(R.id.btnRiwayatPinjam)
            val denda: Button = view.findViewById(R.id.btnRiwayatDenda)
            val toggle: Button = view.findViewById(R.id.btnTogglePengguna)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): PenggunaViewHolder =
            PenggunaViewHolder(layoutInflater.inflate(R.layout.item_pengguna, parent, false))

        override fun onBindViewHolder(holder: PenggunaViewHolder, position: Int) {
            val user = items[position]
            holder.avatar.text = user.inisial
            holder.nama.text = user.nama
            holder.statusAkun.text = if (user.aktif) "Aktif" else "Nonaktif"
            holder.statusAkun.setBackgroundResource(
                if (user.aktif) R.drawable.bg_pill_lime else R.drawable.bg_pill_error
            )
            holder.id.text = user.id
            holder.statusMember.text = user.statusMember
            holder.tanggal.text = "Daftar: ${user.tanggal}"
            holder.email.text = "âœ‰  ${user.email}"
            holder.phone.text = "â˜Ž  ${user.phone}"
            holder.toggle.text = if (user.aktif) "âŠ˜ Nonaktifkan" else "âœ“ Aktifkan"
            holder.toggle.setBackgroundResource(
                if (user.aktif) R.drawable.bg_btn_error else R.drawable.bg_pill_lime
            )

            holder.detail.setOnClickListener {
                AlertDialog.Builder(this@PenggunaActivity)
                    .setTitle(user.nama)
                    .setMessage(
                        "${user.id} â€¢ ${user.statusMember}\n${user.email}\n${user.phone}\n" +
                                "Terdaftar: ${user.tanggal}\nStatus akun: " +
                                if (user.aktif) "Aktif" else "Nonaktif"
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }
            holder.edit.setOnClickListener {
                val et = EditText(this@PenggunaActivity).apply {
                    setText(user.nama)
                    textSize = 14f
                    setPadding(dp(20), dp(12), dp(20), dp(12))
                }
                AlertDialog.Builder(this@PenggunaActivity)
                    .setTitle("Edit Akun")
                    .setView(et)
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Simpan") { _, _ ->
                        if (et.text.isNotBlank()) {
                            user.nama = et.text.toString().trim()
                            notifyItemChanged(position)
                            AdminUi.toast(this@PenggunaActivity, "Akun diperbarui")
                        }
                    }
                    .show()
            }
            holder.pinjam.setOnClickListener { AdminUi.toast(this@PenggunaActivity, user.infoPinjam) }
            holder.denda.setOnClickListener { AdminUi.toast(this@PenggunaActivity, user.infoDenda) }
            holder.toggle.setOnClickListener { toggleStatus(user) }
        }

        override fun getItemCount() = items.size
    }
}
