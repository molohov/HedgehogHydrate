package com.hedgehog.hydrate.data.auth

import android.accounts.Account
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val _signedInAccount = MutableStateFlow<GoogleSignInAccount?>(null)
    val signedInAccount: StateFlow<GoogleSignInAccount?> = _signedInAccount.asStateFlow()

    private val signInClient: GoogleSignInClient by lazy {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
        GoogleSignIn.getClient(context, options)
    }

    fun getSignInIntent(): Intent = signInClient.signInIntent

    suspend fun refreshSignedInAccount() {
        _signedInAccount.value = GoogleSignIn.getLastSignedInAccount(context)
    }

    fun handleSignInResult(data: Intent?) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        _signedInAccount.value = runCatching {
            task.getResult(com.google.android.gms.common.api.ApiException::class.java)
        }.getOrNull()
    }

    fun getSignedInAccount(): Account? {
        val account = _signedInAccount.value ?: GoogleSignIn.getLastSignedInAccount(context)
        return account?.account
    }

    fun displayName(): String? {
        return (_signedInAccount.value ?: GoogleSignIn.getLastSignedInAccount(context))?.displayName
    }

    fun email(): String? {
        return (_signedInAccount.value ?: GoogleSignIn.getLastSignedInAccount(context))?.email
    }

    suspend fun signOut() {
        signInClient.signOut().await()
        _signedInAccount.value = null
    }

    fun isSignedIn(): Boolean = getSignedInAccount() != null
}
