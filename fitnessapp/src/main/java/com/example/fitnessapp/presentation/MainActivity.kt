package com.example.fitnessapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
// --- THÊM DÒNG NÀY ĐỂ GỌI MÀU CHO VÒNG TRÒN WEAR OS ---
import androidx.wear.compose.material3.ProgressIndicatorDefaults

import com.example.fitnessapp.presentation.theme.FitnessappTheme
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable

class MainActivity : ComponentActivity(), DataClient.OnDataChangedListener {

    private var stepsState = mutableStateOf(0)
    private var caloriesState = mutableStateOf(0.0)
    private var pointsState = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitnessappTheme {
                WearApp(
                    steps = stepsState.value,
                    calories = caloriesState.value,
                    points = pointsState.value
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Wearable.getDataClient(this).addListener(this)
    }

    override fun onPause() {
        super.onPause()
        Wearable.getDataClient(this).removeListener(this)
    }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        for (event in dataEvents) {
            if (event.dataItem.uri.path == "/fitness_data") {
                val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap

                stepsState.value = dataMap.getInt("steps")
                caloriesState.value = dataMap.getDouble("calories")
                pointsState.value = dataMap.getInt("points")
            }
        }
    }
}

@Composable
fun WearApp(steps: Int, calories: Double, points: Int) {
    val progress = (steps.toFloat() / 10000f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Vòng tròn tiến độ
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(0.85f),
            strokeWidth = 6.dp,
            // --- ĐÃ SỬA CÚ PHÁP MÀU CHUẨN CỦA WEAR OS MATERIAL 3 ---
            colors = ProgressIndicatorDefaults.colors(
                indicatorColor = Color(0xFF00E676),
                trackColor = Color.DarkGray
            )
        )

        // Các con số hiển thị
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "👣 Bước",
                fontSize = 12.sp,
                color = Color.LightGray
            )
            Text(
                text = "$steps",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "🔥 ${String.format("%.1f", calories)} kcal",
                fontSize = 12.sp,
                color = Color(0xFFFF9800)
            )
            Text(
                text = "🏆 $points đ",
                fontSize = 12.sp,
                color = Color(0xFFFFD700)
            )
        }
    }
}