package com.example.lovewall.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lovewall.ui.viewmodel.ProfileView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSignedOut: () -> Unit,
    onBack: () -> Unit,
    vm: ProfileView = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Signed in as:", style = MaterialTheme.typography.labelLarge)
            Text(vm.email() ?: "Unknown", style = MaterialTheme.typography.titleMedium)

            HorizontalDivider()

            Text("Offline mode:", style = MaterialTheme.typography.labelLarge)
            Text("If you lose internet, LoveWall shows cached messages & previous book results from Room.")

            Spacer(Modifier.height(12.dp))

            Button(onClick = { vm.signOut(); onSignedOut() }, modifier = Modifier.fillMaxWidth()) {
                Text("Sign out")
            }
        }
    }
}