package com.prismcrew.prismPortal.core.service

import android.accounts.AbstractAccountAuthenticator
import android.accounts.Account
import android.accounts.AccountAuthenticatorResponse
import android.accounts.AccountManager
import android.app.Service
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.IBinder

class PrismAccountService : Service() {
    private lateinit var authenticator: PrismAuthenticator

    override fun onCreate() {
        authenticator = PrismAuthenticator(this)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return authenticator.iBinder
    }

    class PrismAuthenticator(private val context: Context) : AbstractAccountAuthenticator(context) {
        override fun editProperties(response: AccountAuthenticatorResponse?, accountType: String?): Bundle? = null

        override fun addAccount(
            response: AccountAuthenticatorResponse?,
            accountType: String?,
            authTokenType: String?,
            requiredFeatures: Array<out String>?,
            options: Bundle?
        ): Bundle {
            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            return Bundle().apply {
                putParcelable(AccountManager.KEY_INTENT, intent)
            }
        }

        override fun confirmCredentials(response: AccountAuthenticatorResponse?, account: Account?, options: Bundle?): Bundle? = null
        override fun getAuthToken(response: AccountAuthenticatorResponse?, account: Account?, authTokenType: String?, options: Bundle?): Bundle? = null
        override fun getAuthTokenLabel(authTokenType: String?): String? = null
        override fun updateCredentials(response: AccountAuthenticatorResponse?, account: Account?, authTokenType: String?, options: Bundle?): Bundle? = null
        override fun hasFeatures(response: AccountAuthenticatorResponse?, account: Account?, features: Array<out String>?): Bundle? = null
    }
}

object SystemAccountHelper {
    private const val ACCOUNT_TYPE = "com.prismcrew.prismPortal"
    private const val AUTHORITY = "com.prismcrew.prismPortal.provider"

    fun addSystemAccount(context: Context, username: String) {
        try {
            val am = AccountManager.get(context)
            val existing = am.getAccountsByType(ACCOUNT_TYPE)
            for (acc in existing) {
                am.removeAccountExplicitly(acc)
            }
            val account = Account("@$username", ACCOUNT_TYPE)
            if (am.addAccountExplicitly(account, null, null)) {
                // Android Ayarlar -> Hesaplar listesinde kesin görünmesi için senkronizasyonu aktif et
                ContentResolver.setIsSyncable(account, AUTHORITY, 1)
                ContentResolver.setSyncAutomatically(account, AUTHORITY, true)
            }
        } catch (_: Exception) {}
    }

    fun removeSystemAccount(context: Context) {
        try {
            val am = AccountManager.get(context)
            val existing = am.getAccountsByType(ACCOUNT_TYPE)
            for (acc in existing) {
                am.removeAccountExplicitly(acc)
            }
        } catch (_: Exception) {}
    }
}
