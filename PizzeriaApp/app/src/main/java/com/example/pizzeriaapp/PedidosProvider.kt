package com.example.pizzeriaapp

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.FileNotFoundException

class PedidosProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.pizzeriaapp.pedidos"

        val URI_PEDIDOS: Uri =
            Uri.parse("content://$AUTHORITY/pedidos")

        val URI_CSV: Uri =
            Uri.parse("content://$AUTHORITY/export/pedidos.csv")
    }

    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? =
        when (uri.path) {
            "/pedidos" ->
                "vnd.android.cursor.dir/vnd.pizzeria.pedido"
            "/export/pedidos.csv" -> "text/csv"
            else -> null
        }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        require(uri.path == "/pedidos") {
            "Ruta de consulta no reconocida"
        }

        val cursor = MatrixCursor(
            arrayOf("_id", "cliente", "estado", "cantidad", "total")
        )

        val pedidos = SesionPizzeria.repositorio.consultar().pedidos

        pedidos.forEachIndexed { indice, pedido ->
            cursor.addRow(
                arrayOf(
                    indice + 1,
                    pedido.cliente.nombre,
                    pedido.estado,
                    pedido.calcularCantidadPizzas(),
                    pedido.calcularTotal()
                )
            )
        }

        Log.i("S8Provider", "CONSULTA filas=${cursor.count}")

        return cursor
    }

    override fun openFile(
        uri: Uri,
        mode: String
    ): ParcelFileDescriptor {
        if (uri.path != "/export/pedidos.csv" || mode != "r") {
            throw FileNotFoundException("Archivo no disponible")
        }

        val pedidos = SesionPizzeria.repositorio.consultar().pedidos
        val tuberia = ParcelFileDescriptor.createPipe()

        Thread {
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(
                    tuberia[1]
                ).bufferedWriter(Charsets.UTF_8).use { escritor ->
                    escritor.write(
                        "pedido,cliente,estado,cantidad,total\n"
                    )

                    pedidos.forEachIndexed { indice, pedido ->
                        val nombre = csv(pedido.cliente.nombre)
                        val estado = csv(pedido.estado)

                        escritor.write(
                            "${indice + 1},$nombre,$estado," +
                            "${pedido.calcularCantidadPizzas()}," +
                            "${pedido.calcularTotal()}\n"
                        )
                    }
                }

                Log.i(
                    "S8Provider",
                    "CSV_EXPORTADO filas=${pedidos.size}"
                )
            } catch (error: Exception) {
                Log.e("S8Provider", "Error exportando CSV", error)
            }
        }.start()

        return tuberia[0]
    }

    private fun csv(valor: String): String =
        "\"" + valor.replace("\"", "\"\"") + "\""

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? = throw UnsupportedOperationException(
        "Solo lectura"
    )

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException(
        "Solo lectura"
    )

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException(
        "Solo lectura"
    )
}