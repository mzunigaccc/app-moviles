package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repositorio.PizzeriaRepositorio

/** Inyección manual: evita introducir un framework solo para tres ViewModels. */
class PizzeriaViewModelFactory(private val repositorio: PizzeriaRepositorio) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MainViewModel::class.java -> MainViewModel(repositorio)
        RegistroViewModel::class.java -> RegistroViewModel(repositorio)
        ConsultaViewModel::class.java -> ConsultaViewModel(repositorio)
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}