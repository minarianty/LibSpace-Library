package com.example.libspacelibrary

import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.auth.LoginActivity
import com.example.libspacelibrary.borrowing.BorrowingActivity
import com.example.libspacelibrary.catalog.CatalogActivity
import com.example.libspacelibrary.notification.NotificationsActivity
import com.example.libspacelibrary.profile.ProfileActivity
import com.example.libspacelibrary.user.UserDashboardActivity

object UserNavigation {
    private fun open(activity: Activity, target: Class<out Activity>) {
        if (activity.javaClass != target) activity.startActivity(Intent(activity, target))
    }

    fun bindBottom(activity: AppCompatActivity, active: String = "") {
        activity.findViewById<View>(R.id.navHome)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) UserDashboardActivity::class.java else landing_page::class.java)
        }
        activity.findViewById<View>(R.id.navCatalog)?.setOnClickListener {
            open(activity, CatalogActivity::class.java)
        }
        activity.findViewById<View>(R.id.navBorrow)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) BorrowingActivity::class.java else LoginActivity::class.java)
        }
        activity.findViewById<View>(R.id.navNotifications)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) NotificationsActivity::class.java else LoginActivity::class.java)
        }
        activity.findViewById<View>(R.id.navProfile)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) ProfileActivity::class.java else LoginActivity::class.java)
        }
        val activeId = when (active) {
            "home" -> R.id.navHome
            "catalog" -> R.id.navCatalog
            "borrow" -> R.id.navBorrow
            "notifications" -> R.id.navNotifications
            "profile" -> R.id.navProfile
            else -> View.NO_ID
        }
        if (activeId != View.NO_ID) activity.findViewById<View>(activeId)?.alpha = 1f
    }

    fun bindHeader(activity: AppCompatActivity) {
        activity.findViewById<View>(R.id.btnHeaderNotifications)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) NotificationsActivity::class.java else LoginActivity::class.java)
        }
        activity.findViewById<View>(R.id.btnHeaderProfile)?.setOnClickListener {
            open(activity, if (UserSession.isLoggedIn(activity)) ProfileActivity::class.java else LoginActivity::class.java)
        }
    }
}
