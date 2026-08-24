package ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ui.viewModels.MainViewModel

@Composable
fun App(
    isDarkTheme: Boolean,
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    MaterialTheme(
        when(isDarkTheme){
            true -> darkColors(
                background = Color.DarkGray
            )
            false -> lightColors(
                background = Color.White
            )
        }
    ) {
        Column (
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            Text("Balance: ${uiState.balance}$")
            when{
                uiState.curCooldownSeconds > 0 -> {
                    Text("Your Balance is 0!!! LOSER")
                    Text("Cooldown: ${uiState.curCooldownSeconds}")
                }
                else -> {
                    Row {
                        Slot(uiState.firstSlot)
                        Slot(uiState.secondSlot)
                        Slot(uiState.thirdSlot)
                    }
                }
            }
            Button(
                onClick = {
                    viewModel.roll()
                },
                enabled = uiState.curCooldownSeconds == 0
            ){
                Text("ROLL")
            }
        }
    }
}