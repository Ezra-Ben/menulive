package com.example.menulive.ui.vendor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.MenuItem
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.example.menulive.viewmodel.vendor.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(restaurantId: String) {
    val appFactory   = rememberAppViewModelFactory(restaurantId = restaurantId)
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
                        fontSize   = 22.sp,
                        color      = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    Button(
                        onClick = { showAddDialog = true },
                        shape   = RoundedCornerShape(12.dp),
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Item", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier      = Modifier.fillMaxWidth(),
                    placeholder   = { Text("Search menu items", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    shape         = RoundedCornerShape(12.dp),
                    singleLine    = true,
                    colors        = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor    = MaterialTheme.colorScheme.outline,
                        focusedBorderColor      = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedContainerColor   = MaterialTheme.colorScheme.surfaceContainerLow
                    )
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
    }

    if (showAddDialog || itemToEdit != null) {
        AddEditMenuItemDialog(
            itemToEdit = itemToEdit,
            onDismiss  = {
                showAddDialog = false
                itemToEdit    = null
            },
            onConfirm = { name, categoryId, price, description, status, quantity ->
                if (itemToEdit != null) {
                    viewModel.updateMenuItem(
                        itemToEdit!!.copy(
                            name               = name,
                            categoryId         = categoryId,
                            price              = price,
                            description        = description,
                            availabilityStatus = status,
                            quantityRemaining  = quantity
                        )
                    )
                    itemToEdit = null
                } else {
                    viewModel.addMenuItem(
                        MenuItem(
                            menuItemId         = "item_${System.currentTimeMillis()}",
                            restaurantId       = restaurantId,
                            name               = name,
                            categoryId         = categoryId,
                            price              = price,
                            description        = description,
                            imageUrl           = "",
                            availabilityStatus = status,
                            quantityRemaining  = quantity,
                            isActive           = true
                        )
                    )
                    showAddDialog = false
                }
            }
        )
    }

    showDeleteDialog?.let { item ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title            = { Text("Remove Item", fontWeight = FontWeight.Bold) },
            text             = { Text("Are you sure you want to remove \"${item.name}\"?") },
            confirmButton    = {
                Button(
                    onClick = {
                        viewModel.deleteMenuItem(item)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.onError)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = null }) {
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
            Box(
                modifier         = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                val context    = LocalContext.current
                val imageResId = remember(item.imageUrl) {
                    context.resources.getIdentifier(
                        item.imageUrl,
                        "drawable",
                        context.packageName
                    )
                }
                if (imageResId != 0) {
                    Image(
                        painter            = painterResource(id = imageResId),
                        contentDescription = item.name,
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = ContentScale.Crop
                    )
                } else {
                    Text("🍽️", fontSize = 28.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                        color      = MaterialTheme.colorScheme.onSurface,
                        modifier   = Modifier.weight(1f)
                    )
                    val (badgeColor, textColor, badgeText) = when (item.availabilityStatus) {
                        AvailabilityStatus.AVAILABLE     -> Triple(MaterialTheme.colorScheme.primaryContainer,   MaterialTheme.colorScheme.onPrimaryContainer,   "Available")
                        AvailabilityStatus.NOT_AVAILABLE -> Triple(MaterialTheme.colorScheme.errorContainer,     MaterialTheme.colorScheme.onErrorContainer,     "Not Available")
                        AvailabilityStatus.PREPARING     -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, "Preparing")
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = badgeColor) {
                        Text(
                            text       = badgeText,
                            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize   = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color      = textColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Qty: ${item.quantityRemaining}",
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "${"%,d".format(item.price)} UGX",
                        color      = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp
                    )
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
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
    onConfirm : (String, Int, Int, String, AvailabilityStatus, Int) -> Unit
) {
    var name           by remember { mutableStateOf(itemToEdit?.name              ?: "") }
    var categoryId     by remember { mutableStateOf(itemToEdit?.categoryId        ?: 1) }
    var price          by remember { mutableStateOf(itemToEdit?.price?.toString() ?: "") }
    var description    by remember { mutableStateOf(itemToEdit?.description       ?: "") }
    var quantity       by remember { mutableStateOf(itemToEdit?.quantityRemaining?.toString() ?: "") }
    var status         by remember { mutableStateOf(itemToEdit?.availabilityStatus ?: AvailabilityStatus.AVAILABLE) }
    var statusExpanded by remember { mutableStateOf(false) }
    var imageUri       by remember { mutableStateOf<Uri?>(null) }
    var showError      by remember { mutableStateOf(false) }

    val context  = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    if (itemToEdit != null) "Edit Menu Item" else "Add Menu Item",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 20.sp,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Item Name
                Text("Item Name", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    modifier      = Modifier.fillMaxWidth(),
                    placeholder   = { Text("e.g., Grilled Chicken", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    shape         = RoundedCornerShape(12.dp),
                    singleLine    = true,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Category
                Text("Category", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                val categoryOptions = listOf(
                    1 to "Main Food",
                    2 to "Fast Food",
                    3 to "Drinks",
                    4 to "Snacks"
                )
                var categoryExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded         = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value         = categoryOptions.find { it.first == categoryId }?.second ?: "Main Food",
                        onValueChange = {},
                        readOnly      = true,
                        modifier      = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        shape         = RoundedCornerShape(12.dp),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    ExposedDropdownMenu(
                        expanded         = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categoryOptions.forEach { (id, name) ->
                            DropdownMenuItem(
                                text    = { Text(name) },
                                onClick = {
                                    categoryId       = id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Price
                Text("Price (UGX)", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value           = price,
                    onValueChange   = { price = it },
                    modifier        = Modifier.fillMaxWidth(),
                    placeholder     = { Text("15000", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape           = RoundedCornerShape(12.dp),
                    singleLine      = true,
                    colors          = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Quantity
                Text("Quantity Remaining", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value           = quantity,
                    onValueChange   = { quantity = it },
                    modifier        = Modifier.fillMaxWidth(),
                    placeholder     = { Text("e.g., 20", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape           = RoundedCornerShape(12.dp),
                    singleLine      = true,
                    colors          = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Description
                Text("Description", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    modifier      = Modifier.fillMaxWidth().height(100.dp),
                    placeholder   = { Text("Describe your dish...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Availability Status
                Text("Availability Status", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded         = statusExpanded,
                    onExpandedChange = { statusExpanded = it }
                ) {
                    OutlinedTextField(
                        value         = status.name.replace("_", " "),
                        onValueChange = {},
                        readOnly      = true,
                        modifier      = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        shape         = RoundedCornerShape(12.dp),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    ExposedDropdownMenu(
                        expanded         = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        AvailabilityStatus.entries.forEach { s ->
                            DropdownMenuItem(
                                text    = { Text(s.name.replace("_", " ")) },
                                onClick = { status = s; statusExpanded = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Image upload
                Text("Image", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        val bitmap = remember(imageUri) {
                            imageUri?.let { uri ->
                                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                    android.graphics.BitmapFactory.decodeStream(inputStream)
                                }
                            }
                        }
                        bitmap?.let {
                            Image(
                                bitmap             = it.asImageBitmap(),
                                contentDescription = null,
                                modifier           = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale       = ContentScale.Crop
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Click to upload image", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (showError) {
                    Text("Please fill in item name and price", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick  = onDismiss,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape    = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                    }
                    Button(
                        onClick = {
                            val priceInt    = price.toIntOrNull()    ?: 0
                            val quantityInt = quantity.toIntOrNull() ?: 0
                            if (name.isNotBlank() && priceInt > 0) {
                                onConfirm(name, categoryId, priceInt, description, status, quantityInt)
                                showError = false
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            if (itemToEdit != null) "Save Changes" else "Add Item",
                            color      = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}