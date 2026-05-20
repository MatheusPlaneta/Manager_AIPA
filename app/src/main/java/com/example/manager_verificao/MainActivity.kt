    package com.example.manager_verificao

    import android.app.Service
    import android.os.Bundle
    import androidx.activity.ComponentActivity
    import androidx.activity.compose.setContent
    import androidx.activity.enableEdgeToEdge
    import androidx.compose.foundation.layout.*
    import androidx.compose.material3.Checkbox
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Text
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.unit.dp
    import com.example.manager_verificao.ui.theme.Manager_VerificaçãoTheme

    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            enableEdgeToEdge()

            setContent {
                Manager_VerificaçãoTheme {

                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                        Column (
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            Text("Serviços")

                            Row {
                                
                            ServiceCheckbox("Client")

                            ServiceCheckbox("Daemon")

                            ServiceCheckbox("AIPA")

                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ServiceCheckbox(serviceName: String) {

        var checked by remember {
            mutableStateOf(false)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,

                onCheckedChange = {
                    checked = it
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = serviceName,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }