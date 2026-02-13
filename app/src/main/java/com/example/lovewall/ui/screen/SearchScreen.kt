package com.example.lovewall.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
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

    var textFieldValue by remember { mutableStateOf("") }
    LaunchedEffect(state) {
        textFieldValue = when (state) {
            is SearchUiState.Loading -> (state as SearchUiState.Loading).query
            is SearchUiState.Success -> (state as SearchUiState.Success).query
            is SearchUiState.Error -> (state as SearchUiState.Error).query
            SearchUiState.EmptyQuery -> textFieldValue
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search books") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {

            OutlinedTextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    vm.onQueryChange(it)
                },
                label = { Text("Search (debounced)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            when (val s = state) {
                SearchUiState.EmptyQuery -> {
                    Text("Type something like: kindness, hope, happiness…")
                }

                is SearchUiState.Loading -> {
                    if (s.itemsSoFar.isNotEmpty()) {
                        BooksList(
                            items = s.itemsSoFar,
                            canLoadMore = false,
                            nextPageLabel = "",
                            onLoadMore = {}
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator()
                    }
                }

                is SearchUiState.Error -> {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = { vm.retry() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Retry") }

                    if (s.itemsSoFar.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Showing previous results:", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(8.dp))
                        BooksList(
                            items = s.itemsSoFar,
                            canLoadMore = false,
                            nextPageLabel = "",
                            onLoadMore = {}
                        )
                    }
                }

                is SearchUiState.Success -> {
                    BooksList(
                        items = s.items,
                        canLoadMore = s.canLoadMore,
                        nextPageLabel = "Load more (page ${s.page + 1})",
                        onLoadMore = { vm.loadMore(state) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BooksList(
    items: List<Book>,
    canLoadMore: Boolean,
    nextPageLabel: String,
    onLoadMore: () -> Unit,
    loadMoreEnabled: Boolean = true
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { b ->
            BookRow(b)
        }
        item {
            if (canLoadMore) {
                Button(
                    onClick = onLoadMore,
                    enabled = loadMoreEnabled,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(nextPageLabel) }
            } else {
                Text("End of results.", modifier = Modifier.padding(8.dp))
            }
        }
    }
}

@Composable
private fun BookRow(book: Book) {
    val context = LocalContext.current

    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(book.coverUrl)
                    .crossfade(true)
                    .size(128)
                    .scale(Scale.FILL)
                    .build(),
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