package com.example.libspacelibrary.notification

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.LocalLibraryStore
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserNavigation
import com.google.android.material.card.MaterialCardView

class NotificationsActivity : AppCompatActivity() {
    private lateinit var container: LinearLayout
    private var selectedFilter = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)
        container = findViewById(R.id.notificationContainer)
        findViewById<Button>(R.id.btnFilterAll).setOnClickListener { selectedFilter = "Semua"; render() }
        findViewById<Button>(R.id.btnFilterUnread).setOnClickListener { selectedFilter = "Belum Dibaca"; render() }
        findViewById<Button>(R.id.btnFilterRead).setOnClickListener { selectedFilter = "Dibaca"; render() }
        findViewById<Button>(R.id.btnMarkAllRead).setOnClickListener {
            LocalLibraryStore.markAllNotificationsRead(this)
            render()
        }
        findViewById<Button>(R.id.btnNotificationsBack).setOnClickListener { finish() }
        UserNavigation.bindHeader(this)
        UserNavigation.bindBottom(this, "notifications")
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::container.isInitialized) render()
    }

    private fun render() {
        container.removeAllViews()
        val visible = LocalLibraryStore.getNotifications(this).filter {
            when (selectedFilter) {
                "Belum Dibaca" -> !it.read
                "Dibaca" -> it.read
                else -> true
            }
        }
        if (visible.isEmpty()) {
            container.addView(TextView(this).apply {
                text = when (selectedFilter) {
                    "Belum Dibaca" -> "Tidak ada notifikasi yang belum dibaca."
                    "Dibaca" -> "Belum ada notifikasi yang dibaca."
                    else -> "Belum ada notifikasi. Informasi akun dan transaksi akan muncul di sini."
                }
                textSize = 12f
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                gravity = Gravity.CENTER
                setPadding(24, 36, 24, 36)
            })
            return
        }

        visible.forEach { notice ->
            val card = MaterialCardView(this).apply {
                radius = 18f
                cardElevation = 1f
                strokeWidth = 1
                strokeColor = android.graphics.Color.parseColor("#E2E8F0")
                setCardBackgroundColor(
                    if (notice.read) android.graphics.Color.WHITE
                    else android.graphics.Color.parseColor("#F0F3FF")
                )
                setContentPadding(16, 14, 16, 14)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
            }
            val textBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            textBox.addView(TextView(this).apply {
                text = notice.title
                textSize = 14f
                setTextColor(android.graphics.Color.parseColor("#1E293B"))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            textBox.addView(TextView(this).apply {
                text = notice.body
                textSize = 12f
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                setPadding(0, 6, 0, 6)
            })
            textBox.addView(TextView(this).apply {
                val readText = if (notice.read) "Dibaca" else "Belum dibaca"
                text = "${notice.category} • ${LocalLibraryStore.formatDate(notice.createdAt)} • $readText"
                textSize = 10f
                setTextColor(android.graphics.Color.parseColor("#3D568F"))
            })
            card.addView(textBox)
            card.setOnClickListener {
                LocalLibraryStore.markNotificationRead(this, notice.id)
                render()
            }
            container.addView(card)
        }
    }
}
