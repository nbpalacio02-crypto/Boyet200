package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val accountNumber: String,
    val amount: Double,
    val dueDate: String,
    val status: String, // "UNPAID" or "PAID"
    val month: String,
    val servicePeriod: String, // e.g., "May 15 - Jun 15"
    val paymentTimestamp: Long = 0L
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val type: String, // "ANNOUNCEMENT" or "PROMO"
    val timestamp: Long = System.currentTimeMillis(),
    val discountRate: Double = 0.0, // e.g., 10.0 for 10%
    val expiryDate: String = ""
)

@Entity(tableName = "concerns")
data class ConcernEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val accountNumber: String,
    val category: String, // "Billing", "Connectivity", "Hardware", "Others"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // "PENDING" or "RESOLVED"
    val adminReply: String = ""
)
