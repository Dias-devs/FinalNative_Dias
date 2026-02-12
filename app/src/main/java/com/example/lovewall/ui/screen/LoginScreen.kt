package com.example.lovewall.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lovewall.ui.viewmodel.LoginView

@Composable
fun LoginScreen(
    onAuthed: () -> Unit,
    vm: LoginView = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("LoveWall", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text("Sign in to spread kindness 💛", style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.email,
                onValueChange = vm::onEmail,
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = vm::onPassword,
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { vm.signIn(onAuthed) },
                    enabled = !state.isLoading,
                    modifier = Modifier.weight(1f)
                ) { Text("Sign In") }

                OutlinedButton(
                    onClick = { vm.signUp(onAuthed) },
                    enabled = !state.isLoading,
                    modifier = Modifier.weight(1f)
                ) { Text("Sign Up") }
            }

            if (state.isLoading) {
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Tip: Use a real email format. Password min is enforced by Firebase.",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}