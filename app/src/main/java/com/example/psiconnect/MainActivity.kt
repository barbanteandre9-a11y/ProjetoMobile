package com.example.psiconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.psiconnect.data.local.database.DatabaseProvider
import com.example.psiconnect.data.remote.api.RetrofitClient
import com.example.psiconnect.data.repository.PsiConnectRepositoryImpl
import com.example.psiconnect.navigation.MainNavigation
import com.example.psiconnect.ui.theme.PsiConnectTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PsiConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                    ) {
                        AppRoot()
                    }
                }
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context.applicationContext)
    val repository = remember {
        PsiConnectRepositoryImpl(
            usuarioDao = database.usuarioDao(),
            horarioDao = database.horarioDao(),
            consultaDao = database.consultaDao(),
            apiService = RetrofitClient.apiService
        )
    }

    MainNavigation(repository = repository)
}
