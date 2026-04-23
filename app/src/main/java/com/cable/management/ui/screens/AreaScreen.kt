package com.cable.management.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cable.management.data.firebase.FirestoreRepository
import com.cable.management.data.firebase.OrgRepository
import com.cable.management.data.model.AreaStats
import com.cable.management.data.model.Customer
import com.cable.management.data.model.DashboardStats
import com.cable.management.data.model.OrgMember
import com.cable.management.data.model.Payment
import com.cable.management.data.model.UserRole
import com.cable.management.ui.components.*
import com.cable.management.ui.localization.S
import com.cable.management.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaScreen(
    repository: FirestoreRepository,
    currentRole: UserRole,
    currentUserName: String,
    orgRepository: OrgRepository,
    orgId: String,
    actorUid: String,
    onAreaSelected: (areaId: String, areaName: String) -> Unit,
    onCustomerPaymentClick: (Customer) -> Unit,
    onSettingsClick: () -> Unit,
    onReportsClick: () -> Unit,
    onTeamClick: () -> Unit,
    onDailyCollectionsClick: () -> Unit = {}
) {
    var showCollectPicker by remember { mutableStateOf(false) }

    // ViewModel keeps all Firestore flows alive for 5 s after navigating away →
    // returning to the dashboard is instant (no reload flash).
    val vm: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository, orgRepository, orgId, actorUid, currentRole)
    )

    val dashboardStats by vm.dashboardStats.collectAsState()
    val areaStatsList by vm.areaStatsList.collectAsState()
    val allCustomers by vm.allCustomers.collectAsState()
    val company by vm.company.collectAsState()
    val memberMonthlyStats by vm.memberMonthlyStats.collectAsState()
    val memberTodayStats by vm.memberTodayStats.collectAsState()
    val memberMonthlyAmounts = memberMonthlyStats.first
    val memberMonthlyTxnCounts = memberMonthlyStats.second
    val memberTodayAmounts = memberTodayStats.first
    val currentMonthPayments by vm.currentMonthPayments.collectAsState()
    val subAdmins by vm.subAdmins.collectAsState()
    val allEmployeesInOrg by vm.allEmployeesInOrg.collectAsState()
    val employees by vm.employees.collectAsState()
    var areaSearchQuery by remember { mutableStateOf("") }
    val filteredAreaStats = remember(areaStatsList, allCustomers, areaSearchQuery) {
        if (areaSearchQuery.isBlank()) areaStatsList
        else {
            val q = areaSearchQuery.trim()
            areaStatsList.filter { area ->
                val areaMatch = area.areaName.contains(q, ignoreCase = true)
                val customerMatchInArea = allCustomers.any { c ->
                    c.areaName.equals(area.areaName, ignoreCase = true) && (
                        c.name.contains(q, ignoreCase = true) ||
                        c.doorNo.contains(q, ignoreCase = true) ||
                        c.boxNo.contains(q, ignoreCase = true)
                    )
                }
                areaMatch || customerMatchInArea
            }
        }
    }

    // Track initial loading
    var hasLoadedOnce by remember { mutableStateOf(false) }
    LaunchedEffect(areaStatsList, company) {
        if (company != null || areaStatsList.isNotEmpty()) {
            hasLoadedOnce = true
        }
    }
    // Fallback: mark as loaded after a short timeout to prevent infinite spinner
    // (e.g., after clearing all data when both company and areaStatsList are empty)
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        hasLoadedOnce = true
    }

    val greetingEn = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "morning"
            hour < 17 -> "afternoon"
            else -> "evening"
        }
    }
    val greeting = when (greetingEn) {
        "morning" -> S.goodMorning
        "afternoon" -> S.goodAfternoon
        else -> S.goodEvening
    }
    val defaultUserLabel = S.user
    val headerDisplayName = remember(currentUserName, company?.name, defaultUserLabel) {
        val companyName = company?.name.orEmpty().trim()
        val userName = currentUserName.trim()
        val userLooksLikeEmail = userName.contains("@")

        when {
            companyName.isNotBlank() -> companyName.split(" ").firstOrNull().orEmpty().ifBlank { defaultUserLabel }
            userName.isNotBlank() && !userLooksLikeEmail -> userName
            else -> defaultUserLabel
        }
    }
    val roleLabel = when (currentRole) {
        UserRole.MASTER -> "Master Admin"
        UserRole.SUB_ADMIN -> "Sub Admin"
        UserRole.EMPLOYEE -> "Employee"
    }

    // Per-member aggregates come from pre-computed stats/dashboard doc (no payment scan needed)
    val employeeMonthlyBySubAdmin = remember(allEmployeesInOrg, memberMonthlyAmounts) {
        allEmployeesInOrg.groupBy { it.createdByUid }.mapValues { (_, employeesForSubAdmin) ->
            employeesForSubAdmin.sumOf { member -> memberMonthlyAmounts[member.uid] ?: 0.0 }
        }
    }
    val currentMonthKey = remember(dashboardStats.currentMonth) {
        if (dashboardStats.currentMonth.isBlank()) {
            java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
        } else {
            dashboardStats.currentMonth
        }
    }
    // Customer-level payment map — still needed to build the unpaid customers collection list
    val paidByCustomerCurrentMonth = remember(currentMonthPayments) {
        currentMonthPayments
            .groupBy { it.customerId }
            .mapValues { (_, payments) -> payments.sumOf { it.paidAmount } }
    }
    val unpaidCustomersForCollection = remember(allCustomers, paidByCustomerCurrentMonth) {
        allCustomers
            .map { customer ->
                val paid = paidByCustomerCurrentMonth[customer.id] ?: 0.0
                val remaining = (customer.monthlyAmount - paid).coerceAtLeast(0.0)
                customer to remaining
            }
            .filter { (customer, remaining) -> customer.monthlyAmount > 0.0 && remaining > 0.0 }
            .sortedByDescending { (_, remaining) -> remaining }
    }
    // ...existing code...

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (!hasLoadedOnce) {
            FullScreenLoading(
                modifier = Modifier.padding(padding),
                message = S.loadingDashboard
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(SpacingXl)
            ) {
                // ── Header ──
                item {
                    Column(
                        modifier = Modifier.padding(top = SpacingSm),
                        verticalArrangement = Arrangement.spacedBy(SpacingXs)
                    ) {
                        Text(
                            text = S.cableManagement,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "$greeting, $headerDisplayName 👋",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = SpacingMd, vertical = SpacingSm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$roleLabel mode · Performance dashboard live",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
                if (currentRole != UserRole.EMPLOYEE) {
                    item {
                        SectionHeader(title = S.monthlyCollection)
                        MonthlyCollectionCard(stats = dashboardStats)
                    }

                    // ── Today's Activity ──
                    item {
                        TodayActivityCard(stats = dashboardStats)
                    }
                }

                // ── Daily Collections Button ──
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
                    ) {
                        Button(
                            onClick = onDailyCollectionsClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = SpacingSm)
                            )
                            Text(
                                text = "View Daily Collections",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                when (currentRole) {
                    UserRole.MASTER -> {
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
                            ) {
                                SectionHeader(title = "Sub Admin Performance")
                            }
                        }
                        if (subAdmins.isEmpty()) {
                            item {
                                RichEmptyState(
                                    icon = Icons.Default.Groups,
                                    title = "No sub admins yet",
                                    subtitle = "Create sub admins from Team Management to track performance",
                                    actionLabel = "Open Team",
                                    onAction = onTeamClick
                                )
                            }
                        } else {
                            items(subAdmins, key = { it.uid }) { member ->
                                val ownCollection = memberMonthlyAmounts[member.uid] ?: 0.0
                                val employeeCollection = employeeMonthlyBySubAdmin[member.uid] ?: 0.0
                                TeamPerformanceCard(
                                    member = member,
                                    monthlyCollection = ownCollection + employeeCollection,
                                    transactions = memberMonthlyTxnCounts[member.uid] ?: 0,
                                    employeeCollection = employeeCollection,
                                    todayCollection = memberTodayAmounts[member.uid] ?: 0.0,
                                    isLeaderboard = false
                                )
                            }
                        }
                    }

                    UserRole.SUB_ADMIN -> {
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
                            ) {
                                SectionHeader(title = "Employee Leaderboard")
                            }
                        }
                        if (employees.isEmpty()) {
                            item {
                                RichEmptyState(
                                    icon = Icons.Default.Badge,
                                    title = "No employees yet",
                                    subtitle = "Create employees to build your collection team",
                                    actionLabel = "Add Employee",
                                    onAction = onTeamClick
                                )
                            }
                        } else {
                            val sortedEmployees = employees.sortedByDescending {
                                memberMonthlyAmounts[it.uid] ?: 0.0
                            }
                            items(sortedEmployees, key = { it.uid }) { member ->
                                TeamPerformanceCard(
                                    member = member,
                                    monthlyCollection = memberMonthlyAmounts[member.uid] ?: 0.0,
                                    transactions = memberMonthlyTxnCounts[member.uid] ?: 0,
                                    todayCollection = memberTodayAmounts[member.uid] ?: 0.0,
                                    isLeaderboard = true
                                )
                            }
                        }
                    }

                    UserRole.EMPLOYEE -> Unit
                }

                // ── Your Areas ──
                item {
                    SectionHeader(
                        title = S.areas
                    )
                }

                item {
                    OutlinedTextField(
                        value = areaSearchQuery,
                        onValueChange = { areaSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(S.searchAreas) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (areaSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { areaSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                }

                if (areaStatsList.isEmpty()) {
                    item {
                        RichEmptyState(
                            icon = Icons.Default.Map,
                            title = S.noAreasAddedYet,
                            subtitle = S.addFirstAreaHint,
                            actionLabel = S.goToSettings,
                            onAction = onSettingsClick
                        )
                    }
                } else {
                    if (filteredAreaStats.isEmpty()) {
                        item {
                            RichEmptyState(
                                icon = Icons.Default.SearchOff,
                                title = S.noMatchingAreas,
                                subtitle = S.searchAreas
                            )
                        }
                    } else {
                        items(filteredAreaStats, key = { it.areaId }) { stats ->
                            AreaCard(
                                stats = stats,
                                onClick = { onAreaSelected(stats.areaId, stats.areaName) }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    if (currentRole == UserRole.EMPLOYEE && showCollectPicker) {
        ModalBottomSheet(
            onDismissRequest = { showCollectPicker = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = SpacingSm),
                verticalArrangement = Arrangement.spacedBy(SpacingSm)
            ) {
                Text(
                    text = "Pick Customer for Collection",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap a customer to open payment page",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpacingSm),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(unpaidCustomersForCollection, key = { it.first.id }) { (customer, remaining) ->
                        ElevatedCard(
                            onClick = {
                                showCollectPicker = false
                                onCustomerPaymentClick(customer)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(CardPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = customer.name.ifBlank { "Customer" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${customer.areaName} • B${customer.blockNo} • D${customer.doorNo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "₹${"%.0f".format(remaining)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// Monthly Collection Progress Card
// ═══════════════════════════════════════════════════════════
@Composable
fun MonthlyCollectionCard(stats: DashboardStats) {
    val colors = MaterialTheme.colorScheme
    val collectionPct = if (stats.totalExpectedRevenue > 0)
        (stats.collectedThisMonth / stats.totalExpectedRevenue).toFloat().coerceIn(0f, 1f)
    else 0f

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(CardPaddingLarge)) {

            // ── Month label + percentage ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stats.currentMonth.ifEmpty { S.thisMonth },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when {
                        collectionPct >= 0.8f -> SuccessContainer
                        collectionPct >= 0.4f -> WarningContainer
                        else -> colors.errorContainer
                    }
                ) {
                    Text(
                        text = "${"%.0f".format(collectionPct * 100)}% ${S.collectedStr}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            collectionPct >= 0.8f -> SuccessGreenDark
                            collectionPct >= 0.4f -> WarningAmberDark
                            else -> colors.error
                        },
                        modifier = Modifier.padding(horizontal = SpacingMd, vertical = SpacingXs)
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingLg))

            // ── Progress bar ──
            LinearProgressIndicator(
                progress = { collectionPct },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(MaterialTheme.shapes.extraLarge),
                color = when {
                    collectionPct >= 0.8f -> SuccessGreen
                    collectionPct >= 0.4f -> WarningAmber
                    else -> colors.error
                },
                trackColor = colors.surfaceContainerHighest,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(SpacingSm))

            // ── Collected / Expected labels ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹${"%.0f".format(stats.collectedThisMonth)} ${S.collectedStr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreenDark,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${S.of_} ₹${"%.0f".format(stats.totalExpectedRevenue)} ${S.expected}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(SpacingLg))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(modifier = Modifier.height(SpacingLg))

            // ── Customer breakdown: Paid · Partial · Unpaid ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CustomerBreakdownItem(
                    count = stats.paidCustomers,
                    label = S.paid,
                    color = SuccessGreenDark,
                    bgColor = SuccessContainer,
                    icon = Icons.Default.CheckCircle
                )
                CustomerBreakdownItem(
                    count = stats.partiallyPaidCustomers,
                    label = S.partial,
                    color = WarningAmberDark,
                    bgColor = WarningContainer,
                    icon = Icons.Default.HourglassBottom
                )
                CustomerBreakdownItem(
                    count = stats.unpaidCustomers,
                    label = S.unpaid,
                    color = colors.error,
                    bgColor = colors.errorContainer,
                    icon = Icons.Default.Cancel
                )
            }

            // ── Pending amount callout ──
            if (stats.pendingAmount > 0) {
                Spacer(modifier = Modifier.height(SpacingLg))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = colors.errorContainer.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.padding(SpacingMd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingMd)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = colors.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "₹${"%.0f".format(stats.pendingAmount)} ${S.stillPending}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.error
                            )
                            Text(
                                text = "${stats.unpaidCustomers + stats.partiallyPaidCustomers} ${S.haventFullyPaid}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerBreakdownItem(
    count: Int,
    label: String,
    color: Color,
    bgColor: Color,
    icon: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SpacingXs)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ═══════════════════════════════════════════════════════════
// Today's Activity Card
// ═══════════════════════════════════════════════════════════
@Composable
fun TodayActivityCard(stats: DashboardStats) {
    val colors = MaterialTheme.colorScheme

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPaddingLarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Today icon + label
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Today,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(SpacingLg))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = S.todaysCollection,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "₹${"%.0f".format(stats.collectedToday)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (stats.collectedToday > 0) SuccessGreenDark else colors.onSurface
                )
                if (stats.todayTransactionCount > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${stats.todayTransactionCount} ${if (stats.todayTransactionCount == 1) S.transaction else S.transactions}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Right: unique customers badge
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (stats.todayCustomerCount > 0) colors.primaryContainer else colors.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = SpacingLg, vertical = SpacingMd),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stats.todayCustomerCount.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (stats.todayCustomerCount > 0) colors.onPrimaryContainer else colors.onSurfaceVariant
                    )
                    Text(
                        text = if (stats.todayCustomerCount == 1) S.customer else S.customers,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stats.todayCustomerCount > 0) colors.onPrimaryContainer else colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// Area Card — now with collection progress per area
// ═══════════════════════════════════════════════════════════
@Composable
fun AreaCard(
    stats: AreaStats,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val areaPct = if (stats.totalExpected > 0)
        (stats.collectedAmount / stats.totalExpected).toFloat().coerceIn(0f, 1f)
    else 0f

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(CardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(SpacingMd))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stats.areaName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(SpacingXs))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingSm)
                    ) {
                        Text(
                            text = "${stats.totalCustomers} ${S.customers}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        Text("·", color = colors.outlineVariant)
                        Text(
                            text = "${stats.paidCustomers} ${S.paid}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessGreenDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant
                )
            }

            // ── Mini progress bar per area ──
            if (stats.totalCustomers > 0) {
                Spacer(modifier = Modifier.height(SpacingMd))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpacingMd)
                ) {
                    LinearProgressIndicator(
                        progress = { areaPct },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(MaterialTheme.shapes.extraLarge),
                        color = when {
                            areaPct >= 0.8f -> SuccessGreen
                            areaPct >= 0.4f -> WarningAmber
                            else -> colors.error
                        },
                        trackColor = colors.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${"%.0f".format(areaPct * 100)}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            areaPct >= 0.8f -> SuccessGreenDark
                            areaPct >= 0.4f -> WarningAmberDark
                            else -> colors.error
                        },
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.End
                    )
                }

                // ── Collected / Pending summary ──
                Spacer(modifier = Modifier.height(SpacingXs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (stats.collectedAmount > 0) {
                        Text(
                            text = "₹${"%.0f".format(stats.collectedAmount)} ${S.collectedStr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreenDark
                        )
                    }
                    if (stats.pendingAmount > 0) {
                        Text(
                            text = "₹${"%.0f".format(stats.pendingAmount)} ${S.pendingStr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.error
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun TeamPerformanceCard(
    member: OrgMember,
    monthlyCollection: Double,
    transactions: Int,
    employeeCollection: Double = 0.0,
    todayCollection: Double = 0.0,
    isLeaderboard: Boolean
) {
    val colors = MaterialTheme.colorScheme
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPaddingLarge),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingXs)) {
                Text(member.displayName.ifBlank { member.email }, fontWeight = FontWeight.SemiBold)
                Text(member.email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                if (isLeaderboard) {
                    Text("Live leaderboard", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(SpacingXs)) {
                Text("₹${"%.0f".format(monthlyCollection)}", fontWeight = FontWeight.Bold, color = SuccessGreenDark)
                Text("$transactions txns", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                if (todayCollection > 0) {
                    Text(
                        text = "Today: ₹${"%.0f".format(todayCollection)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (!isLeaderboard) {
                    Text(
                        text = "Subadmin: ₹${"%.0f".format((monthlyCollection - employeeCollection).coerceAtLeast(0.0))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Employees: ₹${"%.0f".format(employeeCollection)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary
                    )
                }
            }
        }
    }
}

// ...existing code...

// ...existing code...
