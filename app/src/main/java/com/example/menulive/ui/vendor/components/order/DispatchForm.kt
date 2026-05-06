package com.example.menulive.ui.vendor.components.order

package com.example.menulive.ui.vendor.components.orders

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DispatchForm(
    deliveryName: String,
    deliveryPhone: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val canConfirm = deliveryName.isNotBlank() && deliveryPhone.isNotBlank()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Delivery Person Details", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = deliveryName, onValueChange = onNameChange, label = { Text("Name") })
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = deliveryPhone, onValueChange = onPhoneChange, label = { Text("Phone Number") })
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onConfirm, enabled = canConfirm, modifier = Modifier.fillMaxWidth()) {
                Text("Confirm Dispatch")
            }
        }
    }
}