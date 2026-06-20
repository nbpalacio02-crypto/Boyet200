package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.AppHeader
import com.example.ui.screens.ClientDashboardScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CLIENT_PROFILES
import com.example.ui.viewmodel.EZBillViewModel
import com.example.ui.viewmodel.UserRole

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: EZBillViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        val activeRole by viewModel.activeRole.collectAsState()
        val currentClient by viewModel.selectedClient.collectAsState()

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          topBar = {
            AppHeader(
              viewModel = viewModel,
              activeRole = activeRole,
              currentClient = currentClient,
              profiles = CLIENT_PROFILES
            )
          }
        ) { innerPadding ->
          Box(
              modifier = Modifier
                  .fillMaxSize()
                  .padding(innerPadding)
          ) {
              if (activeRole == UserRole.CLIENT) {
                  ClientDashboardScreen(viewModel = viewModel)
              } else {
                  AdminDashboardScreen(viewModel = viewModel)
              }
          }
        }
      }
    }
  }
}

