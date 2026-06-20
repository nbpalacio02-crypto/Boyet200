package com.example.data.repository

import com.example.data.local.BillDao
import com.example.data.local.ConcernDao
import com.example.data.local.NotificationDao
import com.example.data.model.BillEntity
import com.example.data.model.ConcernEntity
import com.example.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val billDao: BillDao,
    private val notificationDao: NotificationDao,
    private val concernDao: ConcernDao
) {
    // Bills API
    val allBills: Flow<List<BillEntity>> = billDao.getAllBills()

    fun getBillsByAccount(accountNumber: String): Flow<List<BillEntity>> =
        billDao.getBillsByAccount(accountNumber)

    suspend fun insertBill(bill: BillEntity): Long =
        billDao.insertBill(bill)

    suspend fun updateBill(bill: BillEntity) =
        billDao.updateBill(bill)

    suspend fun deleteBill(bill: BillEntity) =
        billDao.deleteBill(bill)

    suspend fun deleteAllBills() =
        billDao.deleteAllBills()


    // Notifications & Promos API
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()

    suspend fun insertNotification(notification: NotificationEntity): Long =
        notificationDao.insertNotification(notification)

    suspend fun updateNotification(notification: NotificationEntity) =
        notificationDao.updateNotification(notification)

    suspend fun deleteNotification(notification: NotificationEntity) =
        notificationDao.deleteNotification(notification)

    suspend fun deleteAllNotifications() =
        notificationDao.deleteAllNotifications()


    // Concerns API
    val allConcerns: Flow<List<ConcernEntity>> = concernDao.getAllConcerns()

    fun getConcernsByAccount(accountNumber: String): Flow<List<ConcernEntity>> =
        concernDao.getConcernsByAccount(accountNumber)

    suspend fun insertConcern(concern: ConcernEntity): Long =
        concernDao.insertConcern(concern)

    suspend fun updateConcern(concern: ConcernEntity) =
        concernDao.updateConcern(concern)

    suspend fun deleteConcern(concern: ConcernEntity) =
        concernDao.deleteConcern(concern)

    suspend fun deleteAllConcerns() =
        concernDao.deleteAllConcerns()
}
