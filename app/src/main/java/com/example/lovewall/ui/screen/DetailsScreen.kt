package com.example.lovewall.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lovewall.ui.viewmodel.DetailsView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    messageId: String,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    vm: DetailsView = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(messageId) { vm.load(messageId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Message") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { pad ->
        val msg = state.message
        if (msg == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error ?: "Loading...")
            }
            return@Scaffold
        }

        val isFav = state.favorites.contains(msg.id)

        Column(
            Modifier.padding(pad).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(msg.text, style = MaterialTheme.typography.headlineSmall)
            Text("by ${msg.authorName}", style = MaterialTheme.typography.labelLarge)
            Text("Likes: ${msg.likeCount}", style = MaterialTheme.typography.labelLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { vm.toggleLike(msg.id) }) { Text("Like") }

                IconButton(onClick = { vm.toggleFavorite(msg.id) }) {
                    if (isFav) Icon(Icons.Filled.Favorite, contentDescription = "Unfavorite")
                    else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favorite")
                }

                IconButton(onClick = { vm.delete(msg.id, onBack) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }

            Spacer(Modifier.height(10.dp))

            val suggested = vm.suggestedQuery(msg.text)

            ElevatedButton(
                onClick = { suggested?.let(onSearch) },
                enabled = suggested != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (suggested != null) "Search books for good vibes"
                    else "Book suggestions disabled"
                )
            }

            if (suggested == null) {
                Text(
                    "This message contains unsafe language, so book search suggestions are disabled.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }


            Text(
                "Tags: " + msg.tags.joinToString(", ").ifBlank { "(none)" },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}