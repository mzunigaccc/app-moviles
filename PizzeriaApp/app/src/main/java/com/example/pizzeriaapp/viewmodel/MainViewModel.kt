package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import repositorio.InstantaneaPizzeria
import repositorio.PizzeriaRepositorio

/** Solo coordina navegación y resumen; no altera pedidos ni inventario. */
class MainViewModel(private val repositorio: PizzeriaRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoMain())
    val estado: StateFlow<EstadoMain> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.instantaneas.collect { datos ->
                _estado.update { it.copy(resumen = datos.aResumenUi()) }
            }
        }
        viewModelScope.launch {
            // Breve espera para hacer visible el indicador inicial de S6.
            delay(600)
            _estado.update { it.copy(cargando = false, aviso = "Datos iniciales cargados.") }
        }
    }

    fun navegar(destino: Seccion) {
        val actual = _estado.value
        if (actual.cargando || actual.seccion == destino) return

        _estado.update { it.copy(cargando = true, mensajeCarga = "Generando resumen...") }
        viewModelScope.launch {
            delay(550)
            _estado.update {
                it.copy(
                    seccion = destino,
                    cargando = false,
                    resumen = repositorio.consultar().aResumenUi(),
                    aviso = "Sección ${destino.name.lowercase()} lista."
                )
            }
        }
    }
}

private fun InstantaneaPizzeria.aResumenUi() = ResumenUi(
    clientesRegistrados = clientes.size,
    pedidosRealizados = pedidos.size,
    ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin clientes"
)