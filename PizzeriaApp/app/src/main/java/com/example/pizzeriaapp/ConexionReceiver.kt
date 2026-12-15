package com.example.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log

class ConexionReceiver(
    private val alActualizar: (String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (
            intent.action == ConnectivityManager.CONNECTIVITY_ACTION
        ) {
            revisar(context)
        }
    }

    fun revisar(context: Context) {
        val gestor = context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

        val capacidades = gestor.getNetworkCapabilities(
            gestor.activeNetwork
        )

        val estado = when {
            capacidades == null -> "Sin conexion"

            capacidades.hasTransport(
                NetworkCapabilities.TRANSPORT_WIFI
            ) -> "Wi-Fi conectado; pedidos disponibles localmente"

            else -> "Conexion disponible por otra red"
        }

        alActualizar(estado)
        Log.i("S8Receiver", estado)
    }
}