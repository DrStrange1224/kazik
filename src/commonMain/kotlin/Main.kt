import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import data.repositories.SlotDataLocalRepository
import data.repositories.UserDataLocalRepository
import ui.composables.App
import ui.viewModels.MainViewModel

@OptIn(ExperimentalComposeUiApi::class)
fun main(){
    val viewModel = MainViewModel(
        SlotDataLocalRepository(),
        UserDataLocalRepository()
    )

    application {
        Window(
            onCloseRequest = ::exitApplication,
            resizable = false,
            state = WindowState(
                size = DpSize(300.dp, 260.dp)
            ),
        ) {
            App(
                false,
                viewModel
            )
        }
    }
}
