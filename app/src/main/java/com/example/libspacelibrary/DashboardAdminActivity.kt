package com.example.libspacelibrary

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DashboardAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_admin)

        AdminUi.setup(this, "Dashboard", "dashboard")

        findViewById<Button>(R.id.btnTambahBuku).setOnClickListener {
            open(BukuFisikActivity::class.java, "focus_form")
        }
        findViewById<Button>(R.id.btnTambahEbook).setOnClickListener {
            open(EbookActivity::class.java, "focus_form")
        }
        findViewById<Button>(R.id.btnKelolaPengguna).setOnClickListener {
            open(PenggunaActivity::class.java)
        }
        findViewById<Button>(R.id.btnKelolaPetugas).setOnClickListener {
            open(PetugasActivity::class.java)
        }
        findViewById<Button>(R.id.btnLihatLaporan).setOnClickListener {
            open(LaporanAdminActivity::class.java)
        }

        findViewById<Button>(R.id.btnTinjauAulia).setOnClickListener {
            AdminUi.toast(this, "Detail pengajuan Aulia dibuka")
            open(PenggunaActivity::class.java)
        }
        findViewById<Button>(R.id.btnTinjauBagus).setOnClickListener {
            AdminUi.toast(this, "Detail pengajuan Bagus dibuka")
            open(PenggunaActivity::class.java)
        }
        findViewById<View>(R.id.btnSemuaTransaksi).setOnClickListener {
            open(LaporanAdminActivity::class.java)
        }
    }

    private fun open(target: Class<out Activity>, extra: String? = null) {
        val intent = Intent(this, target)
        if (extra != null) intent.putExtra(extra, true)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}
