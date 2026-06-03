object ApduParser {

    fun parseApdu(hex: String): ApduPacket {

        val cleanHex = hex.replace(" ", "")

        val data = hexStringToByteArray(cleanHex)

        val lenLow = data[0].toInt() and 0xFF
        val second = data[1].toInt() and 0xFF

        val slot = (second shr 4) and 0x03
        val lenHigh = second and 0x03

        val length = (lenHigh shl 8) or lenLow

        val payload = buildString {
            for (i in 2 until data.size) {
                append(String.format("%02X", data[i]))
            }
        }

        return ApduPacket(
            length,
            slot,
            payload
        )
    }

    private fun hexStringToByteArray(s: String): ByteArray {

        val len = s.length
        val data = ByteArray(len / 2)

        var i = 0

        while (i < len) {

            data[i / 2] = (
                    (Character.digit(s[i], 16) shl 4)
                            + Character.digit(s[i + 1], 16)
                    ).toByte()

            i += 2
        }

        return data
    }
}