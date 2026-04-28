package com.example.menulive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.menulive.data.orders
import com.example.menulive.ui.theme.MenuLiveTheme







@Composable
fun OrderHistoryScreen(){
    Column(modifier=Modifier
        .fillMaxSize()
        .padding(16.dp)
        ,horizontalAlignment= Alignment.CenterHorizontally){
        Row(modifier=Modifier
            .background(Color.White)
            .fillMaxWidth(),
            horizontalArrangement=Arrangement.Center
        ){
            Text(
                text="My Orders",
                modifier= Modifier
                    .padding(10.dp)


            )}
        LazyColumn{items(orders){order->
            Card(modifier=Modifier
                .padding(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )


            ){
                Column(modifier=Modifier.padding(10.dp)){
                    Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){
                        Text(order.restaurantName)
                        Text(order.orderStatus.toString())
                    }
                    Spacer(modifier=Modifier.height(5.dp))
                    Text(order.menuItem)
                    Spacer(modifier=Modifier.height(5.dp))
                    Row(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                        Text(order.timePlaced)
                        Text(order.orderID)
                    }
                    Spacer(modifier=Modifier.height(5.dp))
                    HorizontalDivider()
                    Row(modifier=Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                        Text("Total")
                        Text(order.total.toString())
                    }
                }}


        } }






    }
}

@Preview(showBackground = true)
@Composable
fun OrderHistoryScreenPreview() {
    MenuLiveTheme {
        OrderHistoryScreen()
        }
    }

