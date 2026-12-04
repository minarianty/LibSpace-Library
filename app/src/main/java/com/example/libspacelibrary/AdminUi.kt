package com.example.libspacelibrary

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Komponen navigasi & umum yang dipakai bersama seluruh halaman Admin.
 * Mengikuti header, bottom navigation, dan sub-navigasi pada desain referensi.
 */
object AdminUi {

    fun toast(activity: Activity, message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }

    private fun styleChip(activity: Activity, view: TextView, active: Boolean) {
        view.setBackgroundResource(
            if (active) R.drawable.bg_pill_primary else R.drawable.bg_pill_neutral
        )
        view.setTextColor(
            ContextCompat.getColor(
                activity,
                if (active) R.color.white else R.color.on_surface_variant
            )
        )
        view.setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
    }

    fun setActiveChip(activity: Activity, chips: List<Int>, activeId: Int) {
        chips.forEach { id ->
            styleChip(activity, activity.findViewById(id), id == activeId)
        }
    }

    private fun navigate(activity: Activity, target: Class<out Activity>) {
        val intent = Intent(activity, target)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(intent)
        activity.finish()
    }

    fun setup(activity: AppCompatActivity, title: String, activeTab: String) {
        activity.findViewById<TextView>(R.id.tvHeaderTitle).text = title

        activity.findViewById<View>(R.id.btnNotifikasi).setOnClickListener {
            toast(activity, "Tidak ada notifikasi baru")
        }
        activity.findViewById<View>(R.id.btnProfil).setOnClickListener {
            toast(activity, "Profil Admin: Dr. Hendra Wijaya, M.Kom.")
        }

        data class Tab(
            val key: String,
            val itemId: Int,
            val iconId: Int,
            val labelId: Int,
            val target: Class<out Activity>
        )

        val tabs = listOf(
            Tab("dashboard", R.id.navDashboard, R.id.navDashboardIcon, R.id.navDashboardLabel,
                DashboardAdminActivity::class.java),
            Tab("koleksi", R.id.navKoleksi, R.id.navKoleksiIcon, R.id.navKoleksiLabel,
                BukuFisikActivity::class.java),
            Tab("pengguna", R.id.navPengguna, R.id.navPenggunaIcon, R.id.navPenggunaLabel,
                PenggunaActivity::class.java),
            Tab("laporan", R.id.navLaporan, R.id.navLaporanIcon, R.id.navLaporanLabel,
                LaporanAdminActivity::class.java),
            Tab("pengaturan", R.id.navPengaturan, R.id.navPengaturanIcon, R.id.navPengaturanLabel,
                PengaturanActivity::class.java)
        )

        tabs.forEach { tab ->
            val itemView = activity.findViewById<View>(tab.itemId)
            val iconView = activity.findViewById<TextView>(tab.iconId)
            val labelView = activity.findViewById<TextView>(tab.labelId)
            val active = tab.key == activeTab

            val color = ContextCompat.getColor(
                activity,
                if (active) R.color.primary else R.color.muted
            )
            iconView.setTextColor(color)
            labelView.setTextColor(color)
            labelView.setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)

            itemView.setOnClickListener {
                if (!active) navigate(activity, tab.target)
            }
        }
    }

    fun setupKoleksiSubnav(activity: AppCompatActivity, active: String) {
        val items = listOf(
            Triple(R.id.subnavBukuFisik, "buku", BukuFisikActivity::class.java),
            Triple(R.id.subnavKategori, "kategori", KategoriActivity::class.java),
            Triple(R.id.subnavEbook, "ebook", EbookActivity::class.java)
        )
        items.forEach { (id, key, target) ->
            val view = activity.findViewById<TextView>(id)
            styleChip(activity, view, key == active)
            view.setOnClickListener {
                if (key != active) navigate(activity, target)
            }
        }
    }

    fun setupPenggunaSubnav(activity: AppCompatActivity, active: String) {
        val items = listOf(
            Triple(R.id.subnavPenggunaMember, "pengguna", PenggunaActivity::class.java),
            Triple(R.id.subnavPetugas, "petugas", PetugasActivity::class.java),
            Triple(R.id.subnavBlacklist, "blacklist", BlacklistActivity::class.java)
        )
        items.forEach { (id, key, target) ->
            val view = activity.findViewById<TextView>(id)
            styleChip(activity, view, key == active)
            view.setOnClickListener {
                if (key != active) navigate(activity, target)
            }
        }
    }
}
