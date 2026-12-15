package com.example.pizzeriaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

class NuevoPedidoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PizzeriaAppTheme {
                FormularioPedido(
                    onGuardar = { cliente, producto, cantidad ->
                        try {
                            SesionPizzeria.repositorio.registrarPedido(
                                cliente,
                                producto,
                                cantidad
                            )

                            Toast.makeText(
                                this,
                                "Pedido registrado",
                                Toast.LENGTH_SHORT
                            ).show()

                            finish()
                        } catch (error: IllegalArgumentException) {
                            Toast.makeText(
                                this,
                                error.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    onCerrar = { finish() }
                )
            }
        }
    }
}

@Composable
private fun FormularioPedido(
    onGuardar: (Int, Int, Int) -> Unit,
    onCerrar: () -> Unit
) {
    val datos = remember {
        SesionPizzeria.repositorio.consultar()
    }

    var clienteIndice by remember { mutableIntStateOf(0) }
    var productoIndice by remember { mutableIntStateOf(0) }
    var cantidadTexto by remember { mutableStateOf("1") }

    val cantidad = cantidadTexto.toIntOrNull()
    val cantidadValida = cantidad != null && cantidad in 1..10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Crear pedido",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Selecciona un cliente",
            style = MaterialTheme.typography.titleMedium
        )

        datos.clientes.forEachIndexed { indice, cliente ->
            Button(
                onClick = { clienteIndice = indice },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "${if (clienteIndice == indice) "[X] " else ""}${cliente.nombre}"
                )
            }
        }

        Text(
            "Selecciona una pizza",
            style = MaterialTheme.typography.titleMedium
        )

        datos.productos.forEachIndexed { indice, producto ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { productoIndice = indice },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "${if (productoIndice == indice) "[X] " else ""}${producto.nombre}"
                    )
                }
            }
        }

        OutlinedTextField(
            value = cantidadTexto,
            onValueChange = {
                cantidadTexto = it.filter(Char::isDigit).take(2)
            },
            label = {
                Text("Cantidad de pizzas (1 a 10)")
            },
            singleLine = true,
            isError = cantidadTexto.isNotEmpty() && !cantidadValida,
            supportingText = {
                if (!cantidadValida) {
                    Text("Ingresa un numero entre 1 y 10.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onGuardar(
                    clienteIndice,
                    productoIndice,
                    cantidad!!
                )
            },
            enabled = cantidadValida &&
                datos.clientes.isNotEmpty() &&
                datos.productos.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirmar pedido")
        }

        Button(
            onClick = onCerrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}