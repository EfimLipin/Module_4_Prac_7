package com.example.module_4_prac_7

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.module4_7.R
import com.example.module4_7.RandomNumberService
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity(), RandomNumberService.OnNumberGeneratedListener {

    private lateinit var tvRandomNumber: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnConnect: MaterialButton
    private lateinit var btnDisconnect: MaterialButton
    private var randomNumberService: RandomNumberService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RandomNumberService.RandomNumberBinder
            randomNumberService = binder.getService()
            isBound = true
            randomNumberService?.setOnNumberGeneratedListener(this@MainActivity)
            randomNumberService?.startGenerating()

            updateUI(true)
            Toast.makeText(
                this@MainActivity,
                R.string.service_connected,
                Toast.LENGTH_SHORT
            ).show()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            randomNumberService = null
            isBound = false
            updateUI(false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        tvRandomNumber = findViewById(R.id.tvRandomNumber)
        tvStatus = findViewById(R.id.tvStatus)
        btnConnect = findViewById(R.id.btnConnect)
        btnDisconnect = findViewById(R.id.btnDisconnect)
    }

    private fun setupClickListeners() {
        btnConnect.setOnClickListener {
            bindToService()
        }

        btnDisconnect.setOnClickListener {
            unbindFromService()
        }
    }

    private fun bindToService() {
        if (!isBound) {
            val intent = Intent(this, RandomNumberService::class.java)
            bindService(intent, serviceConnection, BIND_AUTO_CREATE)
        }
    }

    private fun unbindFromService() {
        if (isBound) {
            randomNumberService?.stopGenerating()

            randomNumberService?.setOnNumberGeneratedListener(null)

            unbindService(serviceConnection)

            randomNumberService = null
            isBound = false

            updateUI(false)
            Toast.makeText(this, R.string.service_disconnected, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNumberGenerated(number: Int) {
        tvRandomNumber.text = number.toString()
    }

    private fun updateUI(connected: Boolean) {
        btnConnect.isEnabled = !connected
        btnDisconnect.isEnabled = connected

        if (connected) {
            tvStatus.text = getString(R.string.service_connected)
            tvStatus.setTextColor(getColor(R.color.teal_500))
        } else {
            tvStatus.text = getString(R.string.not_connected)
            tvStatus.setTextColor(getColor(R.color.gray))
            tvRandomNumber.text = "-"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            randomNumberService?.stopGenerating()
            randomNumberService?.setOnNumberGeneratedListener(null)
            unbindService(serviceConnection)
            isBound = false
        }
    }
}
