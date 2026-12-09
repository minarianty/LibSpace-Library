package com.example.libspacelibrary.membership

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.LocalLibraryStore

class MembershipReviewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership_review)

        findViewById<TextView>(R.id.tvReviewName).text = UserSession.applicationValue(this, "name")
        findViewById<TextView>(R.id.tvReviewEmail).text = UserSession.applicationValue(this, "email")
        findViewById<TextView>(R.id.tvReviewPhone).text = UserSession.applicationValue(this, "phone")
        findViewById<TextView>(R.id.tvReviewAddress).text = UserSession.applicationValue(this, "address")
        findViewById<TextView>(R.id.tvReviewIdentityType).text = UserSession.applicationValue(this, "identity_type")
        findViewById<TextView>(R.id.tvReviewIdentityNumber).text = UserSession.applicationValue(this, "identity_number")

        findViewById<Button>(R.id.btnReviewEdit).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnReviewSubmit).setOnClickListener {
            if (!findViewById<CheckBox>(R.id.cbReviewAgreement).isChecked) {
                Toast.makeText(this, "Centang pernyataan kebenaran data.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            UserSession.setMembershipStatus(this, "PENDING")
            UserSession.applicationReference(this)
            LocalLibraryStore.addNotification(
                this,
                "Pengajuan Keanggotaan Dikirim",
                "Pengajuan Member Anda sudah tercatat dan menunggu verifikasi Petugas.",
                "Keanggotaan"
            )
            startActivity(Intent(this, MembershipSubmittedActivity::class.java))
            finish()
        }
    }
}
