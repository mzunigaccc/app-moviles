package com.example.pizzeriaapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class EntregaService : Service() {

    companion object {
        const val EXTRA_INDICE = "indice_pedido"
        const val CANAL = "pizzeria_entregas"
        private const val ID_SERVICIO = 1800
        private const val DEMORA_MS = 15000L
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        val indice = intent?.getIntExtra(EXTRA_INDICE, -1) ?: -1
        val pedido = SesionPizzeria.repositorio.consultar()
            .pedidos.getOrNull(indice)

        if (pedido == null || pedido.estado != "En camino") {
            Log.w("S8Servicio", "Pedido no valido: $indice")
            stopSelf(startId)
            return START_NOT_STICKY
        }

        crearCanal()

        val cliente = pedido.cliente.nombre

        val avisoInicial = notificacion(
            "Pedido en camino",
            "El pedido de $cliente esta en reparto.",
            permanente = true
        )

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                ID_SERVICIO,
                avisoInicial,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
            )
        } else {
            startForeground(ID_SERVICIO, avisoInicial)
        }

        Log.i("S8Servicio", "EN_CAMINO indice=$indice")

        handler.postDelayed({
            val actual = SesionPizzeria.repositorio.consultar()
                .pedidos.getOrNull(indice)

            if (actual?.estado == "En camino") {
                SesionPizzeria.repositorio.actualizarEstado(
                    indice,
                    "Entregado"
                )
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.notify(
                1900 + indice,
                notificacion(
                    "Pedido entregado",
                    "El pedido de $cliente llego a destino.",
                    permanente = false
                )
            )

            Log.i("S8Servicio", "ENTREGADO indice=$indice")

            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
        }, DEMORA_MS)

        return START_NOT_STICKY
    }

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL,
                "Estado de entregas",
                NotificationManager.IMPORTANCE_HIGH
            )

            getSystemService(
                NotificationManager::class.java
            ).createNotificationChannel(canal)
        }
    }

    private fun notificacion(
        titulo: String,
        mensaje: String,
        permanente: Boolean
    ): Notification {
        val destino = Intent(this, SeguimientoActivity::class.java)

        val pendiente = PendingIntent.getActivity(
            this,
            0,
            destino,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            Notification.Builder(this, CANAL)
        } else {
            Notification.Builder(this)
        }

        return builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setContentIntent(pendiente)
            .setOngoing(permanente)
            .setAutoCancel(!permanente)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}