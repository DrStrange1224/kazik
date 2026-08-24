package data.repositories

import data.classes.SlotData
import ru.kazik.kazik.generated.resources.Res
import ru.kazik.kazik.generated.resources.slot_icon1
import ru.kazik.kazik.generated.resources.slot_icon2
import ru.kazik.kazik.generated.resources.slot_icon3
import ru.kazik.kazik.generated.resources.slot_icon4
import ru.kazik.kazik.generated.resources.slot_icon5
import kotlin.random.Random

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