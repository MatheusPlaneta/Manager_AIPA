package com.example.manager_verificao.network

import com.example.manager_verificao.manager.LogManager

class PiReaderMonitor(

    private val piReaderClient: PiReaderClient = PiReaderClient(),
    private val initDelayMs: Long = 2000L

) {

    fun isAlive(): Boolean {

        return try {
            val socket = java.net.Socket()
            socket.connect(java.net.InetSocketAddress("127.0.0.1", 5049), 1000)
            val connected = socket.isConnected
            socket.close()

            if (!connected) return false

            Thread.sleep(initDelayMs)

        val response = piReaderClient.sendApdu(
            byteArrayOf(
                0x05,
                0x10,
                0x00,
                0xC0.toByte(),
                0x02,
                0xA0.toByte(),
                0x08
            )
        )

        if (response == null) {

            LogManager.warning("PIReader offline")
            return false
        }

            val hex = response.joinToString("") {
                "%02X".format(it)
            }

            LogManager.info("HEX BRUTO: $hex")

        val csn = SamUtils.extractSamCsn(response)
        if (csn != null) {
            LogManager.success("SAM CSN: $csn")
        } else {
            LogManager.warning("PIReader respondeu mas CSN não encontrado")
        }

        return response != null

    } catch (e: Exception) {
        LogManager.error("Erro ao conectar ao PIReader: ${e.message}")
            false
    }

    }
}