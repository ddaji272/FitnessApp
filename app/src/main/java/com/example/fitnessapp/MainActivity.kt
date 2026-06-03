package com.example.fitnessapp

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- THÊM 2 DÒNG IMPORT NÀY ĐỂ KẾT NỐI ĐỒNG HỒ ---
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

class MainActivity : AppCompatActivity() {

    private lateinit var tvStepCount: TextView
    private lateinit var tvCalories: TextView
    private lateinit var tvAiAdvice: TextView
    private lateinit var progressBarSteps: ProgressBar
    private lateinit var btnGetAiAdvice: Button

    private var boundService: BoundStepService? = null
    private var isBound = false
    private var currentStepsGlobal = 0
    private var currentCaloriesGlobal = 0.0
    private var currentPointsGlobal = 0

    // Khởi tạo Gemini AI Model với systemInstruction
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = com.example.fitnessapp.BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text("Hãy đóng vai một huấn luyện viên thể hình cá nhân. Dựa trên số bước chân, calo và điểm số, hãy đưa ra 1 lời khuyên ngắn gọn (dưới 3 câu) để tạo động lực và gợi ý bài tập tiếp theo.")
        }
    )

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as BoundStepService.LocalBinder
            boundService = binder.getService()
            isBound = true
            Toast.makeText(this@MainActivity, "Đã kết nối dữ liệu", Toast.LENGTH_SHORT).show()
            startUpdatingUI()
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            isBound = false
            boundService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- GỌI HÀM XIN QUYỀN NGAY KHI MỞ APP ---
        checkAndRequestPermissions()

        tvStepCount = findViewById(R.id.tvStepCount)
        tvCalories = findViewById(R.id.tvCalories)
        tvAiAdvice = findViewById(R.id.tvAiAdvice)
        progressBarSteps = findViewById(R.id.progressBarSteps)
        btnGetAiAdvice = findViewById(R.id.btnGetAiAdvice)

        findViewById<Button>(R.id.btnBackground).setOnClickListener {
            startService(Intent(this, BackgroundStepService::class.java))
        }

        findViewById<Button>(R.id.btnForeground).setOnClickListener {
            ContextCompat.startForegroundService(this, Intent(this, ForegroundStepService::class.java))
        }

        findViewById<Button>(R.id.btnBind).setOnClickListener {
            bindService(Intent(this, BoundStepService::class.java), connection, Context.BIND_AUTO_CREATE)
        }

        btnGetAiAdvice.setOnClickListener {
            getAdviceFromGemini()
        }
    }

    // --- HÀM KIỂM TRA VÀ HIỆN BẢNG XIN QUYỀN ---
    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val notGranted = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted.toTypedArray(), 100)
        }
    }

    private fun startUpdatingUI() {
        lifecycleScope.launch {
            while (isBound) {
                boundService?.let { service ->
                    currentStepsGlobal = service.getCurrentStepCount()

                    // Cập nhật Progress Bar và Text
                    progressBarSteps.progress = currentStepsGlobal
                    tvStepCount.text = "Số bước: $currentStepsGlobal / 10,000"

                    // Gọi AsyncTask tính calo
                    RewardAsyncTask { calories, points ->
                        currentCaloriesGlobal = calories
                        currentPointsGlobal = points
                        val formattedCal = String.format("%.2f", calories)
                        tvCalories.text = "🔥 Calo: $formattedCal kcal | 🏆 Điểm: $points"

                        // --- ĐÃ THÊM LỆNH GỌI HÀM ĐỂ BẮN DỮ LIỆU SANG ĐỒNG HỒ ---
                        sendDataToWatch(currentStepsGlobal, calories, points)

                    }.execute(currentStepsGlobal)
                }
                delay(1000)
            }
        }
    }

    private fun getAdviceFromGemini() {
        tvAiAdvice.text = "AI Coach: Đang suy nghĩ..."
        btnGetAiAdvice.isEnabled = false

        lifecycleScope.launch {
            try {
                val prompt = "Hôm nay tôi đã đi được $currentStepsGlobal bước, đốt cháy ${String.format("%.2f", currentCaloriesGlobal)} calo và đạt $currentPointsGlobal điểm thưởng. Hãy cho tôi lời khuyên."
                val response = generativeModel.generateContent(prompt)
                tvAiAdvice.text = "AI Coach: ${response.text}"
            } catch (e: Exception) {
                tvAiAdvice.text = "AI Coach: Lỗi kết nối API. Vui lòng kiểm tra lại API Key."
            } finally {
                btnGetAiAdvice.isEnabled = true
            }
        }
    }

    // --- ĐÃ THÊM HÀM ĐÓNG GÓI VÀ BẮN DỮ LIỆU ---
    private fun sendDataToWatch(steps: Int, calories: Double, points: Int) {
        val putDataReq = PutDataMapRequest.create("/fitness_data").run {
            dataMap.putInt("steps", steps)
            dataMap.putDouble("calories", calories)
            dataMap.putInt("points", points)
            // Gắn timestamp để máy hiểu đây là dữ liệu mới
            dataMap.putLong("timestamp", System.currentTimeMillis())
            asPutDataRequest()
        }
        Wearable.getDataClient(this).putDataItem(putDataReq)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}