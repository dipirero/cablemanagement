package com.cable.management.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cable.management.data.firebase.FirestoreRepository
import com.cable.management.data.model.CallFollowUpTask
import com.cable.management.data.model.Complaint
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import com.cable.management.navigation.Screen

sealed class FollowUpItem {
    data class CallFollowUp(val task: CallFollowUpTask) : FollowUpItem()
    data class BoxComplaint(val complaint: Complaint) : FollowUpItem()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallFollowUpsScreen(
    repository: FirestoreRepository,
    userRole: String,
    onBackClick: () -> Unit,
    onCreateComplaint: () -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tasks by repository.getPendingCallFollowUps().collectAsState(initial = emptyList())
    val complaints by repository.getPendingComplaints().collectAsState(initial = emptyList())
    val hiddenTaskIds = remember { mutableStateListOf<String>() }
    val hiddenComplaintIds = remember { mutableStateListOf<String>() }
    val visibleTasks = tasks.filterNot { it.id in hiddenTaskIds }
    val visibleComplaints = complaints.filterNot { it.id in hiddenComplaintIds }

    // Create unified list of follow-up items
    val followUpItems = remember(visibleTasks, visibleComplaints) {
        (visibleTasks.map { FollowUpItem.CallFollowUp(it) } + visibleComplaints.map { FollowUpItem.BoxComplaint(it) })
            .sortedByDescending { item ->
                when (item) {
                    is FollowUpItem.CallFollowUp -> item.task.createdAt
                    is FollowUpItem.BoxComplaint -> item.complaint.createdAt
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Follow-ups", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (userRole == "MASTER" || userRole == "SUB_ADMIN") {
                FloatingActionButton(onClick = onCreateComplaint) {
                    Icon(Icons.Default.Add, contentDescription = "Create Complaint")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (followUpItems.isEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "No pending follow-ups",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            items(followUpItems, key = { when (it) {
                is FollowUpItem.CallFollowUp -> it.task.id
                is FollowUpItem.BoxComplaint -> it.complaint.id
            } }) { item ->
                when (item) {
                    is FollowUpItem.CallFollowUp -> {
                        FollowUpCard(
                            task = item.task,
                            onComplete = {
                                if (item.task.id !in hiddenTaskIds) hiddenTaskIds += item.task.id
                                scope.launch {
                                    runCatching { repository.completeCallFollowUpTask(item.task.id) }
                                        .onSuccess {
                                            Toast.makeText(context, "Marked as completed", Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure {
                                            hiddenTaskIds.remove(item.task.id)
                                            Toast.makeText(context, it.message ?: "Failed to complete task", Toast.LENGTH_LONG).show()
                                        }
                                }
                            }
                        )
                    }
                    is FollowUpItem.BoxComplaint -> {
                        ComplaintCard(
                            complaint = item.complaint,
                            onResolve = {
                                if (item.complaint.id !in hiddenComplaintIds) hiddenComplaintIds += item.complaint.id
                                scope.launch {
                                    runCatching { repository.resolveComplaint(item.complaint.id, "Resolved via app") }
                                        .onSuccess {
                                            Toast.makeText(context, "Complaint resolved", Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure {
                                            hiddenComplaintIds.remove(item.complaint.id)
                                            Toast.makeText(context, it.message ?: "Failed to resolve complaint", Toast.LENGTH_LONG).show()
                                        }
                                }
                            },
                            onClick = {
                                navController.navigate(Screen.ComplaintDetail.createRoute(item.complaint.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowUpCard(task: CallFollowUpTask, onComplete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.customerName.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = when (task.reason) {
                        "RECHARGE" -> "Recharge"
                        "MANUAL_ENTRY" -> "Follow-up"
                        else -> "Complaint"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${task.areaName} • B${task.blockNo} • D${task.doorNo} • Box ${task.boxNo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = task.phoneNumber,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (task.note.isNotBlank()) {
                Text(
                    text = "Note: ${task.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.SupportAgent, contentDescription = null)
                Text(" Completed")
            }
        }
    }
}

@Composable
fun ComplaintCard(complaint: Complaint, onResolve: () -> Unit, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = complaint.customerName.ifBlank { "Customer" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Complaint",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${complaint.areaName} • B${complaint.blockNo} • D${complaint.doorNo} • Box ${complaint.boxNo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = complaint.phoneNumber,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (complaint.remarks.isNotBlank()) {
                Text(
                    text = "Remarks: ${complaint.remarks}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(onClick = onResolve, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.SupportAgent, contentDescription = null)
                Text(" Resolve")
            }
        }
    }
}
