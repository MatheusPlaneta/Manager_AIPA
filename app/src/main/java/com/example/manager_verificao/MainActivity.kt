package com.example.manager_verificao

import SamUtils
import android.os.Bundle
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.manager_verificao.manager.AutoRestartManager
import com.example.manager_verificao.manager.HeartbeatMonitor
import com.example.manager_verificao.manager.LogManager
import com.example.manager_verificao.manager.ServiceController
import com.example.manager_verificao.model.ServiceInfo
import com.example.manager_verificao.network.PiReaderMonitor
import com.example.manager_verificao.network.UdpListener
import com.example.manager_verificao.model.ServiceStatus
import com.example.manager_verificao.ui.LogScreen
import com.example.manager_verificao.ui.ServiceCard
import com.example.manager_verificao.ui.theme.Manager_VerificaçãoTheme
import com.example.manager_verificao.utils.getPackageVersion
import com.example.manager_verificao.utils.isPackageInstalled
import com.example.manager_verificao.model.HeartbeatState
import com.example.manager_verificao.network.PiReaderClient
import com.example.manager_verificao.service.ManagerForegroundService
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var serviceStatusState = mutableStateMapOf<String, Boolean>()
    private var serviceState = mutableStateMapOf<String, ServiceStatus>()

    private val BackgroundColor = Color(0xFFE6E7E8)

    private lateinit var serviceController: ServiceController
    private val heartbeatMonitor = HeartbeatMonitor()

    private lateinit var autoRestartManager: AutoRestartManager
    private val udpListener = UdpListener()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        ContextCompat.startForegroundService(this, Intent(this, ManagerForegroundService::class.java))

        serviceController = ServiceController(this)

        val piReaderClient = PiReaderClient()
        val piReaderMonitor = PiReaderMonitor()

        autoRestartManager = AutoRestartManager(heartbeatMonitor, serviceController)

        serviceController.requestUsagePermission()

        udpListener.startUdpListener { heartbeat ->

            heartbeatMonitor.updateHeartbeat(heartbeat.service)
        }

        Thread {

            Thread.sleep(5000)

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

            if (response != null) {

                val csn = SamUtils.extractSamCsn(response)

                if (csn != null) {

                    LogManager.success("CSN Sam encontrado: $csn")

                } else {

                    LogManager.warning("CSN Sam não encontrado")
                }

                val hex = response.joinToString("") {
                    "%02X".format(it)
                }

                LogManager.success("Resposta PIReader $hex")
            } else {

                LogManager.warning("Resposta PIReader nula")
            }
        }.start()

        setContent {

            Manager_VerificaçãoTheme {

                val services = listOf(

                    ServiceInfo(
                        name = "PIReader",
                        packageName = "br.inf.planeta.pireader",
                        latestVersion = "1.0.0",
                        apkName = "PIReader.apk",
                        serviceClassName =
                        "br.inf.planeta.pireader.ReaderService"
                    ),

                    ServiceInfo(
                        name = "AIPA",
                        packageName = "br.inf.planeta.aipa",
                        latestVersion = "4.0.8",
                        apkName = "aipa_daemon.apk",
                        serviceClassName =
                        "br.inf.planeta.aipa.AipaService"
                    ),

                    ServiceInfo(
                        name = "AipaSDK",
                        packageName = "br.inf.planeta.aipasdk",
                        latestVersion = "2026.02.13",
                        apkName = "AipaSDK.apk",
                        serviceClassName = ""
                    )
                )

                var showServices by remember { mutableStateOf(false)

                }

                var showLogs by remember { mutableStateOf(false)

                }

                var selectedService by remember {
                    mutableStateOf<ServiceInfo?>(null)
                }

                var showDetails by remember {
                    mutableStateOf(false)
                }

                val sheetState = rememberModalBottomSheetState()

                LaunchedEffect(Unit) {

                    delay(15000)

                    while (true) {

                        Thread {
                            val alive = piReaderMonitor.isAlive()
                            if (alive) {
                                heartbeatMonitor.updateHeartbeat("PIReader")
                            }
                        }.start()

                        services.forEach { service ->

                            if (
                                serviceStatusState[service.name] == true &&
                                service.serviceClassName.isNotEmpty()
                            ) {

                                val heartbeatState =
                                    heartbeatMonitor.getHeartbeatState(service.name)

                                serviceState[service.name] =
                                    when (heartbeatState) {

                                        HeartbeatState.ONLINE -> {
                                            ServiceStatus.ONLINE
                                        }

                                        HeartbeatState.WARNING -> {
                                            ServiceStatus.STARTING
                                        }

                                        HeartbeatState.OFFLINE -> {
                                            ServiceStatus.OFFLINE
                                        }
                                    }
                            }
                        }

                        autoRestartManager.monitorServices(services)

                        delay(3000)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BackgroundColor
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(
                                rememberScrollState()
                            )
                    ) {

                        // HEADER

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF1976D2)
                            ),
                            shape = RoundedCornerShape(0.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFF42A5F5)
                                    )
                                ) {

                                    Box(
                                        modifier = Modifier.size(52.dp),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Image(
                                            painter = painterResource(id = R.drawable.logopi),
                                            contentDescription = null,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                }

                                Spacer(
                                    modifier = Modifier.width(12.dp)
                                )

                                Column {

                                    Text(
                                        text = "Manager de serviços",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,

                                        style = MaterialTheme
                                            .typography
                                            .titleLarge
                                    )

                                    Text(
                                        text = "Planeta Informática",
                                        color = Color(0xFFD6E4FF),

                                        style = MaterialTheme
                                            .typography
                                            .bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        // BOTÃO ANALISAR

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),

                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            // BOTÃO ANALISAR

                            OutlinedButton(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),

                                onClick = {

                                    analisarServicos(services)

                                    showServices = true
                                }
                            ) {

                                Icon(
                                    Icons.Default.DocumentScanner,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(4.dp)
                                )

                                Text("Analisar")
                            }

                            // BOTÃO LOGS

                            OutlinedButton(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),

                                onClick = {
                                    showLogs = !showLogs
                                }
                            ) {

                                Icon(
                                    Icons.Default.Analytics,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(4.dp)
                                )

                                Text(
                                    if (showLogs)
                                        "Ocultar"
                                    else
                                        "Logs"
                                )
                            }

                            // BOTÃO EXPORTAR

                            OutlinedButton(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),

                                onClick = {
                                    serviceController.exportLogs()
                                }

                            ) {

                                Icon(
                                    Icons.Default.Description,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(4.dp)
                                )

                                Text("Exportar")
                            }
                        }

                        // SERVIÇOS

                        if (showServices) {

                            Spacer(
                                modifier = Modifier.height(24.dp)
                            )

                            Text(
                                text = "SERVIÇOS",
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,

                                modifier = Modifier.padding(
                                    horizontal = 16.dp
                                )
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            services.forEach { serviceInfo ->

                                val installed =
                                    serviceStatusState[serviceInfo.name]
                                        ?: false

                                val isRunning =
                                    serviceStatusState[serviceInfo.name]
                                        ?: false

                                val installedVersion =
                                    getPackageVersion(
                                        this@MainActivity,
                                        serviceInfo.packageName
                                    )

                                val latestVersion =
                                    serviceInfo.latestVersion

                                val normalizedInstalled =
                                    installedVersion
                                        ?.replace("v", "")
                                        ?.trim()

                                val normalizedLatest =
                                    latestVersion
                                        .replace("v", "")
                                        .trim()

                                val outdated =
                                    installed &&
                                            normalizedInstalled != normalizedLatest

                                ServiceCard(
                                    serviceInfo = serviceInfo,
                                    installed = installed,
                                    status = serviceState[serviceInfo.name] ?: ServiceStatus.UNKNOWN,
                                    installedVersion = installedVersion,
                                    latestVersion = latestVersion,
                                    outdated = outdated,

                                    onStart = {
                                        if (serviceInfo.name == "AIPA") {
                                            serviceController.startAipaService()
                                        } else {
                                            serviceController.startManagedService(serviceInfo)
                                        }
                                    },

                                    onInstall = {
                                        serviceController
                                            .installPackage(
                                                serviceInfo.apkName
                                            )
                                    },

                                    onUninstall = {
                                        serviceController
                                            .uninstallPackage(
                                                serviceInfo.packageName
                                            )
                                    },

                                    onClick = {
                                        selectedService = serviceInfo
                                        showDetails = true
                                    },

                                    onUpdate = {
                                        serviceController
                                            .installPackage(
                                                serviceInfo.apkName
                                            )
                                    }
                                )
                            }
                        }
                    }
                }

                // LOGS

                if (showLogs) {

                    ModalBottomSheet(

                        onDismissRequest = {
                            showLogs = false
                        },

                        containerColor = Color(0xFFE6E7E8),
                        contentColor = Color.Black,

                        sheetState = sheetState

                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(600.dp)
                        ) {

                            LogScreen()
                        }
                    }
                }
            }
        }
    }

    private fun analisarServicos(services: List<ServiceInfo>

    ) {

        services.forEach{ service ->

            val installed = isPackageInstalled(
                this,
                service.packageName
            )

            serviceStatusState[service.name] = installed

            val heartbeatState = heartbeatMonitor.getHeartbeatState(service.name)

            val status = when {

                !installed -> {
                    ServiceStatus.OFFLINE
                }

                heartbeatState == HeartbeatState.ONLINE -> {
                    ServiceStatus.ONLINE
                }

                heartbeatState == HeartbeatState.WARNING -> {
                    ServiceStatus.STARTING
                }

                else -> {
                    ServiceStatus.OFFLINE

                }
            }

            serviceState[service.name] = status

        }
    }
}