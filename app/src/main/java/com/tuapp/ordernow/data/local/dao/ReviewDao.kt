package com.tuapp.ordernow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.tuapp.ordernow.data.local.entity.ReviewEntity

@Dao
interface ReviewDao {
    @Insert
    suspend fun insert(review: ReviewEntity)

    @Query("SELECT COUNT(*) FROM reviews WHERE orderId = :orderId")
    suspend fun countForOrder(orderId: Long): Int
}