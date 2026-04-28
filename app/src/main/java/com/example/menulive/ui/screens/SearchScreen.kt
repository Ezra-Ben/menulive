package com.example.menulive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.menulive.ui.theme.MenuLiveTheme


@Composable
fun SearchScreen(){
    var searchItem by remember{mutableStateOf("")}
    Column(
        modifier=Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment=Alignment.CenterHorizontally

    ){
        Row(
            modifier=Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(20.dp)
        ) {
            TextField(
                modifier=Modifier.fillMaxWidth(),
                value = searchItem,
                onValueChange ={ searchItem = it },
                placeholder = { Text("Search food or restaurant")},
                leadingIcon = { Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search icon"
                )},
                colors=TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFFFF0F3),
                    unfocusedContainerColor =Color(0xFFFFF0F3)
                )
            )
        }
        Icon(
            imageVector=Icons.Default.Search,
            contentDescription="Search lens"
        )
        Text(text="Start typing to search for food ")

    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    MenuLiveTheme {
        SearchScreen()
        }
    }
