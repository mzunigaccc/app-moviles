package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import repositorio.InstantaneaPizzeria
import repositorio.PizzeriaRepositorio
import repositorio.ResultadoProcesamiento

/** Envía órdenes al repositorio y prepara datos para las pantallas de registro. */
class RegistroViewModel(private val repositorio: PizzeriaRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRegistro())
    val estado: StateFlow<EstadoRegistro> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.instantaneas.collect { datos ->
                _estado.update { anterior -> datos.aEstadoRegistro(anterior.aviso) }
            }
        }
    }

    fun registrarCliente() {
        val cliente = repositorio.registrarCliente()
        _estado.update { it.copy(aviso = "Cliente ${cliente.nombre} registrado. Resumen actualizado.") }
    }

    fun registrarPedido() {
        repositorio.registrarPedido()
        _estado.update { it.copy(aviso = "Nuevo pedido registrado. Total actualizado.") }
    }

    fun procesarPedido(indice: Int) {
        val aviso = when (repositorio.procesarPedido(indice)) {
            ResultadoProcesamiento.ACEPTADO -> "Pedido aceptado. Inventario actualizado."
            ResultadoProcesamiento.SIN_STOCK -> "Pedido rechazado: ingredientes insuficientes, inventario intacto."
            ResultadoProcesamiento.YA_PROCESADO -> "Este pedido ya fue procesado."
            ResultadoProcesamiento.NO_EXISTE -> "No se encontró el pedido solicitado."
        }
        _estado.update { it.copy(aviso = aviso) }
    }
}

private fun InstantaneaPizzeria.aEstadoRegistro(avisoActual: String) = EstadoRegistro(
    clientes = clientes.map { ClienteUi(it.nombre, it.correo, it.contacto) },
    pedidos = pedidos.mapIndexed { indice, pedido ->
        PedidoUi(
            indice = indice,
            cliente = pedido.cliente.nombre,
            estado = pedido.estado,
            lineas = pedido.items.map { "${it.producto.nombre} × ${it.cantidad}" },
            total = pedido.calcularTotal()
        )
    },
    inventario = inventario,
    aviso = avisoActual
)