package com.example.libspacelibrary.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.borrowing.BorrowHistoryActivity
import com.example.libspacelibrary.fines.FinesActivity
import com.example.libspacelibrary.landing_page
import com.example.libspacelibrary.membership.MembershipActivity

class ProfileActivity : AppCompatActivity() {
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        tvName = findViewById(R.id.tvProfileName)
        tvEmail = findViewById(R.id.tvProfileEmail)
        tvPhone = findViewById(R.id.tvProfilePhone)
        tvStatus = findViewById(R.id.tvProfileStatus)

        findViewById<Button>(R.id.btnEditProfile).setOnClickListener { showEditDialog() }
        findViewById<Button>(R.id.btnProfileMembership).setOnClickListener {
            startActivity(Intent(this, MembershipActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfileFavorites).setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfileHistory).setOnClickListener {
            startActivity(Intent(this, BorrowHistoryActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfileFines).setOnClickListener {
            startActivity(Intent(this, FinesActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfileLogout).setOnClickListener { confirmLogout() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "profile")
        renderProfile()
    }

    override fun onResume() {
        super.onResume()
        if (::tvName.isInitialized) renderProfile()
    }

    private fun renderProfile() {
        tvName.text = UserSession.name(this)
        tvEmail.text = UserSession.email(this)
        tvPhone.text = UserSession.phone(this).ifBlank { "Nomor telepon belum diisi" }
        tvStatus.text = when (UserSession.membershipStatus(this)) {
            "ACTIVE" -> "Member Aktif"
            "PENDING" -> "Menunggu Verifikasi"
            "EXPIRED" -> "Member Expired"
            else -> "Non-Member"
        }
    }

    private fun showEditDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }
        val nameInput = EditText(this).apply {
            hint = "Nama lengkap"
            setText(UserSession.name(this@ProfileActivity))
        }
        val phoneInput = EditText(this).apply {
            hint = "Nomor telepon"
            setText(UserSession.phone(this@ProfileActivity))
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        box.addView(nameInput)
        box.addView(phoneInput)
        AlertDialog.Builder(this)
            .setTitle("Edit Informasi Pribadi")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val name = nameInput.text.toString().trim()
                val phone = phoneInput.text.toString().trim()
                if (name.length >= 3) {
                    UserSession.updateProfile(this, name, phone)
                    renderProfile()
                    Toast.makeText(this, "Profil diperbarui pada perangkat ini.", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this, "Nama minimal 3 karakter.", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari akun?")
            .setMessage("Anda akan kembali ke halaman utama LibSpace.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->
                UserSession.logout(this)
                startActivity(Intent(this, landing_page::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            }.show()
    }
}
