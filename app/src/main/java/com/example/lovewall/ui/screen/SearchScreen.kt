package com.example.lovewall.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.lovewall.domain.model.Book
import com.example.lovewall.ui.viewmodel.SearchUiState
import com.example.lovewall.ui.viewmodel.SearchView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    initialQuery: String,
    onBack: () -> Unit,
    vm: SearchView = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(initialQuery) { vm.setInitialQueryIfEmpty(initialQuery) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search books") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            OutlinedTextField(
                value = when (state) {
                    is SearchUiState.Loading -> (state as SearchUiState.Loading).query
                    is SearchUiState.Success -> (state as SearchUiState.Success).query
                    else -> ""
                },
                onValueChange = vm::onQueryChange,
                label = { Text("Search (debounced)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            when (state) {
                SearchUiState.EmptyQuery -> Text("Type something like: kindness, hope, happiness…")
                is SearchUiState.Error -> Text((state as SearchUiState.Error).message, color = MaterialTheme.colorScheme.error)
                is SearchUiState.Loading -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator() }
                }
                is SearchUiState.Success -> {
                    val s = state as SearchUiState.Success
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                        items(s.items, key = { it.id }) { b ->
                            BookRow(b)
                        }
                        item {
                            if (s.canLoadMore) {
                                Button(onClick = vm::loadMore, modifier = Modifier.fillMaxWidth()) {
                                    Text("Load more (page ${s.page + 1})")
                                }
                            } else {
                                Text("End of results.", modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookRow(book: Book) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text(book.author, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}