package com.fitcoach.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitcoach.data.*
import com.fitcoach.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    viewModel: WorkoutViewModel,
    onNavigateBack: () -> Unit
) {
    val allFeedback by viewModel.allFeedback.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Coach") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Wróć")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.runAIAnalysis() }) {
                        Icon(Icons.Default.Refresh, "Odśwież analizę")
                    }
                }
            )
        }
    ) { padding ->
        if (allFeedback.isEmpty()) {
            EmptyFeedbackView(
                modifier = Modifier.padding(padding),
                onRunAnalysis = { viewModel.runAIAnalysis() }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(allFeedback) { feedback ->
                    FeedbackCard(
                        feedback = feedback,
                        onMarkAsRead = {
                            viewModel.markFeedbackAsRead(feedback.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyFeedbackView(
    modifier: Modifier = Modifier,
    onRunAnalysis: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Psychology,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Brak feedbacku AI",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Wykonaj kilka treningów, a AI przeanalizuje Twoje postępy",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRunAnalysis) {
            Icon(Icons.Default.Refresh, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Uruchom analizę")
        }
    }
}

@Composable
fun FeedbackCard(
    feedback: AIFeedback,
    onMarkAsRead: () -> Unit
) {
    var expanded by remember { mutableStateOf(!feedback.isRead) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (!feedback.isRead) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = getFeedbackIcon(feedback.feedbackType),
                        contentDescription = null,
                        tint = getFeedbackColor(feedback.severity)
                    )
                    Column {
                        Text(
                            text = feedback.exerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = getFeedbackTypeLabel(feedback.feedbackType),
                            style = MaterialTheme.typography.bodySmall,
                            color = getFeedbackColor(feedback.severity)
                        )
                    }
                }

                if (!feedback.isRead) {
                    Badge {
                        Text("Nowe")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message
            Text(
                text = feedback.message,
                style = MaterialTheme.typography.bodyMedium
            )

            // Expandable recommendations
            if (feedback.recommendations.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        expanded = !expanded
                        if (!feedback.isRead && expanded) {
                            onMarkAsRead()
                        }
                    }
                ) {
                    Text(if (expanded) "Ukryj rekomendacje" else "Pokaż rekomendacje")
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                if (expanded) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Rekomendacje:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = feedback.recommendations,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Timestamp
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatTimestamp(feedback.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun getFeedbackIcon(type: FeedbackType) = when (type) {
    FeedbackType.STRENGTH_DECLINE -> Icons.Default.TrendingDown
    FeedbackType.VOLUME_DECLINE -> Icons.Default.TrendingDown
    FeedbackType.STAGNATION -> Icons.Default.HorizontalRule
    FeedbackType.OVERTRAINING -> Icons.Default.Warning
    FeedbackType.IMBALANCE -> Icons.Default.Balance
    FeedbackType.POSITIVE_PROGRESS -> Icons.Default.TrendingUp
}

fun getFeedbackColor(severity: FeedbackSeverity) = when (severity) {
    FeedbackSeverity.INFO -> Color(0xFF4CAF50)
    FeedbackSeverity.WARNING -> Color(0xFFFF9800)
    FeedbackSeverity.CRITICAL -> Color(0xFFF44336)
}

fun getFeedbackTypeLabel(type: FeedbackType) = when (type) {
    FeedbackType.STRENGTH_DECLINE -> "Spadek siły"
    FeedbackType.VOLUME_DECLINE -> "Spadek volumenu"
    FeedbackType.STAGNATION -> "Stagnacja"
    FeedbackType.OVERTRAINING -> "Przetrenowanie"
    FeedbackType.IMBALANCE -> "Nierównowaga"
    FeedbackType.POSITIVE_PROGRESS -> "Pozytywny progres"
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
