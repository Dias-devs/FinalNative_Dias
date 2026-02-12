package com.example.lovewall.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lovewall.ui.viewmodel.FeedView
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onOpenDetails: (String) -> Unit,
    onCreate: () -> Unit,
    onFavorites: () -> Unit,
    onProfile: () -> Unit,
    vm: FeedView = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LoveWall") },
                actions = {
                    IconButton(onClick = onFavorites) { Icon(Icons.Filled.Favorite, contentDescription = "Favorites") }
                    IconButton(onClick = onProfile) { Icon(Icons.Filled.Person, contentDescription = "Profile") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreate) {
                Icon(Icons.Filled.Add, contentDescription = "Create")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp)) }

            if (state.messages.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("No messages yet.\nBe the first to post something kind 💛")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.messages, key = { it.id }) { msg ->
                        MessageCard(
                            text = msg.text,
                            author = msg.authorName,
                            createdAt = msg.createdAt,
                            likeCount = msg.likeCount,
                            isFavorite = state.favorites.contains(msg.id),
                            onClick = { onOpenDetails(msg.id) },
                            onLike = { vm.toggleLike(msg.id) },
                            onFavorite = { vm.toggleFavorite(msg.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageCard(
    text: String,
    author: String,
    createdAt: Long,
    likeCount: Int,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onLike: () -> Unit,
    onFavorite: () -> Unit
) {
    val df = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(text, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text("by $author • ${df.format(Date(createdAt))}", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onLike) { Text("Like ($likeCount)") }
                IconButton(onClick = onFavorite) {
                    if (isFavorite) Icon(Icons.Filled.Favorite, contentDescription = "Unfavorite")
                    else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favorite")
                }
            }
        }
    }
}