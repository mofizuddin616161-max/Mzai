package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.MainUiState

@Composable
fun ChatPreviewScreen(
    uiState: MainUiState,
    onOpenPermissions: () -> Unit
) {
    ModulePhasePreview(
        tagPrefix = "chat",
        phaseBadge = "COMING IN PHASE 2",
        title = "AI Neural Chat",
        description = "Streaming Markdown responses, Room chat history, long-term memory, persona selector, PDF/image analysis, and your custom API key manager.",
        icon = Icons.Filled.ChatBubbleOutline,
        capabilities = listOf(
            "Streaming replies & code syntax highlighting",
            "Local Room database history & search",
            "Custom API key & model configuration",
            "Bangla, English & Hindi live translation"
        ),
        requiredPermissionLabel = "Notifications & Internet",
        isPermissionReady = uiState.permissions.find { it.id == "notifications" }?.isGranted == true,
        onOpenPermissions = onOpenPermissions
    )
}

@Composable
fun LensPreviewScreen(
    uiState: MainUiState,
    onOpenPermissions: () -> Unit
) {
    ModulePhasePreview(
        tagPrefix = "lens",
        phaseBadge = "COMING IN PHASE 5",
        title = "Neural Lens",
        description = "Real-time CameraX vision powered by ML Kit for object labeling, food/plant recognition, instant OCR text extraction, and QR/barcode scanning.",
        icon = Icons.Filled.CameraAlt,
        capabilities = listOf(
            "Live CameraX object & label detection",
            "Instant OCR text capture, copy & share",
            "QR & barcode decoder",
            "Ask NOVA AI directly about camera frames"
        ),
        requiredPermissionLabel = "Camera Permission",
        isPermissionReady = uiState.permissions.find { it.id == "camera" }?.isGranted == true,
        onOpenPermissions = onOpenPermissions
    )
}

@Composable
fun AutomationPreviewScreen(
    uiState: MainUiState,
    onOpenPermissions: () -> Unit
) {
    val micReady = uiState.permissions.find { it.id == "mic" }?.isGranted == true
    val accessReady = uiState.permissions.find { it.id == "accessibility" }?.isGranted == true

    ModulePhasePreview(
        tagPrefix = "automation",
        phaseBadge = "COMING IN PHASE 3 & 4",
        title = "Automation & Voice",
        description = "Hands-free 'Hey Nova' wake word, voice calls, alarms, WiFi/Bluetooth/DND toggles, multi-step routines, and Accessibility screen reading.",
        icon = Icons.Filled.Bolt,
        capabilities = listOf(
            "'Hey Nova' foreground voice service",
            "Morning/Night multi-action routines",
            "Accessibility tap, scroll & screen summary",
            "Notification reader & quick reply"
        ),
        requiredPermissionLabel = "Microphone & Accessibility",
        isPermissionReady = micReady && accessReady,
        onOpenPermissions = onOpenPermissions
    )
}

@Composable
private fun ModulePhasePreview(
    tagPrefix: String,
    phaseBadge: String,
    title: String,
    description: String,
    icon: ImageVector,
    capabilities: List<String>,
    requiredPermissionLabel: String,
    isPermissionReady: Boolean,
    onOpenPermissions: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(26.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(28.dp)
                                )
                            }
                            Column {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = phaseBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Module Architecture",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        capabilities.forEach { cap ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cap,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = requiredPermissionLabel,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                color = if (isPermissionReady) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (isPermissionReady) "READY" else "SETUP NEEDED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPermissionReady) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onOpenPermissions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("${tagPrefix}_open_permissions_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage in Permission Dashboard")
                        }
                    }
                }
            }
        }
    }
}
