package com.example.menulive.ui.components.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.data.model.UserRole
import com.example.menulive.viewmodel.auth.AuthViewModel
import com.example.menulive.viewmodel.rememberAppViewModelFactory

@Composable
fun SignInScreen(onSignIn: () -> Unit, onSignUp: () -> Unit) {
    val appFactory = rememberAppViewModelFactory()
    val authViewModel: AuthViewModel = viewModel(factory = appFactory)
    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onSignIn()
        }
    }

    var phone    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        Text("Welcome Back", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Sign in to continue", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(36.dp))
        Text("Phone Number", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value         = phone,
            onValueChange = { phone = it },
            placeholder   = "+256 700 000 000",
            icon          = Icons.Default.Phone,
            keyboardType  = KeyboardType.Phone
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text("Password", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value         = password,
            onValueChange = { password = it },
            placeholder   = "Enter password",
            icon          = Icons.Default.Lock,
            isPassword    = true
        )
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick  = { authViewModel.signIn(phone) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Sign In", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(28.dp))
        OrDivider()
        Spacer(modifier = Modifier.height(16.dp))
        GoogleButton()
        Spacer(modifier = Modifier.height(28.dp))
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text("Don't have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            TextButton(
                onClick        = onSignUp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Sign Up", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun CreateAccountScreen(onSignUp: () -> Unit) {
    val appFactory = rememberAppViewModelFactory()
    val authViewModel: AuthViewModel = viewModel(factory = appFactory)
    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onSignUp()
        }
    }

    var email    by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Sign up to get started", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(36.dp))
        Text("Email", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value         = email,
            onValueChange = { email = it },
            placeholder   = "your@email.com",
            icon          = Icons.Default.Email,
            keyboardType  = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text("Phone Number", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value         = phone,
            onValueChange = { phone = it },
            placeholder   = "+256 700 000 000",
            icon          = Icons.Default.Phone,
            keyboardType  = KeyboardType.Phone
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text("Password", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value         = password,
            onValueChange = { password = it },
            placeholder   = "Enter password",
            icon          = Icons.Default.Lock,
            isPassword    = true
        )
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick  = { authViewModel.signUp(email, phone, UserRole.CUSTOMER) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Sign Up", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(28.dp))
        OrDivider()
        Spacer(modifier = Modifier.height(16.dp))
        GoogleButton()
    }
}

@Composable
fun EnableLocationScreen(onAllow: () -> Unit, onSkip: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier         = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.Default.LocationOn,
                contentDescription = null,
                modifier           = Modifier.size(56.dp),
                tint               = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text("Enable Location", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "To find the best restaurants near you, we need access to your location.",
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            fontSize  = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "You can always change this in settings.",
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            fontSize  = 14.sp
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick  = onAllow,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Allow Location Access", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick  = onSkip,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text("Skip for Now", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}