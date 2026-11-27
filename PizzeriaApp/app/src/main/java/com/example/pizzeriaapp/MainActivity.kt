package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PizzeriaAppTheme { PizzeriaAppPantalla() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaAppPantalla(vm: PizzeriaViewModel = viewModel()) {
    val estado by vm.estado.observeAsState(EstadoPizzeria())
    var menuAbierto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pizzería · ${estado.seccion.name.lowercase().replaceFirstChar { it.uppercase() }}") },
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
                                    text = { Text(seccion.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                    leadingIcon = { Icon(icono, contentDescription = null) },
                                    onClick = {
                                        menuAbierto = false
                                        vm.navegar(seccion)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { margen ->
        Box(modifier = Modifier.fillMaxSize().padding(margen)) {
            AnimatedVisibility(
                visible = estado.cargando,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(220)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text(estado.mensajeCarga)
                }
            }
            AnimatedVisibility(
                visible = !estado.cargando,
                enter = fadeIn(tween(380)),
                exit = fadeOut(tween(250))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Bienvenidos a la mejor pizzería de la ciudad", style = MaterialTheme.typography.headlineSmall)
                    Text("App Móviles · Semanas 5 y 6", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    when (estado.seccion) {
                        Seccion.INICIO -> PantallaInicio(estado, vm)
                        Seccion.CLIENTES -> PantallaClientes(estado, vm)
                        Seccion.PRODUCTOS -> PantallaProductos(estado)
                        Seccion.PEDIDOS -> PantallaPedidos(estado, vm)
                    }
                    HorizontalDivider()
                    Text(estado.aviso, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun PantallaInicio(estado: EstadoPizzeria, vm: PizzeriaViewModel) {
    Text("Resumen dinámico", style = MaterialTheme.typography.titleLarge)
    ResumenTarjeta("Clientes registrados", estado.clientes.size.toString())
    ResumenTarjeta("Pedidos realizados", estado.pedidos.size.toString())
    ResumenTarjeta("Último cliente", estado.ultimoCliente)
    Text("El resumen cambia al registrar clientes o pedidos.", style = MaterialTheme.typography.bodySmall)
    Button(onClick = vm::agregarCliente, modifier = Modifier.fillMaxWidth()) { Text("Registrar cliente de prueba") }
    Button(onClick = vm::agregarPedido, modifier = Modifier.fillMaxWidth()) { Text("Registrar pedido de prueba") }
}

@Composable
private fun ResumenTarjeta(titulo: String, valor: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(valor, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun PantallaClientes(estado: EstadoPizzeria, vm: PizzeriaViewModel) {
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
    Button(onClick = vm::agregarCliente, modifier = Modifier.fillMaxWidth()) { Text("Registrar cliente") }
}

@Composable
private fun PantallaProductos(estado: EstadoPizzeria) {
    Text("Catálogo de productos", style = MaterialTheme.typography.titleLarge)
    estado.productos.forEach { producto ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Precio: ${pesos(producto.precio)}")
                Text("Ingredientes: ${producto.ingredientes.keys.joinToString()}")
            }
        }
    }
}

@Composable
private fun PantallaPedidos(estado: EstadoPizzeria, vm: PizzeriaViewModel) {
    Text("Listado y procesamiento de pedidos", style = MaterialTheme.typography.titleLarge)
    estado.pedidos.forEachIndexed { indice, pedido ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pedido ${indice + 1} · ${pedido.cliente.nombre}", style = MaterialTheme.typography.titleMedium)
                Text("Estado: ${pedido.estado}")
                pedido.items.forEach { item -> Text("${item.producto.nombre} × ${item.cantidad}") }
                Text("Total: ${pesos(pedido.calcularTotal())}")
                Button(onClick = { vm.procesarPedido(indice) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Procesar pedido ${indice + 1}")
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
    Button(onClick = vm::agregarPedido, modifier = Modifier.fillMaxWidth()) { Text("Registrar pedido") }
}

private fun pesos(valor: Double): String = NumberFormat.getCurrencyInstance(
    Locale.forLanguageTag("es-CL")
).format(valor)