package com.example.remotesmsreader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var urlInput: EditText
    private lateinit var deviceIdInput: EditText
    private lateinit var syncButton: Button

    private val requiredPermissions = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        urlInput = findViewById(R.id.urlInput)
        deviceIdInput = findViewById(R.id.deviceIdInput)
        syncButton = findViewById(R.id.syncButton)

        if (deviceIdInput.text.isNullOrEmpty()) {
            deviceIdInput.setText(UUID.randomUUID().toString())
        }

        checkPermissionUi()

        syncButton.setOnClickListener {
            askPermissionsAndSync()
        }
    }

    private fun hasSmsPermission(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(
                this,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun checkPermissionUi() {
        if (hasSmsPermission()) {
            statusText.text = "SMS permission granted. Sync button dabao."
        } else {
            statusText.text = "Pehle SMS permission do."
        }
    }

    private fun askPermissionsAndSync() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !hasSmsPermission()) {
            ActivityCompat.requestPermissions(
                this,
                requiredPermissions,
                101
            )
        } else {
            uploadAllSms()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101) {
            checkPermissionUi()

            if (hasSmsPermission()) {
                uploadAllSms()
            }
        }
    }

    private fun uploadAllSms() {
        val url = urlInput.text.toString().trim()

        if (url.isEmpty()) {
            statusText.text = "Server URL daalo."
            return
        }

        val deviceId = deviceIdInput.text.toString().trim()

        Thread {
            try {
                val smsList = SmsStorage.getAllSms(this)

                val json = JSONObject()
                json.put("deviceId", deviceId)
                json.put("count", smsList.size)

                val array = JSONArray()
                for (sms in smsList) {
                    val obj = JSONObject()
                    obj.put("address", sms.address)
                    obj.put("body", sms.body)
                    obj.put("dateMillis", sms.dateMillis)
                    array.put(obj)
                }

                json.put("messages", array)

                postToServer(url, json.toString())

                runOnUiThread {
                    statusText.text = "Uploaded ${smsList.size} SMS successfully."
                }

            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }.start()
    }

    private fun postToServer(url: String, body: String) {
        val client = OkHttpClient()

        val requestBody = RequestBody.create(
            MediaType.get("application/json; charset=utf-8"),
            body
        )

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw RuntimeException("HTTP ${response.code}")
            }
        }
    }
}
