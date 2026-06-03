package com.example.fitnessapp

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.example.fitnessapp.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class BoundStepService : Service() {

    // Tạo một Binder cục bộ để Activity có thể bám vào
    private val binder = LocalBinder()

    // Khai báo Database và CoroutineScope
    private lateinit var db: AppDatabase
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())

    // Biến lưu trữ số bước hiện tại
    private var currentSteps: Int = 0

    // Class con này sẽ nắm giữ instance của BoundStepService
    inner class LocalBinder : Binder() {
        fun getService(): BoundStepService = this@BoundStepService
    }

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.getDatabase(this)

        // Lắng nghe sự thay đổi tổng số bước từ Room Database theo thời gian thực
        serviceScope.launch {
            db.stepDao().getTotalSteps().collect { steps ->
                currentSteps = steps ?: 0
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        // Khi Activity gọi bindService(), trả về cái binder này
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        // Gọi khi Activity ngắt kết nối (unbindService)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel() // Hủy lắng nghe để tránh rò rỉ bộ nhớ
    }

    // CÁC HÀM CUNG CẤP CHO ACTIVITY

    // Trả về số bước chân hiện tại đã được đồng bộ từ Database
    fun getCurrentStepCount(): Int {
        return currentSteps
    }

    // Tính calo dựa trên số bước (công thức: số bước * 0.04)
    fun getCaloriesBurned(): Double {
        return currentSteps * 0.04
    }
}