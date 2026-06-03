package com.example.manager_verificao.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.foundation.clickable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.manager_verificao.components.SmallOutlinedButton
import com.example.manager_verificao.model.ServiceInfo
import com.example.manager_verificao.model.ServiceStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceCard(
    serviceInfo: ServiceInfo,
    installed: Boolean,
    status: ServiceStatus,
    installedVersion: String?,
    latestVersion: String,
    outdated: Boolean,
    onStart: () -> Unit,
    onInstall: () -> Unit,
    onUninstall: () -> Unit,
    onUpdate: () -> Unit,
    onClick: () -> Unit
) {

    val CardColor =
        Color(0xFF2B2B2B)

    val RedStatus =
        Color(0xFF6B2323)

    val RedText =
        Color(0xFFFF8C8C)

    val GrayStatus =
        Color(0xFF3A3A3A)

    val GrayText =
        Color(0xFFD0D0D0)

    val statusColor = when (status) {

        ServiceStatus.ONLINE ->
            Color(0xFF1E5F2B)

        ServiceStatus.OFFLINE ->
            Color(0xFF6B2323)

        ServiceStatus.STARTING ->
            Color(0xFF1565C0)

        ServiceStatus.RESTARTING ->
            Color(0xFFE65100)

        ServiceStatus.ERROR ->
            Color(0xFFB00020)

        ServiceStatus.OUTDATED ->
            Color(0xFFFF8F00)

        ServiceStatus.INSTALLING ->
            Color(0xFF6A1B9A)

        ServiceStatus.UNKNOWN ->
            Color(0xFF424242)
    }

    val statusText = when (status) {

        ServiceStatus.ONLINE ->
            "ONLINE"

        ServiceStatus.OFFLINE ->
            "OFFLINE"

        ServiceStatus.STARTING ->
            "STARTING"

        ServiceStatus.RESTARTING ->
            "RESTARTING"

        ServiceStatus.ERROR ->
            "ERROR"

        ServiceStatus.OUTDATED ->
            "OUTDATED"

        ServiceStatus.INSTALLING ->
            "INSTALLING"

        ServiceStatus.UNKNOWN ->
            "UNKNOW"
    }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
            .clickable{
                onClick()
            },

        colors = CardDefaults.cardColors(
            containerColor = CardColor
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                Arrangement.SpaceBetween,

                verticalAlignment =
                Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment =
                    Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = when (serviceInfo.name) {

                            "PIReader" ->
                                Icons.Default.MenuBook

                            "AIPA" ->
                                Icons.Default.Memory

                            "AipaSDK" ->
                                Icons.Default.Extension

                            else ->
                                Icons.Default.Android
                        },

                        contentDescription = null,

                        tint = Color.LightGray
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = serviceInfo.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(

                        containerColor = statusColor
                    )

                ) {

                    Text(
                        text = statusText,

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        ),

                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall

                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                verticalAlignment =
                Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.Sell,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    text = "v${installedVersion ?: "0.0.0"}",
                    color = Color.Gray
                )

                Spacer(
                    modifier = Modifier.width(16.dp)
                )

                if (outdated) {

                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFFB74D),
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    Text(
                        text = "Desatualizado → $latestVersion",
                        color = Color(0xFFFFB74D)
                    )

                } else {

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    Text(
                        text = "Atualizado",
                        color = Color.Gray
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                Arrangement.spacedBy(8.dp),

                verticalArrangement =
                Arrangement.spacedBy(8.dp)
            ) {

                if (
                    installed &&
                    serviceInfo.serviceClassName.isNotEmpty()
                ) {

                    SmallOutlinedButton(
                        text = "Iniciar",
                        icon = Icons.Default.PlayArrow,
                        onClick = onStart
                    )
                }

                if (installed && outdated) {

                    SmallOutlinedButton(
                        text = "Atualizar",
                        icon = Icons.Default.Download,
                        onClick = onUpdate
                    )
                }

                if (installed) {

                    SmallOutlinedButton(
                        text = "Desinstalar",
                        icon = Icons.Default.Delete,
                        onClick = onUninstall
                    )
                }

                if (!installed) {

                    SmallOutlinedButton(
                        text = "Instalar",
                        icon = Icons.Default.Download,
                        onClick = onInstall
                    )
                }
            }
        }
    }
}