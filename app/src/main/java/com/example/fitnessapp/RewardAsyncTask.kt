package com.example.fitnessapp

import android.os.AsyncTask

// Tham số 1 (Int): Số bước chân đầu vào
// Tham số 2 (Void): Cập nhật tiến trình (không dùng)
// Tham số 3 (Pair): Kết quả trả về gồm Calo (Double) và Điểm thưởng (Int)
@Suppress("DEPRECATION")
class RewardAsyncTask(private val onResult: (Double, Int) -> Unit) : AsyncTask<Int, Void, Pair<Double, Int>>() {

    override fun doInBackground(vararg params: Int?): Pair<Double, Int> {
        val steps = params[0] ?: 0

        // Giả lập tính toán mất thời gian ở dưới nền
        Thread.sleep(500)

        // Công thức tính toán
        val calories = steps * 0.04
        val points = steps / 100

        return Pair(calories, points)
    }

    override fun onPostExecute(result: Pair<Double, Int>) {
        super.onPostExecute(result)
        // Trả kết quả về UI Thread để hiển thị
        onResult(result.first, result.second)
    }
}