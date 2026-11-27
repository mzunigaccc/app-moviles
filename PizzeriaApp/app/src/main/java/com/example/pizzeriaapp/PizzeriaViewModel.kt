package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import model.Cliente
import model.ItemPedido
import model.Pedido
import model.Producto
import service.DatosPruebaFactory
import service.IngredientesPedidoService
import service.InventarioService

enum class Seccion { INICIO, CLIENTES, PRODUCTOS, PEDIDOS }

data class EstadoPizzeria(
    val seccion: Seccion = Seccion.INICIO,
    val cargando: Boolean = true,
    val mensajeCarga: String = "Cargando datos...",
    val clientes: List<Cliente> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val inventario: Map<String, Int> = emptyMap(),
    val aviso: String = ""
) {
    val ultimoCliente: String get() = clientes.lastOrNull()?.nombre ?: "Sin clientes"
}

class PizzeriaViewModel : ViewModel() {
    private val _estado = MutableLiveData(EstadoPizzeria())
    val estado: LiveData<EstadoPizzeria> = _estado

    private val existencias = linkedMapOf(
        "Masa" to 10,
        "Salsa de tomate" to 8,
        "Queso" to 10,
        "Pepperoni" to 4
    )
    private val inventarioService = InventarioService(existencias)
    private val pedidosProcesados = mutableSetOf<Pedido>()

    init {
        viewModelScope.launch {
            // La fábrica Kotlin del módulo :datos se ejecuta fuera del hilo de UI.
            val datos = withContext(Dispatchers.Default) { DatosPruebaFactory.crearDatos() }
            delay(750) // Muestra observable de la carga inicial para la sumativa.
            _estado.value = EstadoPizzeria(
                clientes = listOf(datos.clientePrincipal, datos.clienteSecundario),
                productos = listOf(datos.pizzaPepperoni, datos.pizzaQueso),
                pedidos = datos.pedidosDelDia.toList(),
                inventario = existencias.toMap(),
                cargando = false,
                aviso = "Datos iniciales cargados desde el módulo :datos."
            )
        }
    }

    fun navegar(destino: Seccion) {
        val actual = _estado.value ?: return
        if (actual.cargando || actual.seccion == destino) return
        _estado.value = actual.copy(cargando = true, mensajeCarga = "Generando resumen...")
        viewModelScope.launch {
            // Operación asincrónica de demostración, sin bloquear el hilo principal.
            withContext(Dispatchers.Default) {
                actual.pedidos.sumOf { it.calcularTotal() }
            }
            delay(650)
            _estado.value = (_estado.value ?: actual).copy(
                seccion = destino,
                cargando = false,
                aviso = "Sección ${destino.name.lowercase()} lista."
            )
        }
    }

    fun agregarCliente() {
        val actual = _estado.value ?: return
        if (actual.cargando) return
        val indice = actual.clientes.size + 1
        val nuevo = Cliente("Cliente $indice", "987654321", "cliente$indice@example.com")
        _estado.value = actual.copy(
            clientes = actual.clientes + nuevo,
            aviso = "Cliente ${nuevo.nombre} registrado. Resumen actualizado."
        )
    }

    fun agregarPedido() {
        val actual = _estado.value ?: return
        if (actual.cargando || actual.clientes.isEmpty() || actual.productos.isEmpty()) return
        val nuevo = Pedido(
            cliente = actual.clientes.last(),
            items = listOf(ItemPedido(actual.productos.first(), 1)),
            estado = "Pendiente"
        )
        _estado.value = actual.copy(
            pedidos = actual.pedidos + nuevo,
            aviso = "Nuevo pedido registrado. Total de pedidos actualizado."
        )
    }

    fun procesarPedido(indice: Int) {
        val actual = _estado.value ?: return
        if (actual.cargando) return
        val pedido = actual.pedidos.getOrNull(indice) ?: return
        if (pedido in pedidosProcesados) {
            _estado.value = actual.copy(aviso = "Este pedido ya fue procesado.")
            return
        }
        val ingredientes = IngredientesPedidoService.calcularIngredientesNecesarios(pedido.items)
        val aceptado = inventarioService.descontarIngredientes(ingredientes)
        if (aceptado) {
            pedido.cambiarEstado("En preparación")
            pedidosProcesados.add(pedido)
        }
        _estado.value = actual.copy(
            // Nueva lista para que Compose observe el cambio de estado.
            pedidos = actual.pedidos.toList(),
            inventario = existencias.toMap(),
            aviso = if (aceptado) "Pedido aceptado. Inventario actualizado." else
                "Pedido rechazado: ingredientes insuficientes, inventario intacto."
        )
    }
}