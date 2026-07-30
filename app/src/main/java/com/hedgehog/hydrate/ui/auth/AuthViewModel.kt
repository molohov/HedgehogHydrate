package com.hedgehog.hydrate.ui.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hedgehog.hydrate.data.auth.GoogleAuthManager
import com.hedgehog.hydrate.data.repository.WaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isSignedIn: Boolean = false,
    val displayName: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authManager: GoogleAuthManager,
    private val repository: WaterRepository,
) : ViewModel() {

    val uiState = authManager.signedInAccount.map { account ->
        AuthUiState(
            isSignedIn = account != null,
            displayName = account?.displayName,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuthUiState(),
    )

    init {
        viewModelScope.launch {
            authManager.refreshSignedInAccount()
        }
    }

    fun getSignInIntent(): Intent = authManager.getSignInIntent()

    fun handleSignInResult(data: Intent?) {
        authManager.handleSignInResult(data)
        viewModelScope.launch {
            authManager.refreshSignedInAccount()
            repository.syncFromDrive()
        }
    }
}
