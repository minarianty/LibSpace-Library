package com.example.libspacelibrary.membership

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.user.UserDashboardActivity

class MembershipSubmittedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership_submitted)
        findViewById<TextView>(R.id.tvApplicationReference).text = UserSession.applicationReference(this)
        findViewById<Button>(R.id.btnSubmittedDashboard).setOnClickListener {
            startActivity(Intent(this, UserDashboardActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnSubmittedMembership).setOnClickListener {
            startActivity(Intent(this, MembershipActivity::class.java))
            finish()
        }
    }
}
