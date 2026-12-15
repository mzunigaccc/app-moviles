package com.example.pizzeriaapp

import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.RegistroViewModel
import com.example.pizzeriaapp.viewmodel.Seccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import repositorio.RepositorioPizzeriaMemoria

@OptIn(ExperimentalCoroutinesApi::class)
class MvvmIntegracionTest {
    @Before fun configurar() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test fun mainRecibeResumenInicialDelRepositorio() = runTest {
        val principal = MainViewModel(RepositorioPizzeriaMemoria())
        advanceUntilIdle()
        assertEquals(2, principal.estado.value.resumen.clientesRegistrados)
        assertEquals(3, principal.estado.value.resumen.pedidosRealizados)
        assertEquals("Camila", principal.estado.value.resumen.ultimoCliente)
        assertEquals(false, principal.estado.value.cargando)
    }

    @Test fun registroActualizaResumenEnOtroViewModel() = runTest {
        val repo = RepositorioPizzeriaMemoria()
        val principal = MainViewModel(repo)
        val registro = RegistroViewModel(repo)
        advanceUntilIdle()
        registro.registrarCliente()
        runCurrent()
        assertEquals(3, principal.estado.value.resumen.clientesRegistrados)
        assertEquals("Cliente 3", principal.estado.value.resumen.ultimoCliente)
        assertEquals(3, registro.estado.value.clientes.size)
    }

    @Test fun registrarPedidoActualizaElResumenYLaVista() = runTest {
        val repo = RepositorioPizzeriaMemoria()
        val principal = MainViewModel(repo)
        val registro = RegistroViewModel(repo)
        advanceUntilIdle()
        registro.registrarPedido()
        runCurrent()
        assertEquals(4, principal.estado.value.resumen.pedidosRealizados)
        assertEquals(4, registro.estado.value.pedidos.size)
    }

    @Test fun consultaRecibeProductosDelModelo() = runTest {
        val consulta = ConsultaViewModel(RepositorioPizzeriaMemoria())
        runCurrent()
        assertEquals(2, consulta.estado.value.productos.size)
        assertTrue(consulta.estado.value.productos.first().ingredientes.isNotEmpty())
    }

    @Test fun navegacionMantieneEstadosDeCarga() = runTest {
        val principal = MainViewModel(RepositorioPizzeriaMemoria())
        advanceUntilIdle()
        principal.navegar(Seccion.PEDIDOS)
        assertEquals(true, principal.estado.value.cargando)
        advanceUntilIdle()
        assertEquals(Seccion.PEDIDOS, principal.estado.value.seccion)
        assertEquals(false, principal.estado.value.cargando)
    }

    @Test fun procesamientoDePedidoNotificaVistaEInventario() = runTest {
        val repo = RepositorioPizzeriaMemoria()
        val registro = RegistroViewModel(repo)
        runCurrent()
        registro.procesarPedido(0)
        runCurrent()
        assertEquals("En preparación", registro.estado.value.pedidos.first().estado)
        assertEquals(7, registro.estado.value.inventario["Masa"])
        assertEquals(1, registro.estado.value.inventario["Pepperoni"])
        registro.procesarPedido(0)
        assertTrue(registro.estado.value.aviso.contains("ya fue procesado"))
        assertEquals(7, registro.estado.value.inventario["Masa"])
    }
}