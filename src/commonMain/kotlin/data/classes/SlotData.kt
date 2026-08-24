package data.classes

import org.jetbrains.compose.resources.DrawableResource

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