package com.example.sdktesting

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val CHANNEL = "com.example.navigation_sdk/config"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Print config
        Log.d("MainActivity", "API_KEY = ${BuildConfig.API_KEY}")
        Log.d("MainActivity", "VENUE_NAME = ${BuildConfig.VENUE_NAME}")

        val flutterEngine = FlutterEngine(this)

        // Cache engine first
        FlutterEngineCache
            .getInstance()
            .put("my_engine_id", flutterEngine)

        // MethodChannel setup
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setMethodCallHandler { call, result ->
                when (call.method) {

                    "getApiKey" -> {
                        Log.d("MethodChannel", "Returning API_KEY: ${BuildConfig.API_KEY}")
                        result.success(BuildConfig.API_KEY)
                    }

                    "getVenueName" -> {
                        Log.d("MethodChannel", "Returning VENUE_NAME: ${BuildConfig.VENUE_NAME}")
                        result.success(BuildConfig.VENUE_NAME)
                    }

                    "getConfig" -> {
                        val config = mapOf(
                            "apiKey" to BuildConfig.API_KEY,
                            "venueName" to BuildConfig.VENUE_NAME,
                            "landMarkId" to "68c80f8a3d633649319e0a4a"
                        )
                        Log.d("MethodChannel", "Returning config map: $config")
                        result.success(config)
                    }

                    else -> result.notImplemented()
                }
            }

        // Start Dart code
        flutterEngine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint.createDefault()
        )

        // ⭐ Launch FlutterActivity AFTER onCreate completes
        lifecycleScope.launch(Dispatchers.Main) {
            delay(150)  // Minimal safe delay (UI frame)
            val intent = FlutterActivity
                .withCachedEngine("my_engine_id")
                .build(this@MainActivity)
            startActivity(intent)
            finish()
        }
    }
}
