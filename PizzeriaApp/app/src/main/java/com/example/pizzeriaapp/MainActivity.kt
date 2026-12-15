package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.ui.PizzeriaAppPantalla
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory
import com.example.pizzeriaapp.viewmodel.RegistroViewModel
import repositorio.PizzeriaRepositorio
import repositorio.RepositorioPizzeriaMemoria

internal object SesionPizzeria {
    val repositorio: PizzeriaRepositorio by lazy {
        RepositorioPizzeriaMemoria()
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (
            intent?.action == Intent.ACTION_VIEW &&
            intent?.data?.scheme == "pizzeriaapp" &&
            intent?.data?.host == "pedido"
        ) {
            android.widget.Toast.makeText(
                this,
                "Enlace de pedido recibido",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        if (
            intent?.action == Intent.ACTION_VIEW &&
            intent?.data?.scheme == "pizzeriaapp" &&
            intent?.data?.host == "pedido"
        ) {
            android.widget.Toast.makeText(
                this,
                "Enlace de pedido recibido",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        val fabrica = PizzeriaViewModelFactory(
            SesionPizzeria.repositorio
        )

        val proveedor = ViewModelProvider(this, fabrica)

        val principal = proveedor[MainViewModel::class.java]
        val registro = proveedor[RegistroViewModel::class.java]
        val consulta = proveedor[ConsultaViewModel::class.java]

        setContent {
            PizzeriaAppTheme {
                PizzeriaAppPantalla(
                    principal,
                    registro,
                    consulta,
                    onNuevoPedido = {
                        startActivity(
                            Intent(this, NuevoPedidoActivity::class.java)
                        )
                    },
                    onSeguimiento = {
                        startActivity(
                            Intent(this, SeguimientoActivity::class.java)
                        )
                    }
                )
            }
        }
    }
}