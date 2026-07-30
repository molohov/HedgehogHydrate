package com.hedgehog.hydrate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.hedgehog.hydrate.data.repository.WaterRepository
import com.hedgehog.hydrate.navigation.HedgehogNavGraph
import com.hedgehog.hydrate.ui.theme.HedgehogHydrateTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var waterRepository: WaterRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            waterRepository.initialize()
        }
        enableEdgeToEdge()
        setContent {
            HedgehogHydrateTheme {
                val navController = rememberNavController()
                HedgehogNavGraph(navController = navController)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            waterRepository.syncFromDrive()
            waterRepository.flushPendingSync()
        }
    }
}
