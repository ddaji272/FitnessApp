package com.example.fitnessapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepDao {
    // Đã xóa từ khóa "suspend" để vượt qua lỗi biên dịch của KSP
    @Insert
    fun insertStep(step: StepEntity)

    // Lấy tổng số bước chân (dùng Flow để tự động cập nhật UI khi có dữ liệu mới)
    @Query("SELECT SUM(steps) FROM step_table")
    fun getTotalSteps(): Flow<Int?>
}