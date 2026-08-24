package ui.viewModels

import data.classes.MainUiState
import data.repositories.SlotDataLocalRepository
import data.repositories.UserDataLocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Timer
import java.util.TimerTask

class MainViewModel(
    val slotRepo : SlotDataLocalRepository,
    userRepo : UserDataLocalRepository
){
    private val _uiState = MutableStateFlow(
        MainUiState(
            slotRepo.getRandomSlot(),
            slotRepo.getRandomSlot(),
            slotRepo.getRandomSlot(),
            userRepo.getBalance()
        )
    )
    val uiState : StateFlow<MainUiState> = _uiState.asStateFlow()

    var timer = Timer()

    fun roll(){
        _uiState.update{
            it.copy(
                firstSlot = slotRepo.getRandomSlot(),
                secondSlot = slotRepo.getRandomSlot(),
                thirdSlot = slotRepo.getRandomSlot(),
                balance = when(it.balance > it.rollCost){
                    true -> it.balance - it.rollCost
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