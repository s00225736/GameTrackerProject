package com.example.gametrackerproject.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gametrackerproject.data.DataSource
import com.example.gametrackerproject.ui.components.GamePhotoCard
import com.example.gametrackerproject.ui.components.GamePosterCard
import com.example.gametrackerproject.ui.components.StarRatingDisplay
import java.util.Locale

/**
 * Letterboxd-inspired Game Detail screen matching our wireframe:
 * 1. Top backdrop banner
 * 2. Left: Title, Year, Director, Description | Right: Vertical 2:3 Game Poster
 * 3. General Ratings card
 * 4. User's personal rating & log details (or "Log This Game" prompt if not logged yet)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameId: Int,
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    onEditGame: (Int) -> Unit,
    modifier: Modifier = Modifier,
    gameTitle: String = "",
    onLogNewGame: (String, String) -> Unit = { _, _ -> }
) {
    val allGames by viewModel.allGames.collectAsState()
    val gameById by viewModel.getGameById(gameId).collectAsState(initial = null)
    var showDeleteDialog by remember { mutableStateOf(false) }

    // If opened by ID, use that Room log; if opened from Search catalog, check if already logged
    val currentGame = if (gameId != -1) {
        gameById
    } else {
        allGames.find { it.title.equals(gameTitle.trim(), ignoreCase = true) }
    }

    val resolvedTitle = currentGame?.title ?: gameTitle

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Game Details") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate Back"
                    )
                }
            }
        )

        if (resolvedTitle.isBlank()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Loading game details...")
            }
        } else {
            val metadata = remember(resolvedTitle) {
                DataSource.findGameMetadata(resolvedTitle)
            }
            val displayYear = currentGame?.releaseYear?.ifBlank { metadata.releaseYear } ?: metadata.releaseYear
            val displayDirector = currentGame?.director?.ifBlank { metadata.director } ?: metadata.director
            val displayPlatform = currentGame?.platform ?: metadata.defaultPlatform

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Top Backdrop Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    metadata.accentColor,
                                    metadata.accentColor.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Text(
                        text = displayPlatform.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 2. Split Header: Info on Left, Vertical 2:3 Poster on Right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = resolvedTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "$displayYear • Directed by $displayDirector",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = metadata.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Vertical 2:3 Game Poster Card on the Right
                        GamePosterCard(
                            title = resolvedTitle,
                            releaseYear = displayYear,
                            platform = displayPlatform,
                            accentColor = metadata.accentColor,
                            posterResId = metadata.posterResId
                        )
                    }

                    // 3. General Community Ratings Card
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "General Rating",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f / 5.0", metadata.generalRating),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { metadata.generalRating / 5f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                        }
                    }

                    // 4. User Log Section (Shows existing log OR "Log This Game" if not logged yet)
                    if (currentGame != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Your Game Log",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                StarRatingDisplay(
                                    rating = currentGame.rating,
                                    onRatingSelected = {}
                                )

                                HorizontalDivider()

                                DetailRow(label = "Status", value = currentGame.status)
                                DetailRow(label = "Platform", value = currentGame.platform)
                                DetailRow(label = "Date Logged", value = currentGame.dateLogged)

                                HorizontalDivider()

                                Text(
                                    text = "Your Review",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentGame.review.ifBlank { "No review written for this game yet." },
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                // Display user's CameraX photo if captured
                                if (!currentGame.photoUri.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Your Captured Photo",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    GamePhotoCard(photoPath = currentGame.photoUri)
                                }
                            }
                        }

                        // Edit button -> opens LogGameScreen pre-filled with this saved log
                        Button(
                            onClick = { onEditGame(currentGame.id.toInt()) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Game Log")
                        }

                        // Delete button -> opens confirmation dialog before removing from Room
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Delete Game Log",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        // Game has not been logged by the user yet
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Your Game Log",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "You haven't logged this game yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { onLogNewGame(resolvedTitle, metadata.defaultPlatform) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log This Game")
                        }
                    }
                }
            }

            // Confirmation Dialog for Delete
            if (showDeleteDialog && currentGame != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Game Log") },
                    text = { Text("Are you sure you want to delete \"${currentGame.title}\"?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                viewModel.deleteGame(currentGame)
                                onNavigateBack()
                            }
                        ) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}