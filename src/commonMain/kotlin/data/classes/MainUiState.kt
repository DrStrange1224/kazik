package data.classes

data class MainUiState(
    var firstSlot : SlotData,
    var secondSlot : SlotData,
    var thirdSlot : SlotData,

    var balance : Int = 0,
    val startBalance : Int = 100,
    val rollCost : Int = 10,

    val cooldownSeconds : Int = 10,
    var curCooldownSeconds : Int = 0
)

