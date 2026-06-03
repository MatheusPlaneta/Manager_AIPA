package com.example.manager_verificao.network

import com.example.manager_verificao.manager.LogManager
import java.net.InetSocketAddress
import java.net.Socket

class PiReaderClient {

    fun sendApdu(apdu: ByteArray): ByteArray? {

        return try {

            LogManager.info("Conectando ao PIReader na porta 127.0.0.1:5049")

            val socket = Socket()

            socket.connect(
                InetSocketAddress("127.0.0.1", 5049),
                3000
            )

            socket.soTimeout = 3000

            LogManager.info("Socket conectado")

            val output = socket.getOutputStream()
            val input = socket.getInputStream()

            output.write(apdu)

            LogManager.info("APDU enviada")

            val hex = apdu.joinToString(" ") {
                "%02X".format(it)
            }

            LogManager.info("APDU enviada: $hex")

            output.flush()

            val buffer = ByteArray(1024)
            val size = input.read(buffer)

            LogManager.info("Resposta recebida")

            socket.close()

            if (size < 0) {
                LogManager.warning("PIReader não retornou dados")

                return null
            }

            val response = buffer.copyOf(size)

            LogManager.info("Resposta recebida do PIReader")

            response
        } catch (e: Exception) {
            LogManager.error("Erro ao comunicar com PIReader: ${e.message}")

            null
        }
    }
}