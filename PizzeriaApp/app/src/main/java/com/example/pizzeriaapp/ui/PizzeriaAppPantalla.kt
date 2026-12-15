package com.example.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.example.pizzeriaapp.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.EstadoConsulta
import com.example.pizzeriaapp.viewmodel.EstadoRegistro
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.RegistroViewModel
import com.example.pizzeriaapp.viewmodel.ResumenUi
import com.example.pizzeriaapp.viewmodel.Seccion
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaAppPantalla(
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel,
    onNuevoPedido: () -> Unit,
    onSeguimiento: () -> Unit
) {
    val principal by mainViewModel.estado.collectAsState()
    val registro by registroViewModel.estado.collectAsState()
    val consulta by consultaViewModel.estado.collectAsState()
    var menuAbierto by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Pizzería · ${principal.seccion.nombre()}") },
            actions = {
                Box {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Abrir menú de navegación")
                    }
                    DropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false }
                    ) {
                        val opciones = listOf(
                            Seccion.INICIO to Icons.Default.Home,
                            Seccion.CLIENTES to Icons.Default.Person,
                            Seccion.PRODUCTOS to Icons.Default.ShoppingCart,
                            Seccion.PEDIDOS to Icons.Default.List
                        )
                        opciones.forEach { (seccion, icono) ->
                            DropdownMenuItem(
                                text = { Text(seccion.nombre()) },
                                leadingIcon = { Icon(icono, contentDescription = null) },
                                onClick = {
                                    menuAbierto = false
                                    mainViewModel.navegar(seccion)
                                }
                            )
                        }
                    }
                }
            }
        )
    }) { margen ->
        Box(Modifier.fillMaxSize().padding(margen)) {
            AnimatedVisibility(
                visible = principal.cargando,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(220)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(principal.mensajeCarga)
                }
            }
            AnimatedVisibility(
                visible = !principal.cargando,
                enter = fadeIn(tween(380)),
                exit = fadeOut(tween(250))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.pizzeria_logo),
                            contentDescription = "Logotipo de la pizzería",
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            "Bienvenidos a la mejor pizzería de la ciudad",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("App Móviles · Semana 8 · MVVM", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    when (principal.seccion) {
                        Seccion.INICIO -> PantallaInicio(
                            principal.resumen,
                            onRegistrarCliente = registroViewModel::registrarCliente,
                            onRegistrarPedido = registroViewModel::registrarPedido,
                            onNuevoPedido = onNuevoPedido,
                            onSeguimiento = onSeguimiento
                        )
                        Seccion.CLIENTES -> PantallaClientes(registro, registroViewModel::registrarCliente)
                        Seccion.PRODUCTOS -> PantallaProductos(consulta)
                        Seccion.PEDIDOS -> PantallaPedidos(
                            registro,
                            onProcesarPedido = registroViewModel::procesarPedido,
                            onRegistrarPedido = registroViewModel::registrarPedido
                        )
                    }
                    HorizontalDivider()
                    Text(
                        if (registro.aviso.isNotBlank()) registro.aviso else principal.aviso,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

private fun Seccion.nombre(): String = name.lowercase().replaceFirstChar { it.uppercase() }

@Composable
private fun PantallaInicio(
    resumen: ResumenUi,
    onRegistrarCliente: () -> Unit,
    onRegistrarPedido: () -> Unit,
    onNuevoPedido: () -> Unit,
    onSeguimiento: () -> Unit
) {
    Text("Resumen dinámico", style = MaterialTheme.typography.titleLarge)
    ResumenTarjeta("Clientes registrados", resumen.clientesRegistrados.toString())
    ResumenTarjeta("Pedidos realizados", resumen.pedidosRealizados.toString())
    ResumenTarjeta("Último cliente", resumen.ultimoCliente)
    Text("El resumen cambia al registrar clientes o pedidos.", style = MaterialTheme.typography.bodySmall)
    Button(onClick = onRegistrarCliente, modifier = Modifier.fillMaxWidth()) {
        Text("Registrar cliente de prueba")
    }
    Button(onClick = onRegistrarPedido, modifier = Modifier.fillMaxWidth()) {
        Text("Registrar pedido de prueba")
    }

    HorizontalDivider()
    Text("Gestión Android S8", style = MaterialTheme.typography.titleMedium)

    Button(onClick = onNuevoPedido, modifier = Modifier.fillMaxWidth()) {
        Text("Crear pedido con formulario")
    }

    Button(onClick = onSeguimiento, modifier = Modifier.fillMaxWidth()) {
        Text("Seguimiento y compartir pedidos")
    }
}

@Composable
private fun ResumenTarjeta(titulo: String, valor: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(valor, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun PantallaClientes(estado: EstadoRegistro, onRegistrarCliente: () -> Unit) {
    Text("Gestión de clientes", style = MaterialTheme.typography.titleLarge)
    estado.clientes.forEach { cliente ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(cliente.nombre, style = MaterialTheme.typography.titleMedium)
                Text(cliente.correo)
                Text("Contacto: ${cliente.contacto}")
            }
        }
    }
    Button(onClick = onRegistrarCliente, modifier = Modifier.fillMaxWidth()) { Text("Registrar cliente") }
}

@Composable
private fun PantallaProductos(estado: EstadoConsulta) {
    Text("Catálogo de productos", style = MaterialTheme.typography.titleLarge)
    estado.productos.forEach { producto ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Precio: ${pesos(producto.precio)}")
                Text("Ingredientes: ${producto.ingredientes.joinToString()}")
            }
        }
    }
}

@Composable
private fun PantallaPedidos(
    estado: EstadoRegistro,
    onProcesarPedido: (Int) -> Unit,
    onRegistrarPedido: () -> Unit
) {
    Text("Listado y procesamiento de pedidos", style = MaterialTheme.typography.titleLarge)
    estado.pedidos.forEach { pedido ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pedido ${pedido.indice + 1} · ${pedido.cliente}", style = MaterialTheme.typography.titleMedium)
                Text("Estado: ${pedido.estado}")
                pedido.lineas.forEach { Text(it) }
                Text("Total: ${pesos(pedido.total)}")
                Button(onClick = { onProcesarPedido(pedido.indice) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Procesar pedido ${pedido.indice + 1}")
                }
            }
        }
    }
    Text("Inventario disponible", style = MaterialTheme.typography.titleMedium)
    estado.inventario.forEach { (ingrediente, cantidad) ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(ingrediente)
            Text(cantidad.toString())
        }
    }
    Button(onClick = onRegistrarPedido, modifier = Modifier.fillMaxWidth()) { Text("Registrar pedido") }
}

private fun pesos(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)