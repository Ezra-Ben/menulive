package com.example.menulive.ui.vendor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.MenuItem
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.example.menulive.viewmodel.vendor.menu.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(vendorUserId: String) {
    val appFactory   = rememberAppViewModelFactory(userId = vendorUserId)
    val viewModel    : MenuViewModel = viewModel(factory = appFactory)
    val uiState      by viewModel.uiState.collectAsState()

    var searchQuery      by remember { mutableStateOf("") }
    var showAddDialog    by remember { mutableStateOf(false) }
    var itemToEdit       by remember { mutableStateOf<MenuItem?>(null) }
    var showDeleteDialog by remember { mutableStateOf<MenuItem?>(null) }

    val filtered = uiState.menuItems.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Menu Management",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 22.sp
                    )
                },
                actions = {
                    if (uiState.restaurantId != null) {
                        Button(
                            onClick = { showAddDialog = true },
                            shape   = RoundedCornerShape(12.dp),
                            enabled = !uiState.isLoading
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Item", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                if (uiState.restaurantId == null && !uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Please create a restaurant first to manage menu.")
                    }
                } else {
                    OutlinedTextField(
                        value         = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier      = Modifier.fillMaxWidth(),
                        placeholder   = { Text("Search menu items") },
                        leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape         = RoundedCornerShape(12.dp),
                        singleLine    = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filtered) { item ->
                            VendorMenuItemCard(
                                item     = item,
                                onEdit   = { itemToEdit = item },
                                onDelete = { showDeleteDialog = item }
                            )
                        }
                    }
                }
            }
            
            if (uiState.isLoading) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }

    if ((showAddDialog || itemToEdit != null) && uiState.restaurantId != null) {
        AddEditMenuItemDialog(
            itemToEdit = itemToEdit,
            onDismiss  = {
                showAddDialog = false
                itemToEdit    = null
            },
            onConfirm = { name, categoryId, price, description, status, quantity, newImageUri ->
                if (itemToEdit != null) {
                    viewModel.updateMenuItem(
                        itemToEdit!!.copy(
                            name               = name,
                            categoryId         = categoryId,
                            price              = price,
                            description        = description,
                            availabilityStatus = status,
                            quantityRemaining  = quantity
                        ),
                        newImageUri
                    )
                    itemToEdit = null
                } else {
                    viewModel.addMenuItem(
                        MenuItem(
                            menuItemId         = "item_${System.currentTimeMillis()}",
                            restaurantId       = uiState.restaurantId!!,
                            name               = name,
                            categoryId         = categoryId,
                            price              = price,
                            description        = description,
                            imageUrl           = "",
                            availabilityStatus = status,
                            quantityRemaining  = quantity,
                            isActive           = true
                        ),
                        newImageUri
                    )
                    showAddDialog = false
                }
            }
        )
    }

    showDeleteDialog?.let { item ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title            = { Text("Remove Item") },
            text             = { Text("Are you sure you want to remove \"${item.name}\"?") },
            confirmButton    = {
                Button(
                    onClick = {
                        viewModel.deleteMenuItem(item)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun VendorMenuItemCard(
    item    : MenuItem,
    onEdit  : () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    modifier   = Modifier.fillMaxWidth()
                )
                Text(
                    "Qty: ${item.quantityRemaining} • ${"%,d".format(item.price)} UGX",
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMenuItemDialog(
    itemToEdit: MenuItem?,
    onDismiss : () -> Unit,
    onConfirm : (String, Int, Int, String, AvailabilityStatus, Int, Uri?) -> Unit
) {
    var name           by remember { mutableStateOf(itemToEdit?.name              ?: "") }
    var categoryId     by remember { mutableStateOf(itemToEdit?.categoryId        ?: 1) }
    var price          by remember { mutableStateOf(itemToEdit?.price?.toString() ?: "") }
    var description    by remember { mutableStateOf(itemToEdit?.description       ?: "") }
    var quantity       by remember { mutableStateOf(itemToEdit?.quantityRemaining?.toString() ?: "") }
    var status         by remember { mutableStateOf(itemToEdit?.availabilityStatus ?: AvailabilityStatus.AVAILABLE) }
    var imageUri       by remember { mutableStateOf<Uri?>(null) }
    var existingUrl    by remember { mutableStateOf(itemToEdit?.imageUrl ?: "") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var statusExpanded   by remember { mutableStateOf(false) }

    val categoryOptions = listOf(
        1 to "Main Food",
        2 to "Fast Food",
        3 to "Drinks",
        4 to "Snacks"
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape  = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    if (itemToEdit != null) "Edit Menu Item" else "Add Menu Item",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Category Selection
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = categoryOptions.find { it.first == categoryId }?.second ?: "Select Category",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categoryOptions.forEach { (id, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    categoryId = id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (UGX)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Status Selection
                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = it }
                ) {
                    OutlinedTextField(
                        value = status.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Availability") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        AvailabilityStatus.entries.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.name) },
                                onClick = {
                                    status = s
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (imageUri != null || existingUrl.isNotEmpty()) "Change Image" else "Select Image")
                }
                
                if (imageUri != null || existingUrl.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = imageUri ?: existingUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val priceInt = price.toIntOrNull() ?: 0
                            val qtyInt = quantity.toIntOrNull() ?: 0
                            if (name.isNotBlank() && priceInt > 0) {
                                onConfirm(name, categoryId, priceInt, description, status, qtyInt, imageUri)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
