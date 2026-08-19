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
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.kazik.kazik.generated.resources.Res
import ru.kazik.kazik.generated.resources.allDrawableResources
import ru.kazik.kazik.generated.resources.slot_icon1
import ru.kazik.kazik.generated.resources.slot_icon2
import ru.kazik.kazik.generated.resources.slot_icon3
import ru.kazik.kazik.generated.resources.slot_icon4
import ru.kazik.kazik.generated.resources.slot_icon5
import ru.kazik.kazik.generated.resources.test
import kotlin.random.Random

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
){
    override fun equals(other: Any?): Boolean {
        return other is SlotData && other.id == this.id
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + imageRes.hashCode()
        return result
    }
}

class SlotDataLocalRepository{
    val slotsList = arrayOf(
        SlotData(0, Res.drawable.slot_icon1),
        SlotData(1, Res.drawable.slot_icon2),
        SlotData(2, Res.drawable.slot_icon3),
        SlotData(3, Res.drawable.slot_icon4),
        SlotData(4, Res.drawable.slot_icon5),
    )

    fun getRandomSlot() : SlotData{
        return slotsList[Random.nextInt(slotsList.size)]
    }
}

class UserDataLocalRepository{
    fun getBalance() : Int{
        return 100
    }
}

data class MainUiState(
    var firstSlot : SlotData,
    var secondSlot : SlotData,
    var thirdSlot : SlotData,

    var balance : Int = 0,

    var isRolled : Boolean = false
)

class MainViewModel(
    val slotRepo : SlotDataLocalRepository,
    val userRepo : UserDataLocalRepository
){
    private val _uiState = MutableStateFlow(MainUiState(
        slotRepo.getRandomSlot(),
        slotRepo.getRandomSlot(),
        slotRepo.getRandomSlot(),
        userRepo.getBalance()
    ))
    val uiState : StateFlow<MainUiState> = _uiState.asStateFlow()

    fun roll(){
        _uiState.update{
            it.copy(
                firstSlot = slotRepo.getRandomSlot(),
                secondSlot = slotRepo.getRandomSlot(),
                thirdSlot = slotRepo.getRandomSlot(),
                balance = it.balance - 10
            )
        }

        if (_uiState.value.firstSlot == _uiState.value.secondSlot && _uiState.value.secondSlot == _uiState.value.thirdSlot){
            _uiState.update {
                it.copy(
                    balance = it.balance + 100
                )
            }
        }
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
    val viewModel = MainViewModel(
        SlotDataLocalRepository(),
        UserDataLocalRepository()
    )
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
