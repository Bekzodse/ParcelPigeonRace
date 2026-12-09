package com.parcelpigeon.race

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.parcelpigeon.race.ui.ParcelPigeonScreen
import com.parcelpigeon.race.ui.ParcelPigeonViewModel
import com.parcelpigeon.race.ui.theme.ParcelPigeonRaceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParcelPigeonRaceTheme {
                val raceViewModel: ParcelPigeonViewModel = viewModel(
                    factory = ParcelPigeonViewModel.factory()
                )
                val uiState by raceViewModel.uiState.collectAsStateWithLifecycle()
                ParcelPigeonScreen(
                    uiState = uiState,
                    onStartClick = raceViewModel::startRace
                )
            }
        }
    }
}
