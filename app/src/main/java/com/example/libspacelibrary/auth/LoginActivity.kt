package com.example.libspacelibrary.auth

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.libspacelibrary.R
import com.example.libspacelibrary.UserSession
import com.example.libspacelibrary.user.UserDashboardActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (UserSession.isLoggedIn(this)) {
            startActivity(Intent(this, UserDashboardActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnToggle = findViewById<TextView>(R.id.btnTogglePassword)

        etEmail.setText(UserSession.rememberedEmail(this))
        cbRemember.isChecked = UserSession.rememberedEmail(this).isNotBlank()

        var passwordVisible = false
        btnToggle.setOnClickListener {
            passwordVisible = !passwordVisible
            etPassword.transformationMethod = if (passwordVisible)
                HideReturnsTransformationMethod.getInstance()
            else PasswordTransformationMethod.getInstance()
            btnToggle.text = if (passwordVisible) "Sembunyi" else "Lihat"
            etPassword.setSelection(etPassword.text?.length ?: 0)
        }

        findViewById<TextView>(R.id.btnForgotPassword).setOnClickListener {
            showResetPasswordDialog(etEmail.text.toString().trim())
        }

        findViewById<TextView>(R.id.btnGoRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Masukkan alamat email yang valid"
                etEmail.requestFocus()
                return@setOnClickListener
            }
            if (password.isBlank()) {
                etPassword.error = "Kata sandi wajib diisi"
                etPassword.requestFocus()
                return@setOnClickListener
            }
            if (UserSession.login(this, email, password)) {
                UserSession.rememberEmail(this, email, cbRemember.isChecked)
                Toast.makeText(this, "Berhasil masuk ke LibSpace", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, UserDashboardActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            } else {
                Toast.makeText(this, "Email atau kata sandi salah. Periksa kembali atau daftar akun baru.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showResetPasswordDialog(prefilledEmail: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 12, 48, 0)
        }
        val emailInput = EditText(this).apply {
            hint = "Email akun terdaftar"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setText(prefilledEmail)
        }
        val passwordInput = EditText(this).apply {
            hint = "Kata sandi baru (minimal 8 karakter)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        box.addView(emailInput, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        box.addView(passwordInput, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        AlertDialog.Builder(this)
            .setTitle("Atur Ulang Kata Sandi")
            .setMessage("Reset ini hanya berlaku untuk akun lokal pada perangkat ini.")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val email = emailInput.text.toString().trim()
                        val password = passwordInput.text.toString()
                        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            emailInput.error = "Email tidak valid"
                            return@setOnClickListener
                        }
                        if (password.length < 8) {
                            passwordInput.error = "Minimal 8 karakter"
                            return@setOnClickListener
                        }
                        if (UserSession.resetPassword(this, email, password)) {
                            Toast.makeText(this, "Kata sandi berhasil diubah. Silakan masuk kembali.", Toast.LENGTH_LONG).show()
                            dialog.dismiss()
                        } else {
                            emailInput.error = "Email tidak ditemukan pada perangkat ini"
                        }
                    }
                }
                dialog.show()
            }
    }
}
