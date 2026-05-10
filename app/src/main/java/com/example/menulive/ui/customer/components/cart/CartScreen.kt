package com.example.menulive.ui.customer.components.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.model.OrderType
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.viewmodel.customer.cart.CartViewModel
import androidx.compose.ui.tooling.preview.Preview





@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onOrderPlaced: () -> Unit,
    onChangeAddress: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    val savedAddress by viewModel.savedAddress.collectAsState()

    CartScreenContent(
        cartItems = uiState.items,
        orderType = viewModel.orderType,
        deliveryAddress = savedAddress,
        total = uiState.totalAmount,
        canCheckout = uiState.canCheckout,
        onIncrement = { viewModel.incrementQuantity(it) },
        onDecrement = { viewModel.decrementQuantity(it) },
        onRemove = { viewModel.removeFromCart(it) },
        onOrderTypeChange = { viewModel.updateOrderType(it) },
        onAddressChange = onChangeAddress,
        onPlaceOrder = {
            viewModel.placeOrder()
            onOrderPlaced()
        }
    )
}

@Composable
fun CartScreenContent(
    cartItems: List<CartItem>,
    orderType: OrderType,
    deliveryAddress: String,
    total: Double,
    canCheckout: Boolean,
    onIncrement: (CartItem) -> Unit,
    onDecrement: (CartItem) -> Unit,
    onRemove: (CartItem) -> Unit,
    onOrderTypeChange: (OrderType) -> Unit,
    onAddressChange: () -> Unit,
    onPlaceOrder: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Your Cart",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))


        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Your cart is empty",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            return
        }

    LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cartItems) { cartItem ->
            CartItemCard(
                cartItem = cartItem,
                onIncrement = { onIncrement(cartItem) },
                onDecrement = { onDecrement(cartItem) },
                onRemove = { onRemove(cartItem) }
            )
        }
    }

        Spacer(modifier = Modifier.height(16.dp))


        Text(text = "Order Type", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OrderTypeButton(
                label = "Pickup",
                selected = orderType == OrderType.PICKUP,
                onClick = { onOrderTypeChange(OrderType.PICKUP) },
                modifier = Modifier.weight(1f)
            )
            OrderTypeButton(
                label = "Delivery",
                selected = orderType == OrderType.DELIVERY,
                onClick = { onOrderTypeChange(OrderType.DELIVERY) },
                modifier = Modifier.weight(1f)
            )
        }


        if (orderType == OrderType.DELIVERY) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Deliver to:",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))


            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deliveryAddress.ifEmpty { "No address saved" },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onAddressChange) {
                        Text("Change")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        HorizontalDivider()

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Total", style = MaterialTheme.typography.titleMedium)
            Text("UGX $total", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPlaceOrder,
            modifier = Modifier.fillMaxWidth(),
            enabled = canCheckout,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Confirm Order")
        }
    }
}

@Composable
fun CartItemCard(
    cartItem: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item name + subtotal
            Column(modifier = Modifier.weight(1f)) {
                Text(cartItem.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "UGX ${cartItem.subtotal}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Decrement / quantity / increment
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    enabled = cartItem.quantity > 1   // greyed out at 1
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }

                Text(
                    text = "${cartItem.quantity}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.widthIn(min = 24.dp),
                )

                IconButton(onClick = onIncrement) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }

            // Delete button
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove item",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}



@Composable
fun OrderTypeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(label)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(label)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    val sampleItems = listOf(
        CartItem(
            cartItemId = "item_1",
            cartId = "cart_1",
            menuItemId = "menu_1",

            name = "Rolex",
            unitPrice = 5000.00,
            quantity = 2

        ),
        CartItem(
            cartItemId = "item_2",
            cartId = "cart_1",
            menuItemId = "menu_2",

            name = "Chips",
            unitPrice = 8000.00,
            quantity = 1
        )
    )

    MenuLiveTheme {
        CartScreenContent(
            cartItems = sampleItems,
            orderType = OrderType.DELIVERY,
            deliveryAddress = "Kampala Road, Nakasero",
            total = 18000.00,
            canCheckout = true,
            onIncrement = {},
            onDecrement = {},
            onRemove = {},
            onOrderTypeChange = {},
            onAddressChange = {},
            onPlaceOrder = {}
        )
    }
}