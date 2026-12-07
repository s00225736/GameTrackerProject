package com.example.gametrackerproject.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.gametrackerproject.data.DataSource
import com.example.gametrackerproject.data.GameEntity
import com.example.gametrackerproject.data.GameSuggestion
import com.example.gametrackerproject.ui.components.CameraCaptureDialog
import com.example.gametrackerproject.ui.components.SelectOptionRow
import com.example.gametrackerproject.ui.components.StarRatingDisplay
import kotlinx.coroutines.flow.firstOrNull
import java.io.File

/**
 * Form screen for creating a new game log (CREATE) or editing an existing one (UPDATE).
 * Supports pre-filled catalog selections, live autocomplete suggestions, CameraX photo capture,
 * and input validation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogGameScreen(
    gameId: Int,
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    prefillTitle: String = "",
    prefillPlatform: String = ""
) {
    val isEditing = gameId != -1

    // Collect games already saved in Room so they also appear in autocomplete suggestions
    val loggedGames by viewModel.allGames.collectAsState()

    // Form state variables managed in Compose (pre-filled if selected from Search catalog)
    var title by remember { mutableStateOf(prefillTitle) }
    var platform by remember {
        mutableStateOf(
            if (prefillPlatform in DataSource.platforms) prefillPlatform
            else DataSource.platforms.first()
        )
    }
    var status by remember { mutableStateOf(DataSource.statuses.first()) }
    var rating by remember { mutableFloatStateOf(4f) }
    var dateLogged by remember { mutableStateOf("03/12/2026") }
    var review by remember { mutableStateOf("") }
    var existingPhotoUri by remember { mutableStateOf<String?>(null) }

    // --- NEW: CameraX dialog state, hardware check, and runtime permission launcher ---
    val context = LocalContext.current
    var showCameraDialog by remember { mutableStateOf(false) }
    var cameraStatusMessage by remember { mutableStateOf<String?>(null) }

    val hasCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraStatusMessage = null
            showCameraDialog = true
        } else {
            cameraStatusMessage = "Camera permission denied. Enable it in phone Settings to attach a photo."
        }
    }
    // ----------------------------------------------------------------------------------

    // Controls validation error state and autocomplete dropdown visibility
    var showTitleError by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }

    // Combine previously logged games with the sample catalog without duplicate titles
    val allSuggestions = remember(loggedGames) {
        val fromDatabase = loggedGames.map { GameSuggestion(it.title, it.platform) }
        (fromDatabase + DataSource.sampleGames).distinctBy { it.title.lowercase() }
    }

    // Filter matching game titles in real time as the user types
    val filteredSuggestions = remember(title, allSuggestions) {
        if (title.isBlank()) {
            emptyList()
        } else {
            allSuggestions.filter { suggestion ->
                suggestion.title.contains(title.trim(), ignoreCase = true) &&
                        !suggestion.title.equals(title.trim(), ignoreCase = true)
            }.take(4)
        }
    }

    // If editing an existing game, load its saved values from Room once
    LaunchedEffect(gameId) {
        if (isEditing) {
            val existingGame = viewModel.getGameById(gameId).firstOrNull()
            if (existingGame != null) {
                title = existingGame.title
                platform = existingGame.platform
                status = existingGame.status
                rating = existingGame.rating
                dateLogged = existingGame.dateLogged
                review = existingGame.review
                existingPhotoUri = existingGame.photoUri
                showSuggestions = false
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (isEditing) "Edit Game Log" else "Log a Game") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate Back"
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Game Title Input with Validation Error
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    showSuggestions = true
                    if (it.isNotBlank()) showTitleError = false
                },
                label = { Text("Name of Game *") },
                isError = showTitleError,
                supportingText = {
                    if (showTitleError) {
                        Text(
                            text = "Game title is required",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Live Autocomplete Suggestions Card (appears directly below the title box)
            if (showSuggestions && filteredSuggestions.isNotEmpty()) {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        filteredSuggestions.forEachIndexed { index, suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        title = suggestion.title
                                        if (suggestion.defaultPlatform in DataSource.platforms) {
                                            platform = suggestion.defaultPlatform
                                        }
                                        showSuggestions = false
                                        showTitleError = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = suggestion.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = suggestion.defaultPlatform,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (index < filteredSuggestions.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }

            // 3. Date Logged Input
            OutlinedTextField(
                value = dateLogged,
                onValueChange = { dateLogged = it },
                label = { Text("Date Played (DD/MM/YYYY)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Interactive 5-Star Rating Selector
            Column {
                Text(
                    text = "Star Rating",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                StarRatingDisplay(
                    rating = rating,
                    onRatingSelected = { newRating -> rating = newRating },
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // 5. Platform Selection (Cupcake codelab radio buttons)
            Column {
                Text(
                    text = "Platform",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                DataSource.platforms.forEach { option ->
                    SelectOptionRow(
                        label = option,
                        selected = platform == option,
                        onSelect = { platform = option }
                    )
                }
            }

            // 6. Status Selection (Played / Playing / Backlog)
            Column {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                DataSource.statuses.forEach { option ->
                    SelectOptionRow(
                        label = option,
                        selected = status == option,
                        onSelect = { status = option }
                    )
                }
            }

            // 7. Multi-line Review Input
            OutlinedTextField(
                value = review,
                onValueChange = { review = it },
                label = { Text("Your review of the game") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // --- NEW: 7b. CameraX Photo Preview & Capture Controls ---
            if (!existingPhotoUri.isNullOrBlank()) {
                val bitmap = remember(existingPhotoUri) {
                    val file = File(existingPhotoUri!!)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                }
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Captured game photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (!hasCamera) {
                            cameraStatusMessage = "No camera hardware detected on this device."
                        } else if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            showCameraDialog = true
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (existingPhotoUri.isNullOrBlank()) "Take Game Photo" else "Retake Photo")
                }

                if (!existingPhotoUri.isNullOrBlank()) {
                    TextButton(onClick = { existingPhotoUri = null }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove Photo")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove")
                    }
                }
            }

            cameraStatusMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // ---------------------------------------------------------

            // 8. Save Button (Validates input before writing to Room)
            Button(
                onClick = {
                    if (title.isBlank()) {
                        showTitleError = true
                    } else {
                        val gameEntry = GameEntity(
                            id = if (isEditing) gameId.toLong() else 0L,
                            title = title.trim(),
                            director = "",
                            releaseYear = "",
                            platform = platform,
                            status = status,
                            rating = rating,
                            review = review.trim(),
                            dateLogged = dateLogged.trim(),
                            photoUri = existingPhotoUri
                        )
                        if (isEditing) {
                            viewModel.updateGame(gameEntry) // UPDATE in Room
                        } else {
                            viewModel.addGame(gameEntry)    // CREATE in Room
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Update Game" else "Save Game Log")
            }
        }

        // --- NEW: Full-Screen CameraX Viewfinder Dialog ---
        if (showCameraDialog) {
            CameraCaptureDialog(
                onPhotoCaptured = { savedPath ->
                    existingPhotoUri = savedPath
                    showCameraDialog = false
                },
                onDismiss = {
                    showCameraDialog = false
                }
            )
        }
        // --------------------------------------------------
    }
}