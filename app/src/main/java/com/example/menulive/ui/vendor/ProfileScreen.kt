package com.example.menulive.ui.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.vendor.profile.RestaurantProfileViewModel

@Composable
fun RestaurantProfileScreen(
    viewModel: RestaurantProfileViewModel
) {
    val restaurant by viewModel.restaurantState.collectAsState()

    if (restaurant == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    RestaurantProfileContent(
        name = viewModel.name,
        description = viewModel.description,
        contactNumber = viewModel.contactNumber,
        physicalAddress = viewModel.physicalAddress,
        openingHours = viewModel.openingHours,
        imageUrl = viewModel.imageUrl,
        categories = viewModel.categories,
        categoryInput = viewModel.categoryInput,
        onCategoryInputChange = viewModel::onCategoryInputChange,
        onAddCategory = viewModel::addCategory,
        onRemoveCategory = viewModel::removeCategory,
        hasChanges = viewModel.hasChanges,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onContactNumberChange = viewModel::onContactNumberChange,
        onPhysicalAddressChange = viewModel::onPhysicalAddressChange,
        onOpeningHoursChange = viewModel::onOpeningHoursChange,
        onImageUrlChange = viewModel::onImageUrlChange,
        onSave = viewModel::saveChanges,
        onDiscard = viewModel::discardChanges
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantProfileContent(
    name: String,
    description: String,
    contactNumber: String,
    physicalAddress: String,
    openingHours: String,
    imageUrl: String,
    categories: List<String>,
    categoryInput: String,
    onCategoryInputChange: (String) -> Unit,
    onAddCategory: () -> Unit,
    onRemoveCategory: (String) -> Unit,
    hasChanges: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onContactNumberChange: (String) -> Unit,
    onPhysicalAddressChange: (String) -> Unit,
    onOpeningHoursChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Restaurant Profile", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            ProfileTextField(
                value = name,
                onValueChange = onNameChange,
                label = "Restaurant Name"
            )
        }

        item {
            ProfileTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = "Description",
                singleLine = false,
                minLines = 3
            )
        }

        item {
            ProfileTextField(
                value = contactNumber,
                onValueChange = onContactNumberChange,
                label = "Contact Number"
            )
        }

        item {
            ProfileTextField(
                value = physicalAddress,
                onValueChange = onPhysicalAddressChange,
                label = "Physical Address"
            )
        }

        item {
            ProfileTextField(
                value = openingHours,
                onValueChange = onOpeningHoursChange,
                label = "Opening Hours (e.g. 08:00 - 22:00)"
            )
        }

        item {
            ProfileTextField(
                value = imageUrl,
                onValueChange = onImageUrlChange,
                label = "Image URL"
            )
        }

        // ── Categories ───────────────────────────────
        item {
            Text("Categories", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            // Type and add
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = onCategoryInputChange,
                    label = { Text("Add category") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Button(
                    onClick = onAddCategory,
                    enabled = categoryInput.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Add")
                }
            }


            if (categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        InputChip(
                            selected = false,
                            onClick = { onRemoveCategory(category) },
                            label = { Text(category) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove $category",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }
        }


        if (hasChanges) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDiscard,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Discard")
                    }
                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun RestaurantProfilePreview() {
    MenuLiveTheme {
        RestaurantProfileContent(
            name = "Chicken Palace",
            description = "The best grilled chicken in town.",
            contactNumber = "+256 700 000 001",
            physicalAddress = "Kampala Road, Nakasero",
            openingHours = "08:00 - 22:00",
            imageUrl = "",
            categories = listOf("Fast Food", "Grills"),
            categoryInput = "",
            onCategoryInputChange = {},
            onAddCategory = {},
            onRemoveCategory = {},
            hasChanges = true,
            onNameChange = {},
            onDescriptionChange = {},
            onContactNumberChange = {},
            onPhysicalAddressChange = {},
            onOpeningHoursChange = {},
            onImageUrlChange = {},
            onSave = {},
            onDiscard = {}
        )
    }
}