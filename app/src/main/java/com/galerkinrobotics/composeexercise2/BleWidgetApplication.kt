package com.galerkinrobotics.composeexercise2

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

// @HiltAndroidApp → Hilt'e "bu projenin uygulama sınıfı bu" diyoruz.
// Hilt bu annotation'ı görünce derleme zamanında DI altyapısını oluşturur.
// Bu annotation OLMADAN Hilt hiçbir yerde çalışmaz.
@HiltAndroidApp
class BleWidgetApplication : Application() {

    override fun onCreate() {
        super.onCreate()

    }
}