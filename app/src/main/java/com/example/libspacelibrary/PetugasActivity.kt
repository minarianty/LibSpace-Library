package com.example.libspacelibrary

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PetugasActivity : AppCompatActivity() {

    private data class Petugas(
        var nama: String,
        val id: String,
        val email: String,
        var jabatan: String,
        val tanggal: String,
        val aktivitas: String,
        var aktif: Boolean,
        val inisial: String
    )

    private val petugasList = mutableListOf(
        Petugas("Siti Aminah, S.S.I.", "LIB-STF-02", "siti.aminah@perpustakaan.id",
            "Petugas Sirkulasi Lt. 1", "12 Jan 2024", "Hari ini, 09:42 WIB", true, "SA"),
        Petugas("Budi Santoso, S.Kom.", "LIB-STF-05", "budi.santoso@perpustakaan.id",
            "Petugas Sirkulasi Lt. 2", "04 Mar 2024", "Kemarin, 16:15 WIB", true, "BS"),
        Petugas("Rina Kartika, A.Md.", "LIB-STF-08", "rina.kartika@perpustakaan.id",
            "Petugas Layanan Referensi", "19 Nov 2023", "14 Agu 2024, 11:20 WIB", false, "RK")
    )

    private lateinit var adapter: PetugasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_petugas)

        AdminUi.setup(this, "Pengguna", "pengguna")
        AdminUi.setupPenggunaSubnav(this, "petugas")

        adapter = PetugasAdapter(petugasList)
        findViewById<RecyclerView>(R.id.rvPetugas).apply {
            layoutManager = LinearLayoutManager(this@PetugasActivity)
            this.adapter = this@PetugasActivity.adapter
        }

        findViewById<Button>(R.id.btnTambahPetugas).setOnClickListener {
            findViewById<android.widget.ScrollView>(R.id.scrollPetugas).smoothScrollTo(
                0, findViewById<View>(R.id.formPetugas).top
            )
            findViewById<EditText>(R.id.etNamaPetugasBaru).requestFocus()
            AdminUi.toast(this, "Membuka form registrasi petugas baru")
        }

        findViewById<Button>(R.id.btnDaftarkanPetugas).setOnClickListener { daftarkanPetugas() }
    }

    private fun daftarkanPetugas() {
        val nama = findViewById<EditText>(R.id.etNamaPetugasBaru).text.toString().trim()
        val email = findViewById<EditText>(R.id.etEmailPetugasBaru).text.toString().trim()
        val jabatan = findViewById<EditText>(R.id.etJabatanPetugasBaru).text.toString().trim()
        val role = findViewById<Spinner>(R.id.spRolePetugasBaru).selectedItem.toString()

        when {
            nama.isEmpty() -> {
                findViewById<EditText>(R.id.etNamaPetugasBaru).error = "Nama wajib diisi"
                return
            }
            email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                findViewById<EditText>(R.id.etEmailPetugasBaru).error = "Email tidak valid"
                return
            }
            jabatan.isEmpty() -> {
                findViewById<EditText>(R.id.etJabatanPetugasBaru).error = "Jabatan wajib diisi"
                return
            }
        }

        val inisial = nama.split(" ").take(2).joinToString("") { it.first().uppercase() }
        petugasList.add(0, Petugas(nama, "LIB-STF-${(petugasList.size + 10)}", email,
            "$jabatan ($role)", "Hari ini", "Belum ada aktivitas", true, inisial))
        adapter.notifyDataSetChanged()
        listOf(R.id.etNamaPetugasBaru, R.id.etEmailPetugasBaru, R.id.etJabatanPetugasBaru)
            .forEach { findViewById<EditText>(it).text.clear() }
        AdminUi.toast(this, "Akun $nama berhasil didaftarkan")
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun toggleStatus(petugas: Petugas) {
        AlertDialog.Builder(this)
            .setTitle(if (petugas.aktif) "Nonaktifkan Akun" else "Aktifkan Akun")
            .setMessage("Yakin ingin mengubah status akun ${petugas.nama}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ ->
                petugas.aktif = !petugas.aktif
                adapter.notifyDataSetChanged()
                AdminUi.toast(this,
                    if (petugas.aktif) "Akun ${petugas.nama} diaktifkan"
                    else "Akun ${petugas.nama} dinonaktifkan")
            }
            .show()
    }

    private fun editPetugas(petugas: Petugas) {
        val box = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@PetugasActivity, R.color.on_surface))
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
        val nama = field("Nama Lengkap", petugas.nama)
        val jabatan = field("Jabatan", petugas.jabatan)

        AlertDialog.Builder(this)
            .setTitle("Edit Data Petugas")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                if (nama.text.isNotBlank()) {
                    petugas.nama = nama.text.toString().trim()
                    petugas.jabatan = jabatan.text.toString().trim()
                    adapter.notifyDataSetChanged()
                    AdminUi.toast(this, "Data petugas diperbarui")
                }
            }
            .show()
    }

    private inner class PetugasAdapter(private val items: MutableList<Petugas>) :
        RecyclerView.Adapter<PetugasAdapter.PetugasViewHolder>() {

        inner class PetugasViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val avatar: TextView = view.findViewById(R.id.tvAvatarPetugas)
            val nama: TextView = view.findViewById(R.id.tvNamaPetugas)
            val status: TextView = view.findViewById(R.id.tvStatusPetugas)
            val id: TextView = view.findViewById(R.id.tvIdPetugas)
            val email: TextView = view.findViewById(R.id.tvEmailPetugas)
            val jabatan: TextView = view.findViewById(R.id.tvJabatanPetugas)
            val tanggal: TextView = view.findViewById(R.id.tvTanggalPetugas)
            val aktivitas: TextView = view.findViewById(R.id.tvAktivitasPetugas)
            val edit: Button = view.findViewById(R.id.btnEditPetugas)
            val toggle: Button = view.findViewById(R.id.btnTogglePetugas)
            val log: Button = view.findViewById(R.id.btnAktivitasPetugas)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): PetugasViewHolder =
            PetugasViewHolder(layoutInflater.inflate(R.layout.item_petugas, parent, false))

        override fun onBindViewHolder(holder: PetugasViewHolder, position: Int) {
            val petugas = items[position]
            holder.avatar.text = petugas.inisial
            holder.nama.text = petugas.nama
            holder.status.text = if (petugas.aktif) "Aktif" else "Nonaktif"
            holder.status.setBackgroundResource(
                if (petugas.aktif) R.drawable.bg_pill_lime else R.drawable.bg_pill_error
            )
            holder.id.text = petugas.id
            holder.email.text = petugas.email
            holder.jabatan.text = petugas.jabatan
            holder.tanggal.text = petugas.tanggal
            holder.aktivitas.text = "â—·  Aktivitas terakhir: ${petugas.aktivitas}"
            holder.toggle.text = if (petugas.aktif) "â—‰ Nonaktifkan" else "â—‰ Aktifkan"
            holder.edit.setOnClickListener { editPetugas(petugas) }
            holder.toggle.setOnClickListener { toggleStatus(petugas) }
            holder.log.setOnClickListener {
                AdminUi.toast(this@PetugasActivity, "Menampilkan log aktivitas ${petugas.id}")
            }
        }

        override fun getItemCount() = items.size
    }
}
