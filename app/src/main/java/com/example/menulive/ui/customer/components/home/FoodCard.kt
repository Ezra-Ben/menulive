package com.example.menulive.ui.customer.components.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.MenuItem

@Composable
fun FoodCard(
    menuItem: MenuItem,
    restaurantName: String,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .width(180.dp)
            .border(
                1.dp, 
                MaterialTheme.colorScheme.outlineVariant, 
                RoundedCornerShape(16.dp)
            )
            .background(
                MaterialTheme.colorScheme.surface, 
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
    ) {
        // Since we are using local resource IDs as strings in our mock data
        val imageResId = menuItem.imageUrl.toIntOrNull() ?: 0

        Image(
            painter = painterResource(id = imageResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp
                    )
                )
        )

        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = menuItem.name,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = restaurantName,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${menuItem.price} UGX",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                val (statusText, statusColor, containerColor) = when (menuItem.availabilityStatus) {
                    AvailabilityStatus.AVAILABLE -> Triple("Available", MaterialTheme.colorScheme.onTertiaryContainer, MaterialTheme.colorScheme.tertiaryContainer)
                    AvailabilityStatus.PREPARING -> Triple("Preparing", MaterialTheme.colorScheme.onSecondaryContainer, MaterialTheme.colorScheme.secondaryContainer)
                    AvailabilityStatus.NOT_AVAILABLE -> Triple("Unavailable", MaterialTheme.colorScheme.onErrorContainer, MaterialTheme.colorScheme.errorContainer)
                }

                Box(
                    modifier = Modifier
                        .background(
                            containerColor,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        color = statusColor
                    )
                }
            }
        }
    }
}
