package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillEntity
import com.example.data.model.ConcernEntity
import com.example.data.model.NotificationEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CLIENT_PROFILES
import com.example.ui.viewmodel.ClientProfile
import com.example.ui.viewmodel.EZBillViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: EZBillViewModel,
    modifier: Modifier = Modifier
) {
    val bills by viewModel.bills.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val concerns by viewModel.concerns.collectAsState()

    var activeSubTab by remember { mutableStateOf("Transactions") }

    // Dialog Toggles
    var showAddBillDialog by remember { mutableStateOf(false) }
    var showAddNotificationDialog by remember { mutableStateOf(false) }
    var showReplyConcernDialog by remember { mutableStateOf<ConcernEntity?>(null) }

    // Toast/Snackbar state
    var snackMessage by remember { mutableStateOf("") }
    var showSnack by remember { mutableStateOf(false) }

    // Bill Creation Fields
    var selectedClientForBill by remember { mutableStateOf(CLIENT_PROFILES[0]) }
    var billClientDropdownExpanded by remember { mutableStateOf(false) }
    var createBillAmount by remember { mutableStateOf("") }
    var createBillMonth by remember { mutableStateOf("July 2026") }
    var createBillPeriod by remember { mutableStateOf("Jun 15 - Jul 15") }
    var createBillDueDate by remember { mutableStateOf("2026-07-25") }

    // Notification Creation Fields
    var createNoticeTitle by remember { mutableStateOf("") }
    var createNoticeContent by remember { mutableStateOf("") }
    var createNoticeType by remember { mutableStateOf("PROMO") }
    var createNoticeDiscount by remember { mutableStateOf("") }
    var createNoticeExpiry by remember { mutableStateOf("2026-07-15") }

    // Reply Field
    var activeReplyText by remember { mutableStateOf("") }

    // Metrics Calculations
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "PH"))
    val totalPaidCollections = bills.filter { it.status == "PAID" }.sumOf { it.amount }
    val pendingTicketsCount = concerns.filter { it.status == "PENDING" }.size
    val activeInvoicesCount = bills.size

    val paidBillsSortedByRecent = bills
        .filter { it.status == "PAID" && it.paymentTimestamp > 0L }
        .sortedByDescending { it.paymentTimestamp }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Stats Grid Banner
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "REAL-TIME PORTAL INSIGHTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = PrimaryEmerald
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStatCard(
                            title = "Total Collections",
                            value = currencyFormat.format(totalPaidCollections),
                            subtitle = "Received Cash",
                            icon = Icons.Default.CheckCircle,
                            iconColor = PrimaryEmerald,
                            modifier = Modifier.weight(1f).testTag("stat_collections")
                        )
                        MetricStatCard(
                            title = "Pending Tickets",
                            value = "$pendingTicketsCount",
                            subtitle = "Requires Action",
                            icon = Icons.Default.Warning,
                            iconColor = if (pendingTicketsCount > 0) AccentAmber else PrimaryEmerald,
                            modifier = Modifier.weight(1f).testTag("stat_tickets")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, BorderCard)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Invoices Issued", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                Text("$activeInvoicesCount Statements", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.resetDatabase() },
                                colors = ButtonDefaults.buttonColors(containerColor = BorderCard),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "reset", modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Sandbox", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Portal Tab selectors
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderCard, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    listOf(
                        "Transactions" to Icons.Default.List,
                        "Invoices" to Icons.Default.Add,
                        "Notices/Promos" to Icons.Default.Notifications,
                        "Tickets" to Icons.Default.Email
                    ).forEach { (tab, icon) ->
                        val isSelected = activeSubTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BorderCard else Color.Transparent)
                                .clickable { activeSubTab = tab }
                                .padding(vertical = 8.dp)
                                .testTag("subtab_$tab"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab,
                                tint = if (isSelected) PrimaryEmerald else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.substringBefore("/"),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Active Tab rendering
            when (activeSubTab) {
                "Transactions" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Real-Time Transactions Feed", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Icon(Icons.Default.CheckCircle, contentDescription = "Active live indicator", tint = PrimaryEmerald, modifier = Modifier.size(16.dp))
                            }
                            Text("Ipinapakita ang mga bayad ng client sa sandbox na ito real-time:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    if (paidBillsSortedByRecent.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                border = BorderStroke(1.dp, BorderCard)
                            ) {
                                Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("Walang transaksyon pa! Mag-bayad ng bill sa Client tab.", textAlign = TextAlign.Center, color = TextMuted)
                                }
                            }
                        }
                    } else {
                        items(paidBillsSortedByRecent, key = { "pay_${it.id}" }) { bill ->
                            val payTime = SimpleDateFormat("h:mm:ss a (MMM d)", Locale.getDefault()).format(Date(bill.paymentTimestamp))
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("transaction_feed_item_${bill.id}"),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                border = BorderStroke(1.dp, BorderCard)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(36.dp).clip(CircleShape).background(PrimaryEmerald.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = "Paid", tint = PrimaryEmerald, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(bill.clientName, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Paid on $payTime", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(currencyFormat.format(bill.amount), fontWeight = FontWeight.Bold, color = PrimaryEmerald)
                                        Text("Acct: ${bill.accountNumber}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                "Invoices" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Billing List & Invoicing", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Button(
                                    onClick = { showAddBillDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("admin_add_bill_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp), tint = Color(0xFF021E17))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Mag-Issue ng Bill", style = MaterialTheme.typography.labelSmall, color = Color(0xFF021E17), fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    if (bills.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("Walang active na Statement sa system.", color = TextMuted)
                            }
                        }
                    } else {
                        items(bills, key = { "invoice_${it.id}" }) { bill ->
                            val isPaid = bill.status == "PAID"
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("invoice_item_${bill.id}"),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                border = BorderStroke(1.dp, BorderCard)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(bill.clientName, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Acct: ${bill.accountNumber}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isPaid) PrimaryEmerald.copy(alpha = 0.2f) else AccentRed.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = bill.status,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isPaid) PrimaryEmerald else AccentRed
                                            )
                                        }
                                    }
                                    Divider(color = BorderCard, modifier = Modifier.padding(vertical = 10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Coverage: ${bill.servicePeriod}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            Text("Bill Month: ${bill.month}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Text(currencyFormat.format(bill.amount), fontWeight = FontWeight.Bold, color = if (isPaid) PrimaryEmerald else AccentAmber, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "Notices/Promos" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Communication Center", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Button(
                                    onClick = { showAddNotificationDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("admin_add_notice_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add Notice", modifier = Modifier.size(16.dp), tint = Color(0xFF021E17))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Gumawa ng Promo", style = MaterialTheme.typography.labelSmall, color = Color(0xFF021E17), fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    if (notifications.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("Walang notices na inilathala pa.", color = TextMuted)
                            }
                        }
                    } else {
                        items(notifications, key = { "notice_${it.id}" }) { notice ->
                            val isPromo = notice.type == "PROMO"
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("notice_item_${notice.id}"),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                border = BorderStroke(1.dp, BorderCard)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isPromo) "🔥 Offer [${notice.type}]" else "⚠️ Advisory [${notice.type}]",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isPromo) PrimaryEmerald else AccentAmber
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteNotification(notice) },
                                            modifier = Modifier.size(24.dp).testTag("delete_notice_${notice.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete advisory", tint = AccentRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(notice.title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(notice.content, style = MaterialTheme.typography.bodyMedium, color = TextMain)
                                }
                            }
                        }
                    }
                }

                "Tickets" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text("Pending Client Concerns", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("Direktang sagutin ang mga reklamo rito. Magre-reflect ito sa kanila real-time:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    if (concerns.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("Walang inihaing tickets ang mga client.", color = TextMuted)
                            }
                        }
                    } else {
                        items(concerns, key = { "ticket_${it.id}" }) { concern ->
                            val isPending = concern.status == "PENDING"
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .testTag("admin_concern_ticket_${concern.id}"),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                border = BorderStroke(1.dp, BorderCard)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(concern.clientName, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Acct: ${concern.accountNumber}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isPending) AccentAmber.copy(alpha = 0.2f) else PrimaryEmerald.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = concern.status,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isPending) AccentAmber else PrimaryEmerald
                                            )
                                        }
                                    }
                                    Divider(color = BorderCard, modifier = Modifier.padding(vertical = 10.dp))
                                    Text(
                                        text = "Category: ${concern.category}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryEmerald
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(concern.message, style = MaterialTheme.typography.bodyMedium, color = TextMain)

                                    if (concern.adminReply.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.Black.copy(alpha = 0.25f))
                                                .padding(10.dp)
                                        ) {
                                            Text("Sabi mo: ${concern.adminReply}", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                        }
                                    }

                                    if (isPending) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { showReplyConcernDialog = concern },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("reply_action_${concern.id}")
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Send, contentDescription = "reply", modifier = Modifier.size(16.dp), tint = Color(0xFF021E17))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Sagutin / Resolve Concern", fontWeight = FontWeight.Bold, color = Color(0xFF021E17))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialogs ---

        // Dialog for adding a new Bill statement
        if (showAddBillDialog) {
            AlertDialog(
                onDismissRequest = { showAddBillDialog = false },
                title = { Text("Mag-Issue ng Bagong Bill Invoice", fontWeight = FontWeight.Bold, color = Color.White) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Pumili ng active client at halaga ng sisingilin:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Client Select Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { billClientDropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("select_billing_client_trigger"),
                                border = BorderStroke(1.dp, BorderCard),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Client: ${selectedClientForBill.name}")
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Client")
                                }
                            }
                            DropdownMenu(
                                expanded = billClientDropdownExpanded,
                                onDismissRequest = { billClientDropdownExpanded = false },
                                modifier = Modifier.background(SurfaceCard).border(1.dp, BorderCard, RoundedCornerShape(8.dp))
                            ) {
                                CLIENT_PROFILES.forEach { profile ->
                                    DropdownMenuItem(
                                        text = { Text("${profile.name} (${profile.accountNumber})", color = Color.White) },
                                        onClick = {
                                            selectedClientForBill = profile
                                            billClientDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("admin_bill_select_${profile.accountNumber}")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Amount textfield
                        OutlinedTextField(
                            value = createBillAmount,
                            onValueChange = { createBillAmount = it },
                            label = { Text("Billing Amount in PHP", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_bill_amount")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = createBillMonth,
                            onValueChange = { createBillMonth = it },
                            label = { Text("Billing Cycle Month (e.g., July 2026)", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_bill_month")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = createBillPeriod,
                            onValueChange = { createBillPeriod = it },
                            label = { Text("Service Period coverage", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_bill_period")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = createBillDueDate,
                            onValueChange = { createBillDueDate = it },
                            label = { Text("Due Date (YYYY-MM-DD)", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_bill_due_date")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amount = createBillAmount.toDoubleOrNull()
                            if (amount != null && createBillMonth.isNotBlank() && createBillPeriod.isNotBlank()) {
                                viewModel.addBill(
                                    clientName = selectedClientForBill.name,
                                    accountNumber = selectedClientForBill.accountNumber,
                                    amount = amount,
                                    month = createBillMonth,
                                    servicePeriod = createBillPeriod,
                                    dueDate = createBillDueDate
                                )
                                showAddBillDialog = false
                                createBillAmount = ""
                                createBillMonth = "July 2026"
                                createBillPeriod = "Jun 15 - Jul 15"
                                createBillDueDate = "2026-07-25"
                                snackMessage = "Na-issue nang matagumpay ang bill para kay ${selectedClientForBill.name}."
                                showSnack = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                        modifier = Modifier.testTag("admin_save_bill_submit")
                    ) {
                        Text("Sige, I-submit", color = Color(0xFF021E17), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddBillDialog = false }) {
                        Text("Kanselahin", color = AccentRed)
                    }
                },
                containerColor = SurfaceCard,
                modifier = Modifier.testTag("billing_creator_dialog")
            )
        }

        // Dialog for adding a new promo notification
        if (showAddNotificationDialog) {
            AlertDialog(
                onDismissRequest = { showAddNotificationDialog = false },
                title = { Text("Gumawa ng Bagong Notice / Promo", fontWeight = FontWeight.Bold, color = Color.White) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Mag-publish ng balita o discount na sasabihin sa mga clients:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Type radio row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("PROMO", "ANNOUNCEMENT").forEach { type ->
                                val isSelected = createNoticeType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryEmerald else BorderCard)
                                        .clickable { createNoticeType = type }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF021E17) else Color.White,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = createNoticeTitle,
                            onValueChange = { createNoticeTitle = it },
                            label = { Text("Title ng Promo / Notice", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_notice_title")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = createNoticeContent,
                            onValueChange = { createNoticeContent = it },
                            label = { Text("Kasalukuyang detalye o mesahe", color = TextMuted) },
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_notice_content")
                        )

                        if (createNoticeType == "PROMO") {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = createNoticeDiscount,
                                onValueChange = { createNoticeDiscount = it },
                                label = { Text("Diskwento kung mayroon (e.g., 5.0 for 5%)", color = TextMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = PrimaryEmerald,
                                    unfocusedBorderColor = BorderCard
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("input_notice_discount")
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (createNoticeTitle.isNotBlank() && createNoticeContent.isNotBlank()) {
                                val disc = createNoticeDiscount.toDoubleOrNull() ?: 0.0
                                viewModel.addNotification(
                                    title = createNoticeTitle,
                                    content = createNoticeContent,
                                    type = createNoticeType,
                                    discountRate = disc,
                                    expiryDate = createNoticeExpiry
                                )
                                showAddNotificationDialog = false
                                createNoticeTitle = ""
                                createNoticeContent = ""
                                createNoticeDiscount = ""
                                snackMessage = "Na-publish nang matagumpay ang $createNoticeType advisory."
                                showSnack = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                        modifier = Modifier.testTag("admin_save_notice_submit")
                    ) {
                        Text("I-publish Now", color = Color(0xFF021E17), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddNotificationDialog = false }) {
                        Text("Kanselahin", color = AccentRed)
                    }
                },
                containerColor = SurfaceCard,
                modifier = Modifier.testTag("notice_creator_dialog")
            )
        }

        // Dialog for replying to a concern ticket
        showReplyConcernDialog?.let { concern ->
            AlertDialog(
                onDismissRequest = { showReplyConcernDialog = null },
                title = { Text("Sagot para sa support ticket", fontWeight = FontWeight.Bold, color = Color.White) },
                text = {
                    Column {
                        Text("Tinatanong ni ${concern.clientName}:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f))
                        ) {
                            Text(concern.message, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Isulat ang tugon rito. Malulutas nito ang ticket status:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = activeReplyText,
                            onValueChange = { activeReplyText = it },
                            placeholder = { Text("Sige, magre-reply ako...", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = PrimaryEmerald,
                                unfocusedBorderColor = BorderCard
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("admin_reply_text_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (activeReplyText.isNotBlank()) {
                                viewModel.resolveConcern(concern, "Admin: $activeReplyText")
                                showReplyConcernDialog = null
                                activeReplyText = ""
                                snackMessage = "Nalutas ang concern ticket ni ${concern.clientName}."
                                showSnack = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                        modifier = Modifier.testTag("admin_submit_reply_button")
                    ) {
                        Text("I-reply at Resolve", color = Color(0xFF021E17), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showReplyConcernDialog = null }) {
                        Text("Kanselahin", color = AccentRed)
                    }
                },
                containerColor = SurfaceCard,
                modifier = Modifier.testTag("reply_concern_dialog")
            )
        }

        // Toast feedback snackbar
        if (showSnack) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Snackbar(
                    action = {
                        TextButton(onClick = { showSnack = false }) {
                            Text("OK", color = PrimaryEmerald)
                        }
                    },
                    modifier = Modifier.testTag("admin_snackbar")
                ) {
                    Text(text = snackMessage)
                }
            }
        }
    }
}
