package com.example.menulive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.menulive.ui.theme.*

@Composable
fun AuthTextField(
    value         : String,
    onValueChange : (String) -> Unit,
    placeholder   : String,
    icon          : ImageVector,
    keyboardType  : KeyboardType = KeyboardType.Text,
    isPassword    : Boolean = false
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        modifier             = Modifier.fillMaxWidth(),
        placeholder          = { Text(placeholder, color = HintGray) },
        leadingIcon          = { Icon(icon, contentDescription = null, tint = HintGray) },
        visualTransformation = if (isPassword) PasswordVisualTransformation()
        else VisualTransformation.None,
        keyboardOptions      = KeyboardOptions(keyboardType = keyboardType),
        shape                = RoundedCornerShape(12.dp),
        singleLine           = true,
        colors               = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor    = Color.LightGray,
            focusedBorderColor      = OrangePrimary,
            unfocusedContainerColor = Color.White,
            focusedContainerColor   = Color.White
        )
    )
}

@Composable
fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
        Text("  Or continue with  ", color = HintGray, fontSize = 13.sp)
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
    }
}

@Composable
fun GoogleButton() {
    OutlinedButton(
        onClick  = {},
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape    = RoundedCornerShape(16.dp),
        border   = BorderStroke(1.dp, Color.LightGray)
    ) {
        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = DarkBrown)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Google", color = DarkBrown, fontSize = 15.sp)
    }
}