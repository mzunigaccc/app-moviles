package com.example.pizzeriaapp

import model.Cliente
import model.ItemPedido
import model.Pedido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import service.DatosPruebaFactory
import service.IngredientesPedidoService
import service.InventarioService

class IntegracionPizzeriaTest {
    @Test fun resumenInicial() {
        val datos = DatosPruebaFactory.crearDatos()
        val clientes = listOf(datos.clientePrincipal, datos.clienteSecundario)
        assertEquals(2, clientes.size)
        assertEquals(3, datos.pedidosDelDia.size)
        assertEquals("Camila", clientes.last().nombre)
    }

    @Test fun resumenSeActualiza() {
        val datos = DatosPruebaFactory.crearDatos()
        val clientes = listOf(datos.clientePrincipal, datos.clienteSecundario) +
            Cliente("Cliente 3", "987654321", "cliente3@example.com")
        val pedidos = datos.pedidosDelDia.toList() + Pedido(
            clientes.last(), listOf(ItemPedido(datos.pizzaPepperoni, 1)), "Pendiente"
        )
        assertEquals(3, clientes.size)
        assertEquals(4, pedidos.size)
        assertEquals("Cliente 3", clientes.last().nombre)
    }

    @Test fun inventarioAceptaYRechazaSinDescontarParcialmente() {
        val datos = DatosPruebaFactory.crearDatos()
        val pedido = datos.pedidosDelDia.first()
        val stock = linkedMapOf("Masa" to 10, "Salsa de tomate" to 8, "Queso" to 10, "Pepperoni" to 4)
        val servicio = InventarioService(stock)
        val necesidades = IngredientesPedidoService.calcularIngredientesNecesarios(pedido.items)
        assertTrue(servicio.descontarIngredientes(necesidades))
        assertEquals(7, stock["Masa"])
        assertEquals(1, stock["Pepperoni"])
        val antes = stock.toMap()
        assertFalse(servicio.descontarIngredientes(necesidades))
        assertEquals(antes, stock)
        assertEquals(32094.3, pedido.calcularTotal(), 0.001)
    }
}