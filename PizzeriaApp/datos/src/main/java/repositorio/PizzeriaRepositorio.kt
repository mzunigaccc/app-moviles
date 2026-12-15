package repositorio

import kotlinx.coroutines.flow.StateFlow
import model.Cliente
import model.Pedido
import model.Producto

data class InstantaneaPizzeria(
    val clientes: List<Cliente>,
    val productos: List<Producto>,
    val pedidos: List<Pedido>,
    val inventario: Map<String, Int>,
    val revision: Long = 0L
)

enum class ResultadoProcesamiento {
    ACEPTADO, SIN_STOCK, YA_PROCESADO, NO_EXISTE
}

interface PizzeriaRepositorio {
    val instantaneas: StateFlow<InstantaneaPizzeria>

    fun consultar(): InstantaneaPizzeria
    fun registrarCliente(): Cliente
    fun registrarPedido(): Pedido

    fun registrarPedido(
        clienteIndice: Int,
        productoIndice: Int,
        cantidad: Int
    ): Pedido

    fun actualizarEstado(indice: Int, nuevoEstado: String): Boolean

    fun procesarPedido(indice: Int): ResultadoProcesamiento
}