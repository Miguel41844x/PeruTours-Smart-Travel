package com.example.perutours

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.perutours.di.appModule
import com.example.perutours.service.PeruToursApplicationChannels
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PeruToursApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        if (!BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }

        startKoin {
            androidContext(this@PeruToursApplication)
            modules(appModule)
        }

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "perutours_fcm_quotations"
            val channelName = "Cotizaciones PeruTours"
            val channelDescription = "Notificaciones de nuevas cotizaciones de viaje listas"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = channelDescription
                enableVibration(true)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)

            val tripChannel = NotificationChannel(
                PeruToursApplicationChannels.TRIP_REMINDERS,
                "Recordatorios de viaje",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos para preparar una salida y revisar el itinerario"
                enableVibration(true)
            }
            notificationManager?.createNotificationChannel(tripChannel)
        }
    }
}
