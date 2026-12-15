package repositorio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import model.Cliente
import model.ItemPedido
import model.Pedido
import service.DatosPruebaFactory
import service.IngredientesPedidoService
import service.InventarioService

class RepositorioPizzeriaMemoria : PizzeriaRepositorio {

    private val datosIniciales = DatosPruebaFactory.crearDatos()

    private val clientes = mutableListOf(
        datosIniciales.clientePrincipal,
        datosIniciales.clienteSecundario
    )

    private val productos = listOf(
        datosIniciales.pizzaPepperoni,
        datosIniciales.pizzaQueso
    )

    private val pedidos = datosIniciales.pedidosDelDia.toMutableList()

    private val inventario = linkedMapOf(
        "Masa" to 10,
        "Salsa de tomate" to 8,
        "Queso" to 10,
        "Pepperoni" to 4
    )

    private val servicioInventario = InventarioService(inventario)
    private val pedidosProcesados = mutableSetOf<Int>()
    private var revision = 0L

    private val _instantaneas = MutableStateFlow(consultar())

    override val instantaneas: StateFlow<InstantaneaPizzeria> =
        _instantaneas.asStateFlow()

    override fun consultar(): InstantaneaPizzeria =
        InstantaneaPizzeria(
            clientes = clientes.toList(),
            productos = productos.toList(),
            pedidos = pedidos.toList(),
            inventario = inventario.toMap(),
            revision = revision
        )

    private fun publicarCambios() {
        revision++
        _instantaneas.value = consultar()
    }

    override fun registrarCliente(): Cliente {
        val numero = clientes.size + 1

        val nuevo = Cliente(
            "Cliente $numero",
            "987654321",
            "cliente$numero@example.com"
        )

        clientes.add(nuevo)
        publicarCambios()

        return nuevo
    }

    override fun registrarPedido(): Pedido =
        registrarPedido(clientes.lastIndex, 0, 1)

    override fun registrarPedido(
        clienteIndice: Int,
        productoIndice: Int,
        cantidad: Int
    ): Pedido {
        require(cantidad in 1..10) {
            "La cantidad debe estar entre 1 y 10."
        }

        val cliente = clientes.getOrNull(clienteIndice)
            ?: throw IllegalArgumentException(
                "Seleccione un cliente valido."
            )

        val producto = productos.getOrNull(productoIndice)
            ?: throw IllegalArgumentException(
                "Seleccione un producto valido."
            )

        val nuevo = Pedido(
            cliente,
            listOf(ItemPedido(producto, cantidad)),
            "Pendiente"
        )

        pedidos.add(nuevo)
        publicarCambios()

        return nuevo
    }

    override fun actualizarEstado(
        indice: Int,
        nuevoEstado: String
    ): Boolean {
        val pedido = pedidos.getOrNull(indice) ?: return false

        val permitido = when (pedido.estado) {
            "Pendiente" -> nuevoEstado == "Cancelado"
            "En preparación", "Listo" -> nuevoEstado == "En camino"
            "En camino" -> nuevoEstado == "Entregado"
            else -> false
        }

        if (!permitido) return false

        pedido.cambiarEstado(nuevoEstado)
        publicarCambios()

        return true
    }

    override fun procesarPedido(
        indice: Int
    ): ResultadoProcesamiento {
        val pedido = pedidos.getOrNull(indice)
            ?: return ResultadoProcesamiento.NO_EXISTE

        if (
            indice in pedidosProcesados ||
            pedido.estado == "Cancelado"
        ) {
            return ResultadoProcesamiento.YA_PROCESADO
        }

        val ingredientes =
            IngredientesPedidoService.calcularIngredientesNecesarios(
                pedido.items
            )

        if (!servicioInventario.descontarIngredientes(ingredientes)) {
            return ResultadoProcesamiento.SIN_STOCK
        }

        pedido.cambiarEstado("En preparación")
        pedidosProcesados.add(indice)
        publicarCambios()

        return ResultadoProcesamiento.ACEPTADO
    }
}