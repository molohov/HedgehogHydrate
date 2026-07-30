package com.hedgehog.hydrate.ui.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hedgehog.hydrate.domain.MascotMood
import com.hedgehog.hydrate.ui.components.HedgehogMascot
import com.hedgehog.hydrate.ui.components.ParchmentBackground
import com.hedgehog.hydrate.ui.theme.MossGreen
import com.hedgehog.hydrate.ui.theme.WarmPeach
import com.hedgehog.hydrate.ui.theme.WoodlandTextMuted

@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        viewModel.handleSignInResult(result.data)
    }

    androidx.compose.runtime.LaunchedEffect(uiState.isSignedIn) {
        if (uiState.isSignedIn) onSignedIn()
    }

    ParchmentBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            HedgehogMascot(mood = MascotMood.Idle, modifier = Modifier.size(180.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Hedgehog Hydrate",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = MossGreen,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Hi! I'm Hazel. Sign in with Google so your sips follow you across devices.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = WoodlandTextMuted,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { signInLauncher.launch(viewModel.getSignInIntent()) },
                colors = ButtonDefaults.buttonColors(containerColor = WarmPeach),
            ) {
                Text("Sign in with Google", color = MossGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}
