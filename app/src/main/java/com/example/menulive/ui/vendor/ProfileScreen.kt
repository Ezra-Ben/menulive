package com.example.menulive.ui.vendor

package com.example.menulive.ui.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.Category
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.vendor.profile.RestaurantProfileViewModel

@Composable
fun RestaurantProfileScreen(
    viewModel: RestaurantProfileViewModel = viewModel()
) {
    if (viewModel.restaurant == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Restaurant not found")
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
        selectedCategories = viewModel.selectedCategories,
        availableCategories = viewModel.availableCategories,
        hasChanges = viewModel.hasChanges,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onContactNumberChange = viewModel::onContactNumberChange,
        onPhysicalAddressChange = viewModel::onPhysicalAddressChange,
        onOpeningHoursChange = viewModel::onOpeningHoursChange,
        onImageUrlChange = viewModel::onImageUrlChange,
        onToggleCategory = viewModel::toggleCategory,
        onSave = viewModel::saveChanges,
        onDiscard = viewModel::discardChanges
    )
}

@Composable
fun RestaurantProfileContent(
    name: String,
    description: String,
    contactNumber: String,
    physicalAddress: String,
    openingHours: String,
    imageUrl: String,
    selectedCategories: List<Category>,
    availableCategories: List<Category>,
    hasChanges: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onContactNumberChange: (String) -> Unit,
    onPhysicalAddressChange: (String) -> Unit,
    onOpeningHoursChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onToggleCategory: (Category) -> Unit,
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

        item {
            Text("Categories", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            CategorySelector(
                available = availableCategories,
                selected = selectedCategories,
                onToggle = onToggleCategory
            )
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

@Composable
fun CategorySelector(
    available: List<com.example.menulive.data.model.Category>,
    selected: List<Category>,
    onToggle: (Category) -> Unit
) {

    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        available.forEach { category ->
            val isSelected = selected.contains(category)
            FilterChip(
                selected = isSelected,
                onClick = { onToggle(category) },
                label =  {Text(category.name)},
                shape = RoundedCornerShape(50)
            )
        }
    }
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
            selectedCategories = listOf(Category.FASTFOOD),
            availableCategories = Category.entries,
            hasChanges = true,
            onNameChange = {},
            onDescriptionChange = {},
            onContactNumberChange = {},
            onPhysicalAddressChange = {},
            onOpeningHoursChange = {},
            onImageUrlChange = {},
            onToggleCategory = {},
            onSave = {},
            onDiscard = {}
        )
    }
}
