package com.example.menulive.ui.components.location

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.viewmodel.location.LocationViewModel
import com.example.menulive.viewmodel.rememberAppViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionScreen(
    userId: String,
    onLocationConfirmed: () -> Unit,
    viewModel: LocationViewModel = viewModel(factory = rememberAppViewModelFactory(userId))
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Set Delivery Location", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onLocationConfirmed) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
            SavedAddressesContent(
                userId = userId,
                currentAddress = uiState.address,
                viewModel = viewModel,
                onLocationConfirmed = onLocationConfirmed
            )
        }
    }
}