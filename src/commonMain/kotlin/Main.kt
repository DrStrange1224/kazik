import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.kazik.kazik.generated.resources.Res
import ru.kazik.kazik.generated.resources.allDrawableResources
import ru.kazik.kazik.generated.resources.test

@Composable
fun App(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    MaterialTheme {
        Column {
            Text("Balance: ${uiState.balance}$")
            Row {
                Slot(uiState.firstSlot)
                Slot(uiState.secondSlot)
                Slot(uiState.thirdSlot)
            }
            Button({ viewModel.roll() }){
                Text("ROLL")
            }
        }
    }
}

data class SlotData(
    val id : Int,
    val imageRes : DrawableResource,
)

data class MainUiState(
    val firstSlot : SlotData,
    val secondSlot : SlotData,
    val thirdSlot : SlotData,

    val balance : Int,
)

class MainViewModel(){
    private val _uiState = MutableStateFlow(MainUiState(
        SlotData(0, Res.drawable.test),
        SlotData(1, Res.drawable.test),
        SlotData(2, Res.drawable.test),
        100
    ))
    val uiState : StateFlow<MainUiState> = _uiState.asStateFlow()

    fun roll(){

    }
}

@Composable
fun Slot(
    slotData : SlotData
){
    Image(
        painterResource(slotData.imageRes),
        "Slot image"
    )
}

fun main(){
    val viewModel = MainViewModel()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            resizable = false,
//            transparent = true
        ) {
            App(viewModel)
        }
    }
}
