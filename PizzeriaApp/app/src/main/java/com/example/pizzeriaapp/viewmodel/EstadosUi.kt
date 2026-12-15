package com.example.pizzeriaapp.viewmodel

/** Tipos de presentación: las vistas no ejecutan cálculos del dominio. */
enum class Seccion { INICIO, CLIENTES, PRODUCTOS, PEDIDOS }

data class ResumenUi(
    val clientesRegistrados: Int = 0,
    val pedidosRealizados: Int = 0,
    val ultimoCliente: String = "Sin clientes"
)

data class EstadoMain(
    val seccion: Seccion = Seccion.INICIO,
    val cargando: Boolean = true,
    val mensajeCarga: String = "Cargando datos...",
    val resumen: ResumenUi = ResumenUi(),
    val aviso: String = ""
)

data class ClienteUi(val nombre: String, val correo: String, val contacto: String)

data class PedidoUi(
    val indice: Int,
    val cliente: String,
    val estado: String,
    val lineas: List<String>,
    val total: Double
)

data class EstadoRegistro(
    val clientes: List<ClienteUi> = emptyList(),
    val pedidos: List<PedidoUi> = emptyList(),
    val inventario: Map<String, Int> = emptyMap(),
    val aviso: String = ""
)

data class ProductoUi(val nombre: String, val precio: Double, val ingredientes: List<String>)
data class EstadoConsulta(val productos: List<ProductoUi> = emptyList())