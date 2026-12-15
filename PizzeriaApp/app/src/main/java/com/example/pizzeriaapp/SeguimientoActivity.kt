package com.example.pizzeriaapp

import android.Manifest
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import model.Pedido

class SeguimientoActivity : ComponentActivity() {

    private val estadoConexion = mutableStateOf("Comprobando red")
    private var receptorRegistrado = false

    private val receptor = ConexionReceiver { estado ->
        estadoConexion.value = estado
    }

    private val solicitarNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permitido ->
            Log.i(
                "S8Servicio",
                "Permiso notificaciones: $permitido"
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (
            Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            solicitarNotificaciones.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        setContent {
            PizzeriaAppTheme {
                PantallaSeguimiento(
                    estadoConexion = estadoConexion.value,
                    onActualizar = { indice, estado ->
                        val aceptado =
                            SesionPizzeria.repositorio.actualizarEstado(
                                indice,
                                estado
                            )

                        Toast.makeText(
                            this,
                            if (aceptado) "Estado actualizado"
                            else "Transicion no permitida",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (aceptado && estado == "En camino") {
                            iniciarEntrega(indice)
                        }
                    },
                    onCompartir = { indice ->
                        val pedido = SesionPizzeria.repositorio
                            .consultar().pedidos.getOrNull(indice)

                        if (pedido != null) {
                            compartirPedido(pedido, indice)
                        }
                    },
                    onConsultarProvider = {
                        consultarProvider()
                    },
                    onExportarCsv = {
                        exportarCsv()
                    },
                    onVolver = { finish() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()

        val filtro = IntentFilter(
            ConnectivityManager.CONNECTIVITY_ACTION
        )

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(
                receptor,
                filtro,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            registerReceiver(receptor, filtro)
        }

        receptorRegistrado = true
        receptor.revisar(this)
    }

    override fun onStop() {
        if (receptorRegistrado) {
            unregisterReceiver(receptor)
            receptorRegistrado = false
        }

        super.onStop()
    }

    private fun iniciarEntrega(indice: Int) {
        val servicio = Intent(
            this,
            EntregaService::class.java
        ).putExtra(EntregaService.EXTRA_INDICE, indice)

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(servicio)
            } else {
                startService(servicio)
            }

            Log.i("S8Servicio", "INICIO solicitado indice=$indice")
        } catch (error: RuntimeException) {
            Log.e("S8Servicio", "No se pudo iniciar", error)

            Toast.makeText(
                this,
                "No se pudo iniciar la notificacion",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun compartirPedido(pedido: Pedido, indice: Int) {
        val resumen =
            "Pedido ${indice + 1}: ${pedido.cliente.nombre} | " +
            "Estado: ${pedido.estado} | " +
            "Total: ${pedido.calcularTotal()}"

        val mensaje = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, resumen)
        }

        startActivity(
            Intent.createChooser(mensaje, "Compartir pedido")
        )
    }

    private fun consultarProvider() {
        val cantidad = contentResolver.query(
            PedidosProvider.URI_PEDIDOS,
            null,
            null,
            null,
            null
        )?.use { cursor ->
            cursor.count
        } ?: -1

        Log.i("S8Provider", "VALIDACION filas=$cantidad")

        Toast.makeText(
            this,
            "Content Provider: $cantidad pedidos",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun exportarCsv() {
        val uri = PedidosProvider.URI_CSV

        val mensaje = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("pedidos.csv", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val selector = Intent.createChooser(
            mensaje,
            "Exportar pedidos CSV"
        ).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(selector)
    }
}

@Composable
private fun PantallaSeguimiento(
    estadoConexion: String,
    onActualizar: (Int, String) -> Unit,
    onCompartir: (Int) -> Unit,
    onConsultarProvider: () -> Unit,
    onExportarCsv: () -> Unit,
    onVolver: () -> Unit
) {
    val datos by SesionPizzeria.repositorio.instantaneas
        .collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Seguimiento",
                style = MaterialTheme.typography.headlineSmall
            )

            Button(onClick = onVolver) {
                Text("Volver")
            }
        }

        Text(
            "Conectividad: $estadoConexion",
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onConsultarProvider,
                modifier = Modifier.weight(1f)
            ) {
                Text("Consultar datos")
            }

            Button(
                onClick = onExportarCsv,
                modifier = Modifier.weight(1f)
            ) {
                Text("Exportar CSV")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(datos.pedidos) { indice, pedido ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "Pedido ${indice + 1} - ${pedido.cliente.nombre}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Estado: ${pedido.estado}")
                        Text("Total: ${pedido.calcularTotal()}")

                        val siguiente = when (pedido.estado) {
                            "En preparación", "Listo" -> "En camino"
                            "En camino" -> "Entregado"
                            else -> null
                        }

                        if (siguiente != null) {
                            Button(
                                onClick = {
                                    onActualizar(indice, siguiente)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Marcar: $siguiente")
                            }
                        }

                        if (pedido.estado == "Pendiente") {
                            Button(
                                onClick = {
                                    onActualizar(indice, "Cancelado")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancelar pedido")
                            }
                        }

                        Button(
                            onClick = {
                                onCompartir(indice)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Compartir pedido")
                        }
                    }
                }
            }
        }
    }
}