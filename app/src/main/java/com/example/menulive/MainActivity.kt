package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.menulive.ui.theme.MenuliveTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Added MenuliveTheme wrapper for consistent styling
            MenuliveTheme {
                MenuliveApp()
            }
        }
    }
}

@Composable
fun MenuliveApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onTimeout = {
                navController.navigate("onboarding") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("onboarding") {
            OnboardingScreen(onFinish = {
                // Future: Navigate to Login/Signup
            })
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFD35400)), // Richer orange as seen in the image
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // White circle with tinted Restaurant icon
            Surface(
                modifier = Modifier.size(130.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFFD35400)
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            // App Name - Bold and prominent
            Text(
                text = "MenuLive",
                color = Color.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp
            )

            Spacer(Modifier.height(12.dp))

            // Tagline - Clean and centered
            Text(
                text = "Find food that's actually available",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F1))) {
        // Skip Button
        Text(
            text = "Skip",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 24.dp)
                .clickable { onFinish() },
            color = Color(0xFF6D4C41),
            fontWeight = FontWeight.Medium
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> OnboardingContent(
                        title = "Discover food near you",
                        desc = "Find the best restaurants and local food spots around Kampala in real-time",
                        icon = Icons.Default.LocationOn
                    )
                    1 -> OnboardingContent(
                        title = "See real-time availability",
                        desc = "Know exactly what's available right now before you visit or order",
                        icon = Icons.Default.AccessTime
                    )
                    2 -> OnboardingContent(
                        title = "Order and pick up without waiting",
                        desc = "Place your order ahead and pick up when it's ready. No more surprises!",
                        icon = Icons.Default.ShoppingBag
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pager Indicator
                Row(
                    modifier = Modifier.padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(3) { i ->
                        val color = if (pagerState.currentPage == i) Color(0xFFE67E22) else Color(0xFFFFDAB9)
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(width = if (pagerState.currentPage == i) 24.dp else 8.dp, height = 8.dp)
                                .background(color, RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Button
                Button(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE67E22)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (pagerState.currentPage == 2) "Get Started" else "Next",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingContent(title: String, desc: String, icon: ImageVector) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon in Circle
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Color(0xFFFFF0E0), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = Color(0xFFE67E22)
            )
        }

        Spacer(Modifier.height(48.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Color(0xFF212121)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = desc,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = Color(0xFF757575),
            lineHeight = 24.sp
        )
    }
}

// Simplified Preview function names and added Theme wrapping to resolve "NoSuchMethodException"
// and ensure correct rendering in Android Studio Preview.

@Preview(showBackground = true, name = "Splash Screen")
@Composable
fun PreviewSplash() {
    MenuliveTheme {
        SplashScreen(onTimeout = {})
    }
}

@Preview(showBackground = true, name = "Onboarding Page 1")
@Composable
fun PreviewPage1() {
    MenuliveTheme {
        OnboardingContent("Discover food near you", "Find the best restaurants around Kampala...", Icons.Default.LocationOn)
    }
}

@Preview(showBackground = true, name = "Onboarding Page 2")
@Composable
fun PreviewPage2() {
    MenuliveTheme {
        OnboardingContent("See real-time availability", "Know exactly what's available right now...", Icons.Default.AccessTime)
    }
}

@Preview(showBackground = true, name = "Onboarding Page 3")
@Composable
fun PreviewPage3() {
    MenuliveTheme {
        OnboardingContent("Order and pick up", "Place your order ahead and pick up when it's ready.", Icons.Default.ShoppingBag)
    }
}
