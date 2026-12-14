package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.DpsRepository
import com.example.ui.DpsApp
import com.example.ui.DpsViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.authStateFlow
import com.example.ui.theme.DiezzelPowerTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        DiezzelPowerTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { /* AuthStateListener updates currentUser automatically */ }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: DpsViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        DpsViewModel(
                            repository = DpsRepository(db = db, auth = auth),
                            currentUserId = uid,
                        )
                    }
                },
            )
            DpsApp(
                viewModel = viewModel,
                userEmail = user.email,
                userDisplayName = user.displayName,
            )
        }
    }
}
