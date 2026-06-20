package com.example.data.local

import androidx.room.*
import com.example.data.model.BillEntity
import com.example.data.model.ConcernEntity
import com.example.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY dueDate DESC")
    fun getAllBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE id = :id")
    fun getBillById(id: Int): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE accountNumber = :accountNumber ORDER BY dueDate DESC")
    fun getBillsByAccount(accountNumber: String): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity): Long

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Delete
    suspend fun deleteBill(bill: BillEntity)

    @Query("DELETE FROM bills")
    suspend fun deleteAllBills()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Update
    suspend fun updateNotification(notification: NotificationEntity)

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    @Query("DELETE FROM notifications")
    suspend fun deleteAllNotifications()
}

@Dao
interface ConcernDao {
    @Query("SELECT * FROM concerns ORDER BY timestamp DESC")
    fun getAllConcerns(): Flow<List<ConcernEntity>>

    @Query("SELECT * FROM concerns WHERE accountNumber = :accountNumber ORDER BY timestamp DESC")
    fun getConcernsByAccount(accountNumber: String): Flow<List<ConcernEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConcern(concern: ConcernEntity): Long

    @Update
    suspend fun updateConcern(concern: ConcernEntity)

    @Delete
    suspend fun deleteConcern(concern: ConcernEntity)

    @Query("DELETE FROM concerns")
    suspend fun deleteAllConcerns()
}
