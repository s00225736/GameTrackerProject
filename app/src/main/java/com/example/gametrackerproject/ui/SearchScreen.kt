package com.example.gametrackerproject.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gametrackerproject.data.DataSource
import com.example.gametrackerproject.ui.components.StarRatingDisplay

/**
 * Search and filter screen querying both the user's Room logs
 * and the built-in game catalog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    onGameClick: (Int) -> Unit,
    onCatalogGameClick: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val allGames by viewModel.allGames.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }

    val statusFilters = listOf("All") + DataSource.statuses

    // 1. Filter games already saved in Room
    val filteredLoggedGames = remember(allGames, searchQuery, selectedStatus) {
        allGames.filter { game ->
            val matchesQuery = searchQuery.isBlank() ||
                    game.title.contains(searchQuery.trim(), ignoreCase = true) ||
                    game.platform.contains(searchQuery.trim(), ignoreCase = true)
            val matchesStatus = selectedStatus == "All" || game.status == selectedStatus
            matchesQuery && matchesStatus
        }
    }

    // 2. Filter catalog games not yet logged in Room (shown when status filter is "All")
    val filteredCatalogGames = remember(allGames, searchQuery, selectedStatus) {
        if (selectedStatus != "All") {
            emptyList()
        } else {
            val loggedTitles = allGames.map { it.title.lowercase() }.toSet()
            DataSource.sampleGames.filter { suggestion ->
                suggestion.title.lowercase() !in loggedTitles &&
                        (searchQuery.isBlank() ||
                                suggestion.title.contains(searchQuery.trim(), ignoreCase = true) ||
                                suggestion.defaultPlatform.contains(searchQuery.trim(), ignoreCase = true))
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Search Games") },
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
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by title or platform...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusFilters) { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredLoggedGames.isEmpty() && filteredCatalogGames.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No matching games found",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Try a different title or status filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Section 1: Games already saved in your Room database
                    if (filteredLoggedGames.isNotEmpty()) {
                        item {
                            Text(
                                text = "Your Logged Games",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(filteredLoggedGames, key = { it.id }) { game ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onGameClick(game.id.toInt()) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = game.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${game.platform} • ${game.status}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                    StarRatingDisplay(
                                        rating = game.rating,
                                        onRatingSelected = {}
                                    )
                                }
                            }
                        }
                    }

                    // Section 2: Unlogged games from the catalog (tap to pre-fill LogGameScreen)
                    if (filteredCatalogGames.isNotEmpty()) {
                        item {
                            Text(
                                text = "Game Catalog (Tap to Log)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(filteredCatalogGames, key = { it.title }) { suggestion ->
                            OutlinedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCatalogGameClick(
                                            suggestion.title,
                                            suggestion.defaultPlatform
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = suggestion.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = suggestion.defaultPlatform,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Log ${suggestion.title}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}