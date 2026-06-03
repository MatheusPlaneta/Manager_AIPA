import android.health.connect.datatypes.units.Length

data class ApduPacket(
    val length: Int,
    val slot: Int,
    val payload: String
)