package com.example.libspacelibrary.fines

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.UserSession
import java.text.NumberFormat
import java.util.Locale

class FinesActivity : AppCompatActivity() {
    private lateinit var tvAmount: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnPay: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fines)
        tvAmount = findViewById(R.id.tvFineAmount)
        tvStatus = findViewById(R.id.tvFineStatus)
        btnPay = findViewById(R.id.btnPayFine)

        btnPay.setOnClickListener {
            if (!UserSession.hasUnpaidFines(this)) {
                Toast.makeText(this, "Tidak ada denda yang perlu dibayar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Pelunasan Lokal")
                .setMessage("Tandai tagihan pada prototipe perangkat ini sebagai lunas? Ini bukan pembayaran uang sungguhan.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tandai Lunas") { _, _ ->
                    LocalLibraryStore.clearFine(this)
                    renderFineStatus()
                    Toast.makeText(this, "Status denda lokal telah diperbarui menjadi lunas.", Toast.LENGTH_LONG).show()
                }.show()
        }
        findViewById<Button>(R.id.btnFinesBack).setOnClickListener { finish() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "profile")
        renderFineStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::tvAmount.isInitialized) renderFineStatus()
    }

    private fun renderFineStatus() {
        val unpaid = UserSession.hasUnpaidFines(this)
        val amount = LocalLibraryStore.fineAmount(this)
        tvAmount.text = if (amount > 0L) {
            NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amount)
        } else if (unpaid) {
            "Menunggu nominal dari Petugas"
        } else {
            "Rp 0"
        }
        tvStatus.text = if (unpaid) "Belum lunas • Akses peminjaman baru diblokir" else "Tidak ada denda aktif"
        btnPay.isEnabled = unpaid
        btnPay.alpha = if (unpaid) 1f else 0.5f
        btnPay.text = if (unpaid) "Tandai Lunas (Simulasi Lokal)" else "Tidak Ada Tagihan"
    }
}
