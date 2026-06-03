    package com.example.manager_verificao.network

    import com.example.manager_verificao.manager.LogManager
    import com.example.manager_verificao.model.HeartbeatMessage
    import com.google.gson.Gson
    import java.net.DatagramPacket
    import java.net.DatagramSocket

    class UdpListener {

        private val gson = Gson()

        fun startUdpListener(onHeartbeat: (HeartbeatMessage) -> Unit) {

            Thread {

                try {

                    val socket = DatagramSocket(15000)

                    val buffer = ByteArray(1024)

                    LogManager.info("Listener iniciado na porta 15000")

                    while (true) {

                        val packet = DatagramPacket(buffer, buffer.size)

                        socket.receive(packet)

                        val receivedBytes = packet.data.copyOf(packet.length)

                        val message = String(packet.data, 0, packet.length)


                        LogManager.info("JSON recebido: $message")

                        try {

                           if(message.trim().startsWith("{")){

                               val heartbeat = gson.fromJson(message, HeartbeatMessage::class.java)

                               onHeartbeat(heartbeat)

                           } else {

                               val hex = receivedBytes.joinToString("") {
                                   "%02x".format(it)
                               }

                               LogManager.info("HEX recebido: $hex")

                               val apduPacket = ApduParser.parseApdu(hex)

                               LogManager.info(
                                   "APDU -> length=${apduPacket.length} " +
                                           "slot=${apduPacket.slot} " +
                                           "payload=${apduPacket.payload}"
                               )

                               when (hex.lowercase()) {

                                   "9f818c0900",
                                   "9f818c0800" -> {

                                       LogManager.success("Heartbeat AIPA recebido")

                                       onHeartbeat(HeartbeatMessage(
                                           service = "AIPA",
                                           status = "running"
                                           )
                                       )
                                   }

                                   else -> {

                                       LogManager.warning(
                                           "Pacote desconhecido: $hex"
                                       )
                                   }
                               }

                           }

                        } catch (e: Exception) {

                            LogManager.error("Erro ao processar pacote UDP")
                        }
                    }

            } catch (e: Exception) {

                LogManager.error("Erro ao iniciar listener UDP")
            }
        }.start()

        }
}