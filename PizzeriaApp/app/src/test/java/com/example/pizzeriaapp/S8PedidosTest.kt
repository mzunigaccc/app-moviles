package com.example.pizzeriaapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import repositorio.RepositorioPizzeriaMemoria

class S8PedidosTest {

    @Test
    fun creaPedidoDesdeFormulario() {
        val repo = RepositorioPizzeriaMemoria()

        val pedido = repo.registrarPedido(
            clienteIndice = 1,
            productoIndice = 1,
            cantidad = 2
        )

        assertEquals("Camila", pedido.cliente.nombre)
        assertEquals(2, pedido.calcularCantidadPizzas())
        assertEquals(4, repo.consultar().pedidos.size)
    }

    @Test
    fun rechazaCantidadInvalida() {
        val repo = RepositorioPizzeriaMemoria()

        try {
            repo.registrarPedido(0, 0, 0)
            throw AssertionError("Debio rechazar cantidad cero")
        } catch (_: IllegalArgumentException) {
        }

        try {
            repo.registrarPedido(0, 0, 11)
            throw AssertionError("Debio rechazar cantidad 11")
        } catch (_: IllegalArgumentException) {
        }

        assertEquals(3, repo.consultar().pedidos.size)
    }

    @Test
    fun rechazaIndicesInvalidos() {
        val repo = RepositorioPizzeriaMemoria()

        try {
            repo.registrarPedido(99, 0, 1)
            throw AssertionError("Cliente invalido")
        } catch (_: IllegalArgumentException) {
        }

        try {
            repo.registrarPedido(0, 99, 1)
            throw AssertionError("Producto invalido")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test
    fun seguimientoTieneTransicionesValidas() {
        val repo = RepositorioPizzeriaMemoria()

        assertTrue(repo.actualizarEstado(0, "En camino"))
        assertTrue(repo.actualizarEstado(0, "Entregado"))
        assertFalse(repo.actualizarEstado(0, "En camino"))

        assertEquals("Entregado", repo.consultar().pedidos[0].estado)
        assertEquals(2L, repo.instantaneas.value.revision)
    }

    @Test
    fun cancelarPedidoNoDescuentaStock() {
        val repo = RepositorioPizzeriaMemoria()

        val indice = repo.consultar().pedidos.size
        repo.registrarPedido()

        val inventarioPrevio = repo.consultar().inventario

        assertTrue(repo.actualizarEstado(indice, "Cancelado"))
        assertFalse(repo.actualizarEstado(indice, "En camino"))
        assertEquals(inventarioPrevio, repo.consultar().inventario)
    }
}