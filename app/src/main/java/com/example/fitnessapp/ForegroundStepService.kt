package com.example.fitnessapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class ForegroundStepService : Service() {

    private val CHANNEL_ID = "FitnessForegroundChannel"

    override fun onCreate() {
        super.onCreate()
        // Tạo Channel cho Notification ngay khi Service được khởi tạo
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Tạo notification với đếm bước và câu quote động lực
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Đang theo dõi bước chân")
            .setContentText("Keep going! Mỗi bước đi là một thành tựu.")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Icon mặc định của project
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        // Gọi hàm startForeground để hiển thị thông báo và giữ Service chạy nổi
        startForeground(1, notification)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        // Trả về null vì chúng ta dùng startService, không dùng bindService cho class này
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        // Bắt buộc phải tạo Channel từ Android 8.0 (Oreo) trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Fitness Tracker Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }
}