package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.BillEntity
import com.example.data.model.ConcernEntity
import com.example.data.model.NotificationEntity
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserRole {
    CLIENT, ADMIN
}

data class ClientProfile(
    val name: String,
    val accountNumber: String,
    val contact: String,
    val email: String
)

val CLIENT_PROFILES = listOf(
    ClientProfile("Juan Dela Cruz", "100200451", "+63 917 123 4567", "juan@ezbill.ph"),
    ClientProfile("Maria Clara", "201302844", "+63 908 987 6543", "clara.maria@ezbill.ph"),
    ClientProfile("Pedro Penduko", "777888999", "+63 922 444 8888", "penduko.pedro@ezbill.ph")
)

class EZBillViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(
        database.billDao(),
        database.notificationDao(),
        database.concernDao()
    )

    private val _activeRole = MutableStateFlow(UserRole.CLIENT)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()

    private val _selectedClient = MutableStateFlow(CLIENT_PROFILES[0])
    val selectedClient: StateFlow<ClientProfile> = _selectedClient.asStateFlow()

    // Core States
    val bills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val concerns: StateFlow<List<ConcernEntity>> = repository.allConcerns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered data for the active client
    val clientBills: StateFlow<List<BillEntity>> = combine(bills, _selectedClient) { allBills, client ->
        allBills.filter { it.accountNumber == client.accountNumber }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clientConcerns: StateFlow<List<ConcernEntity>> = combine(concerns, _selectedClient) { allConcerns, client ->
        allConcerns.filter { it.accountNumber == client.accountNumber }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Check if seeding is required
            repository.allBills.first().let { currentBills ->
                if (currentBills.isEmpty()) {
                    seedDefaultData()
                }
            }
        }
    }

    fun setRole(role: UserRole) {
        _activeRole.value = role
    }

    fun selectClient(profile: ClientProfile) {
        _selectedClient.value = profile
    }

    // Bills Functions
    fun addBill(clientName: String, accountNumber: String, amount: Double, month: String, servicePeriod: String, dueDate: String) {
        viewModelScope.launch {
            val newBill = BillEntity(
                clientName = clientName,
                accountNumber = accountNumber,
                amount = amount,
                month = month,
                dueDate = dueDate,
                servicePeriod = servicePeriod,
                status = "UNPAID"
            )
            repository.insertBill(newBill)
        }
    }

    fun payBill(billId: Int) {
        viewModelScope.launch {
            val allBillsList = repository.allBills.first()
            val target = allBillsList.find { it.id == billId }
            if (target != null) {
                val updated = target.copy(
                    status = "PAID",
                    paymentTimestamp = System.currentTimeMillis()
                )
                repository.updateBill(updated)
            }
        }
    }

    // Notifications & Promos
    fun addNotification(title: String, content: String, type: String, discountRate: Double = 0.0, expiryDate: String = "") {
        viewModelScope.launch {
            val newNotification = NotificationEntity(
                title = title,
                content = content,
                type = type,
                discountRate = discountRate,
                expiryDate = expiryDate,
                timestamp = System.currentTimeMillis()
            )
            repository.insertNotification(newNotification)
        }
    }

    fun deleteNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            repository.deleteNotification(notification)
        }
    }

    // Concerns Functions
    fun submitConcern(category: String, message: String) {
        viewModelScope.launch {
            val client = _selectedClient.value
            val newConcern = ConcernEntity(
                clientName = client.name,
                accountNumber = client.accountNumber,
                category = category,
                message = message,
                status = "PENDING",
                timestamp = System.currentTimeMillis()
            )
            repository.insertConcern(newConcern)
        }
    }

    fun resolveConcern(concern: ConcernEntity, reply: String) {
        viewModelScope.launch {
            val updated = concern.copy(
                status = "RESOLVED",
                adminReply = reply
            )
            repository.updateConcern(updated)
        }
    }

    fun deleteConcern(concern: ConcernEntity) {
        viewModelScope.launch {
            repository.deleteConcern(concern)
        }
    }

    // Reset database with mock data for clean sandbox experience
    fun resetDatabase() {
        viewModelScope.launch {
            repository.deleteAllBills()
            repository.deleteAllNotifications()
            repository.deleteAllConcerns()
            seedDefaultData()
        }
    }

    private suspend fun seedDefaultData() {
        // 1. Seed Bills
        repository.insertBill(BillEntity(
            clientName = "Juan Dela Cruz",
            accountNumber = "100200451",
            amount = 3250.00,
            dueDate = "2026-06-25",
            status = "UNPAID",
            month = "June 2026",
            servicePeriod = "May 15 - Jun 15"
        ))
        repository.insertBill(BillEntity(
            clientName = "Juan Dela Cruz",
            accountNumber = "100200451",
            amount = 2800.00,
            dueDate = "2026-05-25",
            status = "PAID",
            month = "May 2026",
            servicePeriod = "Apr 15 - May 15",
            paymentTimestamp = System.currentTimeMillis() - 86400000 * 20 // 20 days ago
        ))
        repository.insertBill(BillEntity(
            clientName = "María Clara",
            accountNumber = "201302844",
            amount = 1890.00,
            dueDate = "2026-06-24",
            status = "UNPAID",
            month = "June 2026",
            servicePeriod = "May 15 - Jun 15"
        ))
        repository.insertBill(BillEntity(
            clientName = "María Clara",
            accountNumber = "201302844",
            amount = 1750.00,
            dueDate = "2026-05-24",
            status = "PAID",
            month = "May 2026",
            servicePeriod = "Apr 15 - May 15",
            paymentTimestamp = System.currentTimeMillis() - 86400000 * 21
        ))
        repository.insertBill(BillEntity(
            clientName = "Pedro Penduko",
            accountNumber = "777888999",
            amount = 1450.00,
            dueDate = "2026-06-28",
            status = "PAID", // Already Paid
            month = "June 2026",
            servicePeriod = "May 15 - Jun 15",
            paymentTimestamp = System.currentTimeMillis() - 86400000 * 2 // Paid 2 days ago
        ))

        // 2. Seed Notifications / Promos
        repository.insertNotification(NotificationEntity(
            title = "EZPay Promo: 5% Early Bird Discount!",
            content = "Pay your current monthly bill before June 22 to claim a modern 5% rebate, credited directly to your digital ledger! Safe, contactless, and real-time.",
            type = "PROMO",
            discountRate = 5.0,
            expiryDate = "2026-06-22"
        ))
        repository.insertNotification(NotificationEntity(
            title = "Scheduled Power Maintenance Advisory",
            content = "Due to power line rehabilitation Work, electrical services will be temporarily suspended in certain sectors on June 25, 2026, from 2:00 AM to 5:00 AM. Thank you for your patience.",
            type = "ANNOUNCEMENT"
        ))
        repository.insertNotification(NotificationEntity(
            title = "EZBill Plus Digital Rewards Promo",
            content = "Introduce EZBill Pro to your neighbors and receive PHP 100 reward points on your next bill cycle. Share your auto-generated referral code from the settings.",
            type = "PROMO",
            discountRate = 100.0,
            expiryDate = "2026-07-31"
        ))

        // 3. Seed Concerns
        repository.insertConcern(ConcernEntity(
            clientName = "Juan Dela Cruz",
            accountNumber = "100200451",
            category = "Billing",
            message = "Good day! I noticed a sudden PHP 450 convenience charge variance on my invoice relative to last month's statement. May we obtain a brief clarification?",
            status = "PENDING"
        ))
        repository.insertConcern(ConcernEntity(
            clientName = "María Clara",
            accountNumber = "201302844",
            category = "Connectivity",
            message = "My meter readings seem slightly higher this week despite low usage. I would like to request an technician inspection, please. Salamat po!",
            status = "RESOLVED",
            adminReply = "Admin: Inspection ticket #9482 assigned. A technician will visit on Monday morning."
        ))
    }
}
