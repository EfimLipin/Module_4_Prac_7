package com.example.module4_7

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import kotlin.random.Random

class RandomNumberService : Service() {

    companion object {
        private const val TAG = "RandomNumberService"
        private const val INTERVAL_MS = 1000L
    }

    private val binder = RandomNumberBinder()
    private val handler = Handler(Looper.getMainLooper())
    private var onNumberGeneratedListener: OnNumberGeneratedListener? = null
    private var isGenerating = false

    interface OnNumberGeneratedListener {
        fun onNumberGenerated(number: Int)
    }

    inner class RandomNumberBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    private val generateRunnable = object : Runnable {
        override fun run() {
            if (isGenerating) {
                val randomNumber = Random.nextInt(0, 101)
                Log.d(TAG, "Generated number: $randomNumber")
                onNumberGeneratedListener?.onNumberGenerated(randomNumber)
                handler.postDelayed(this, INTERVAL_MS)
            }
        }
    }

    override fun onBind(intent: Intent): IBinder {
        Log.d(TAG, "onBind: Клиент привязался")
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind: Все клиенты отвязались")
        stopGenerating()
        return false
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Сервис создан")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Сервис уничтожен")
        stopGenerating()
    }

    fun setOnNumberGeneratedListener(listener: OnNumberGeneratedListener?) {
        this.onNumberGeneratedListener = listener
    }

    fun startGenerating() {
        if (!isGenerating) {
            isGenerating = true
            Log.d(TAG, "startGenerating: Генерация запущена")
            handler.post(generateRunnable)
        }
    }

    fun stopGenerating() {
        isGenerating = false
        handler.removeCallbacks(generateRunnable)
        Log.d(TAG, "stopGenerating: Генерация остановлена")
    }
}
