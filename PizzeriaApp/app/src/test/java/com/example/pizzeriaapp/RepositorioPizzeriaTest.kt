package com.example.pizzeriaapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import repositorio.RepositorioPizzeriaMemoria
import repositorio.ResultadoProcesamiento

class RepositorioPizzeriaTest {

    @Test
    fun datosInicialesCoincidenConS6() {
        val repositorio = RepositorioPizzeriaMemoria()
        val datos = repositorio.consultar()
        assertEquals(2, datos.clientes.size)
        assertEquals(3, datos.pedidos.size)
        assertEquals("Camila", datos.clientes.last().nombre)
    }

    @Test
    fun registrarClienteActualizaResumen() {
        val repositorio = RepositorioPizzeriaMemoria()
        val cliente = repositorio.registrarCliente()
        val datos = repositorio.consultar()
        assertEquals("Cliente 3", cliente.nombre)
        assertEquals(3, datos.clientes.size)
        assertEquals(cliente, datos.clientes.last())
    }

    @Test
    fun registrarPedidoUtilizaUltimoCliente() {
        val repositorio = RepositorioPizzeriaMemoria()
        val cliente = repositorio.registrarCliente()
        val pedido = repositorio.registrarPedido()
        val datos = repositorio.consultar()
        assertEquals(4, datos.pedidos.size)
        assertEquals(cliente, pedido.cliente)
    }

    @Test
    fun pedidoAceptadoNoSeProcesaDosVeces() {
        val repositorio = RepositorioPizzeriaMemoria()
        assertEquals(ResultadoProcesamiento.ACEPTADO, repositorio.procesarPedido(0))
        val despues = repositorio.consultar()
        assertEquals(7, despues.inventario["Masa"])
        assertEquals(1, despues.inventario["Pepperoni"])
        assertEquals("En preparación", despues.pedidos.first().estado)

        assertEquals(ResultadoProcesamiento.YA_PROCESADO, repositorio.procesarPedido(0))
        assertEquals(despues.inventario, repositorio.consultar().inventario)
    }

    @Test
    fun sinStockSeRechazaSinModificarInventario() {
        val repositorio = RepositorioPizzeriaMemoria()
        assertEquals(ResultadoProcesamiento.ACEPTADO, repositorio.procesarPedido(0))
        assertEquals(ResultadoProcesamiento.ACEPTADO, repositorio.procesarPedido(1))
        val antes = repositorio.consultar().inventario
        assertEquals(0, antes["Pepperoni"])

        repositorio.registrarPedido() // Pedido nuevo con una pizza Pepperoni.
        assertEquals(ResultadoProcesamiento.SIN_STOCK, repositorio.procesarPedido(3))
        assertEquals(antes, repositorio.consultar().inventario)
    }

    @Test
    fun indiceInexistenteNoModificaDatos() {
        val repositorio = RepositorioPizzeriaMemoria()
        val antes = repositorio.consultar().inventario
        assertEquals(ResultadoProcesamiento.NO_EXISTE, repositorio.procesarPedido(999))
        assertTrue(repositorio.consultar().inventario == antes)
    }
}