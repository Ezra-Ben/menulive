package com.example.menulive.ui.components.auth

import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.R
import com.example.menulive.data.model.UserRole
import com.example.menulive.viewmodel.auth.AuthViewModel
import com.example.menulive.viewmodel.location.LocationViewModel
import com.example.menulive.viewmodel.rememberAppViewModelFactory
import com.google.accompanist.permissions.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

@Composable
fun SignIn(
    authViewModel: AuthViewModel,
    onSignIn: (UserRole) -> Unit,
    onSignUp: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isAuthenticated, uiState.currentUser) {
        if (uiState.isAuthenticated && uiState.currentUser != null) {
            onSignIn(uiState.currentUser!!.role)
        }
    }

    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnCompleteListener { authResult ->
                        if (authResult.isSuccessful) {
                            authResult.result.user?.let {
                                // Default to CUSTOMER if user is completely new (no Firestore doc)
                                // If user exists, AuthViewModel/Repository will fetch the correct role
                                authViewModel.onGoogleSignInSuccess(it, UserRole.CUSTOMER)
                            }
                        }
                    }
            } catch (e: ApiException) {
                // Error handled in AuthViewModel error state if needed
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        Text("Welcome Back", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Sign in to continue", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(36.dp))
        
        if (uiState.error != null) {
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Text("Email", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "your@email.com",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text("Password", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Enter password",
            icon = Icons.Default.Lock,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick = { authViewModel.signIn(email, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text("Sign In", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        OrDivider()
        Spacer(modifier = Modifier.height(16.dp))
        
        GoogleButton(onClick = {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            val googleSignInClient = GoogleSignIn.getClient(context, gso)
            launcher.launch(googleSignInClient.signInIntent)
        })
        
        Spacer(modifier = Modifier.height(28.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            TextButton(onClick = onSignUp, contentPadding = PaddingValues(0.dp)) {
                Text("Sign Up", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun SignUp(
    authViewModel: AuthViewModel,
    onSignUp: (UserRole) -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isAuthenticated, uiState.currentUser) {
        if (uiState.isAuthenticated && uiState.currentUser != null) {
            onSignUp(uiState.currentUser!!.role)
        }
    }

    var fullName by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnCompleteListener { authResult ->
                        if (authResult.isSuccessful) {
                            authResult.result.user?.let {
                                authViewModel.onGoogleSignInSuccess(it, selectedRole)
                            }
                        }
                    }
            } catch (e: ApiException) {}
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = MaterialTheme.colorScheme.onBackground)
        Text("Sign up to get started", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(24.dp))
        
        if (uiState.error != null) {
            Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 16.dp))
        }

        Text("I am a:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selectedRole == UserRole.CUSTOMER, onClick = { selectedRole = UserRole.CUSTOMER })
            Text("Customer")
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(selected = selectedRole == UserRole.VENDOR, onClick = { selectedRole = UserRole.VENDOR })
            Text("Vendor")
        }

        Spacer(modifier = Modifier.height(20.dp))
        AuthTextField(fullName, { fullName = it }, "Full Name", Icons.Default.Person)
        Spacer(modifier = Modifier.height(20.dp))
        AuthTextField(phone, { phone = it }, "Phone Number", Icons.Default.Phone, KeyboardType.Phone)
        Spacer(modifier = Modifier.height(20.dp))
        AuthTextField(email, { email = it }, "Email", Icons.Default.Email, KeyboardType.Email)
        Spacer(modifier = Modifier.height(20.dp))
        AuthTextField(password, { password = it }, "Password", Icons.Default.Lock, isPassword = true)
        
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick = { authViewModel.signUp(fullName, email, phone, password, selectedRole) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text("Sign Up", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        OrDivider()
        Spacer(modifier = Modifier.height(16.dp))
        
        GoogleButton(onClick = {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            val googleSignInClient = GoogleSignIn.getClient(context, gso)
            launcher.launch(googleSignInClient.signInIntent)
        })
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun EnableLocationScreen(
    userId: String,
    onLocationSaved: () -> Unit,
    onSkip: () -> Unit
) {
    val appFactory = rememberAppViewModelFactory(userId = userId)
    val viewModel: LocationViewModel = viewModel(factory = appFactory)
    val uiState by viewModel.uiState.collectAsState()

    // 1. Create a permission state
    val locationPermissionState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onLocationSaved()
            viewModel.resetState()
        }
    }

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
        Spacer(modifier = Modifier.height(48.dp))
        
        if (uiState.error != null) {
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick  = {
                if (locationPermissionState.allPermissionsGranted) {
                    viewModel.autoDetectAndSaveLocation(userId)
                } else {
                    locationPermissionState.launchMultiplePermissionRequest()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            enabled  = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = if (locationPermissionState.allPermissionsGranted) "Allow Location Access" else "Grant Permissions",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        // Show rationale if needed
        if (locationPermissionState.shouldShowRationale) {
            Text(
                text = "Location access is needed to show nearby restaurants.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick  = onSkip,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape    = RoundedCornerShape(16.dp),
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            enabled  = !uiState.isLoading
        ) {
            Text("Skip for Now", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
