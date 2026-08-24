package ui.composables

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import data.classes.SlotData
import org.jetbrains.compose.resources.painterResource

@Composable
fun Slot(
    slotData : SlotData
){
    Image(
        painterResource(slotData.imageRes),
        "Slot image"
    )
}