object SamUtils {

    fun extractSamCsn(response: ByteArray): String? {

        if (response.size < 12) {
            return null
        }

        val sw1 = response[response.size - 2]
        val sw2 = response[response.size - 1]

        if (sw1 != 0x90.toByte() ||
            sw2 != 0x00.toByte()
        ) {
            return null
        }

        return response
            .copyOfRange(2, response.size - 2)
            .joinToString("") {
                "%02X".format(it)
            }
    }
}