import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Button
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import java.util.Timer
import java.util.TimerTask
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.timer
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

@Composable
fun App(
    isDarkTheme: Boolean,
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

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
    val startBalance : Int = 100,

    val cooldownSeconds : Int = 10,
    var curCooldownSeconds : Int = 0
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

    var timer = Timer()

    fun roll(){
        _uiState.update{
            it.copy(
                firstSlot = slotRepo.getRandomSlot(),
                secondSlot = slotRepo.getRandomSlot(),
                thirdSlot = slotRepo.getRandomSlot(),
                balance = when(it.balance > 10){
                    true -> it.balance - 10
                    false -> {
                        it.curCooldownSeconds = it.cooldownSeconds
                        0
                    }
                }
            )
        }

        if (_uiState.value.curCooldownSeconds > 0){
            timer = Timer()
            timer.schedule(object : TimerTask(){
                override fun run() {
                    println("TIMER TICKED!")
                    _uiState.update { it.copy(curCooldownSeconds = it.curCooldownSeconds - 1) }
                    if (_uiState.value.curCooldownSeconds == 0){
                        _uiState.update { it.copy(balance = it.startBalance) }
                        timer.cancel()
                    }
                }
            }, 0, 1000)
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
                true,
                viewModel
            )
        }
    }
}
