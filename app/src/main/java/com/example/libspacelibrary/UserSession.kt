package com.example.libspacelibrary

import android.content.Context
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID
import java.util.Locale

/**
 * Akun lokal prototipe untuk menguji alur sebelum backend disambungkan.
 * Data akun hanya ada di perangkat ini dan bukan autentikasi produksi.
 */
object UserSession {
    private const val PREFS = "libspace_local_prototype"
    private const val KEY_ACCOUNTS = "local_accounts"
    private const val KEY_ACTIVE_EMAIL = "active_email"
    private const val KEY_LOGGED_IN = "logged_in"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun passwordHash(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun normalized(email: String) = email.trim().lowercase(Locale.ROOT)

    private fun readAccounts(context: Context): JSONObject {
        val p = prefs(context)
        val accounts = try {
            JSONObject(p.getString(KEY_ACCOUNTS, "{}") ?: "{}")
        } catch (_: Exception) {
            JSONObject()
        }

        // Migrasi akun prototipe versi sebelumnya agar data uji tidak hilang.
        val legacyEmail = p.getString("registered_email", null)
        if (accounts.length() == 0 && !legacyEmail.isNullOrBlank()) {
            val legacy = JSONObject().apply {
                put("name", p.getString("registered_name", "Pengguna LibSpace"))
                put("email", legacyEmail)
                put("phone", p.getString("registered_phone", ""))
                put("salt", p.getString("password_salt", ""))
                put("passwordHash", p.getString("password_hash", ""))
                put("membershipStatus", p.getString("membership_status", "NON_MEMBER"))
                put("unpaidFines", p.getBoolean("unpaid_fines", false))
            }
            accounts.put(normalized(legacyEmail), legacy)
            p.edit()
                .putString(KEY_ACCOUNTS, accounts.toString())
                .putString(KEY_ACTIVE_EMAIL, normalized(legacyEmail))
                .apply()
        }
        return accounts
    }

    private fun saveAccounts(context: Context, accounts: JSONObject) {
        prefs(context).edit().putString(KEY_ACCOUNTS, accounts.toString()).apply()
    }

    private fun currentAccount(context: Context, accounts: JSONObject = readAccounts(context)): JSONObject? {
        val email = prefs(context).getString(KEY_ACTIVE_EMAIL, "") ?: ""
        if (email.isBlank()) return null
        return accounts.optJSONObject(normalized(email))
    }

    private fun updateCurrent(context: Context, update: (JSONObject) -> Unit) {
        val accounts = readAccounts(context)
        val account = currentAccount(context, accounts) ?: return
        update(account)
        saveAccounts(context, accounts)
    }

    fun register(context: Context, name: String, email: String, phone: String, password: String): Boolean {
        val normalizedEmail = normalized(email)
        val accounts = readAccounts(context)
        if (accounts.has(normalizedEmail)) return false

        val salt = UUID.randomUUID().toString()
        val account = JSONObject().apply {
            put("name", name.trim())
            put("email", email.trim())
            put("phone", phone.trim())
            put("salt", salt)
            put("passwordHash", passwordHash(password, salt))
            put("membershipStatus", "NON_MEMBER")
            put("unpaidFines", false)
        }
        accounts.put(normalizedEmail, account)
        saveAccounts(context, accounts)
        prefs(context).edit()
            .putString(KEY_ACTIVE_EMAIL, normalizedEmail)
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
        return true
    }

    fun login(context: Context, email: String, password: String): Boolean {
        val normalizedEmail = normalized(email)
        val account = readAccounts(context).optJSONObject(normalizedEmail) ?: return false
        val salt = account.optString("salt")
        val savedHash = account.optString("passwordHash")
        val valid = savedHash.isNotBlank() && savedHash == passwordHash(password, salt)
        if (valid) {
            prefs(context).edit()
                .putString(KEY_ACTIVE_EMAIL, normalizedEmail)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply()
        }
        return valid
    }

    fun isLoggedIn(context: Context) =
        prefs(context).getBoolean(KEY_LOGGED_IN, false)

    fun logout(context: Context) {
        prefs(context).edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    fun rememberEmail(context: Context, email: String, remember: Boolean) {
        prefs(context).edit()
            .putString("remembered_email", if (remember) email.trim() else "")
            .apply()
    }

    fun rememberedEmail(context: Context): String =
        prefs(context).getString("remembered_email", "") ?: ""

    fun resetPassword(context: Context, email: String, newPassword: String): Boolean {
        val accounts = readAccounts(context)
        val account = accounts.optJSONObject(normalized(email)) ?: return false
        val salt = UUID.randomUUID().toString()
        account.put("salt", salt)
        account.put("passwordHash", passwordHash(newPassword, salt))
        saveAccounts(context, accounts)
        prefs(context).edit().putBoolean(KEY_LOGGED_IN, false).apply()
        return true
    }

    fun name(context: Context): String =
        currentAccount(context)?.optString("name", "Pengguna LibSpace") ?: "Pengguna LibSpace"

    fun email(context: Context): String =
        prefs(context).getString(KEY_ACTIVE_EMAIL, "") ?: ""

    fun phone(context: Context): String =
        currentAccount(context)?.optString("phone", "") ?: ""

    fun updateProfile(context: Context, name: String, phone: String) {
        updateCurrent(context) {
            it.put("name", name.trim())
            it.put("phone", phone.trim())
        }
    }

    fun membershipStatus(context: Context): String =
        currentAccount(context)?.optString("membershipStatus", "NON_MEMBER") ?: "NON_MEMBER"

    fun setMembershipStatus(context: Context, status: String) {
        updateCurrent(context) { it.put("membershipStatus", status) }
    }

    fun saveApplication(
        context: Context,
        name: String,
        email: String,
        phone: String,
        address: String,
        identityType: String,
        identityNumber: String
    ) {
        updateCurrent(context) { account ->
            val application = JSONObject().apply {
                put("name", name)
                put("email", email)
                put("phone", phone)
                put("address", address)
                put("identity_type", identityType)
                put("identity_number", identityNumber)
            }
            account.put("application", application)
            account.remove("applicationReference")
        }
    }

    fun applicationValue(context: Context, key: String): String =
        currentAccount(context)?.optJSONObject("application")?.optString(key, "") ?: ""

    fun applicationReference(context: Context): String {
        val account = currentAccount(context) ?: return "REG-LOCAL"
        var reference = account.optString("applicationReference", "")
        if (reference.isBlank()) {
            reference = "REG-${System.currentTimeMillis().toString().takeLast(7)}"
            account.put("applicationReference", reference)
            val accounts = readAccounts(context)
            accounts.put(normalized(email(context)), account)
            saveAccounts(context, accounts)
        }
        return reference
    }

    fun hasUnpaidFines(context: Context): Boolean =
        currentAccount(context)?.optBoolean("unpaidFines", false) ?: false

    fun setUnpaidFines(context: Context, unpaid: Boolean) {
        updateCurrent(context) { it.put("unpaidFines", unpaid) }
    }
}
