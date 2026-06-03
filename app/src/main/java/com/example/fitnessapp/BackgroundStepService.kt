package com.example.fitnessapp

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.fitnessapp.database.AppDatabase
import com.example.fitnessapp.database.StepEntity
import kotlinx.coroutines.*

class BackgroundStepService : Service() {

    // Tạo một CoroutineScope riêng biệt gắn với vòng đời của Service
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var isRunning = false
    private var simulatedSteps = 0

    // Khai báo biến database
    private lateinit var db: AppDatabase

    override fun onCreate() {
        super.onCreate()
        // Khởi tạo instance của Room Database tại đây
        db = AppDatabase.getDatabase(this)
        Log.d("BackgroundStepService", "Service & Database đã được khởi tạo")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            Log.d("BackgroundStepService", "Bắt đầu tiến trình đếm bước ngầm...")

            // Khởi chạy Coroutine để thực hiện tác vụ bất đồng bộ theo yêu cầu Lab 5 [cite: 179]
            serviceScope.launch {
                while (isRunning) {
                    // Giả lập người dùng đi được 15 đến 30 bước mỗi chu kỳ
                    val newSteps = (15..30).random()
                    simulatedSteps += newSteps

                    // Ghi log tiến độ công việc [cite: 175]
                    Log.d("BackgroundStepService", "Đã ghi nhận: $simulatedSteps bước chân")

                    // Gọi DAO của Room Database để lưu biến vào bộ nhớ máy [cite: 215]
                    db.stepDao().insertStep(StepEntity(steps = newSteps))

                    // Tạm dừng 5 giây trước khi thực hiện lần đếm tiếp theo (tránh vắt kiệt CPU)
                    delay(5000)
                }
            }
        }

        // START_STICKY đảm bảo hệ điều hành sẽ tự động gọi lại service nếu nó bị kill do thiếu RAM
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        // Unbounded service nên không cho phép kết nối trực tiếp [cite: 101-122]
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        // Dọn dẹp tài nguyên
        isRunning = false
        serviceScope.cancel() // Hủy toàn bộ tiến trình ngầm để tránh rò rỉ bộ nhớ (Memory Leak)
        Log.d("BackgroundStepService", "Service đã bị hủy an toàn")
    }
}