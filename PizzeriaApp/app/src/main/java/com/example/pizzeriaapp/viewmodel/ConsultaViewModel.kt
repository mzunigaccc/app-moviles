package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import repositorio.PizzeriaRepositorio

/** Consulta el catálogo; no modifica listas ni contiene reglas de venta. */
class ConsultaViewModel(private val repositorio: PizzeriaRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoConsulta())
    val estado: StateFlow<EstadoConsulta> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.instantaneas.collect { datos ->
                _estado.value = EstadoConsulta(
                    productos = datos.productos.map { producto ->
                        ProductoUi(
                            nombre = producto.nombre,
                            precio = producto.precio,
                            ingredientes = producto.ingredientes.keys.toList()
                        )
                    }
                )
            }
        }
    }
}