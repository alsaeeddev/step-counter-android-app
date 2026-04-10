package com.alsaeeddev.stepcount

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alsaeeddev.stepcount.data.StepDataStore
import com.alsaeeddev.stepcount.service.StepService
import com.alsaeeddev.stepcount.ui.StepCounterScreen
import com.alsaeeddev.stepcount.ui.StepViewModel
import com.alsaeeddev.stepcount.ui.theme.StepCountTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StepCountTheme {
                val context = LocalContext.current
                val stepDataStore = remember { StepDataStore(context) }
                
                val viewModel: StepViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return StepViewModel(stepDataStore) as T
                        }
                    }
                )

                PermissionHandler {
                    startStepService()
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StepCounterScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun startStepService() {
        val intent = Intent(this, StepService::class.java)
        startForegroundService(intent)
    }
}

@Composable
fun PermissionHandler(onPermissionGranted: () -> Unit) {
    val context = LocalContext.current
    val permissions = remember {
        mutableListOf<String>().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            onPermissionGranted()
        } else {
            Toast.makeText(context, "Permissions are required for step counting", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        val needsRequest = permissions.any {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needsRequest) {
            launcher.launch(permissions.toTypedArray())
        } else {
            onPermissionGranted()
        }
    }
}
