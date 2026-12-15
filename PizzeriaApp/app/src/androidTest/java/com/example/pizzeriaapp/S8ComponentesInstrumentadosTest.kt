package com.example.pizzeriaapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class S8ComponentesInstrumentadosTest {

    private val contexto
        get() = InstrumentationRegistry.getInstrumentation()
            .targetContext

    @Test
    fun consultaPedidosMedianteContentProvider() {
        val cursor = contexto.contentResolver.query(
            PedidosProvider.URI_PEDIDOS,
            null,
            null,
            null,
            null
        )

        assertNotNull(cursor)

        cursor!!.use {
            assertTrue("Debe haber pedidos", it.count >= 3)

            assertTrue(
                it.getColumnIndex("cliente") >= 0
            )

            assertTrue(
                it.getColumnIndex("estado") >= 0
            )
        }
    }

    @Test
    fun exportaPedidosComoCsv() {
        val archivo = contexto.contentResolver.openInputStream(
            PedidosProvider.URI_CSV
        )

        assertNotNull(archivo)

        val contenido = archivo!!.bufferedReader(
            Charsets.UTF_8
        ).use {
            it.readText()
        }

        assertTrue(
            contenido.startsWith(
                "pedido,cliente,estado,cantidad,total"
            )
        )

        assertTrue(contenido.contains("Camila"))
        assertTrue(contenido.lines().size >= 4)
    }
}