package com.example.menulive.ui.vendor.components.dashboard

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.menulive.data.AppContainer
import com.example.menulive.data.model.Restaurant
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun CreateRestaurantScreen(
    vendorUserId: String,
    onRestaurantSaved: (String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AppContainer.getRestaurantRepository(context) }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var physicalAddress by remember { mutableStateOf("") }
    var openingHours by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUrl = uri?.toString().orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Create Restaurant",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { imagePickerLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Choose Restaurant Image")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Restaurant image preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Restaurant Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = physicalAddress,
            onValueChange = { physicalAddress = it },
            label = { Text("Physical Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = openingHours,
            onValueChange = { openingHours = it },
            label = { Text("Opening Hours") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contactNumber,
            onValueChange = { contactNumber = it },
            label = { Text("Contact Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val restaurant = Restaurant(
                    restaurantId = UUID.randomUUID().toString(),
                    ownerUserId = vendorUserId,
                    name = name.trim(),
                    imageUrl = imageUrl.trim(),
                    description = description.trim(),
                    rating = 0.0,
                    distance = 0.0,
                    physicalAddress = physicalAddress.trim(),
                    latitude = 0.0,
                    longitude = 0.0,
                    openingHours = openingHours.trim(),
                    contactNumber = contactNumber.trim(),
                    categories = emptyList()
                )

                scope.launch {
                    repository.insertRestaurant(restaurant)
                    onRestaurantSaved(restaurant.restaurantId)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = name.isNotBlank()
        ) {
            Text("Save Restaurant")
        }
    }
}