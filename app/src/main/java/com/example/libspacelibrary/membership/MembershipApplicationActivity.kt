package com.example.libspacelibrary.membership

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserSession

class MembershipApplicationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership_application)

        val name = findViewById<EditText>(R.id.etApplicationName)
        val email = findViewById<EditText>(R.id.etApplicationEmail)
        val phone = findViewById<EditText>(R.id.etApplicationPhone)
        val address = findViewById<EditText>(R.id.etApplicationAddress)
        val identityNumber = findViewById<EditText>(R.id.etIdentityNumber)
        val identityType = findViewById<RadioGroup>(R.id.rgIdentityType)
        val terms = findViewById<CheckBox>(R.id.cbApplicationTerms)

        name.setText(UserSession.name(this))
        email.setText(UserSession.email(this))
        phone.setText(UserSession.phone(this))

        findViewById<Button>(R.id.btnApplicationBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnApplicationNext).setOnClickListener {
            val fullName = name.text.toString().trim()
            val emailText = email.text.toString().trim()
            val phoneText = phone.text.toString().trim()
            val addressText = address.text.toString().trim()
            val identityText = identityNumber.text.toString().trim()

            if (fullName.isBlank()) { name.error = "Nama lengkap wajib diisi"; return@setOnClickListener }
            if (emailText.isBlank()) { email.error = "Email wajib diisi"; return@setOnClickListener }
            if (phoneText.filter { it.isDigit() }.length < 9) { phone.error = "Nomor telepon belum valid"; return@setOnClickListener }
            if (addressText.isBlank()) { address.error = "Alamat wajib diisi"; return@setOnClickListener }
            if (identityText.isBlank()) { identityNumber.error = "Nomor identitas wajib diisi"; return@setOnClickListener }
            if (identityType.checkedRadioButtonId == -1) {
                Toast.makeText(this, "Pilih jenis kartu identitas.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!terms.isChecked) {
                Toast.makeText(this, "Setujui ketentuan keanggotaan terlebih dahulu.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val type = when (identityType.checkedRadioButtonId) {
                R.id.rbKtm -> "KTM"
                R.id.rbKtp -> "KTP"
                else -> "Pelajar"
            }
            UserSession.saveApplication(this, fullName, emailText, phoneText, addressText, type, identityText)
            startActivity(Intent(this, MembershipReviewActivity::class.java))
        }
    }
}
