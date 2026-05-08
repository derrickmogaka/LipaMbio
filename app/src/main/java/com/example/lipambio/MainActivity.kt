package com.example.lipambio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lipambio.ui.AuthViewModel
import com.example.lipambio.ui.ForgotPasswordScreen
import com.example.lipambio.ui.HomeScreen
import com.example.lipambio.ui.LoginScreen
import com.example.lipambio.ui.QRScannerScreen
import com.example.lipambio.ui.SendAndRequestScreen
import com.example.lipambio.ui.SignupScreen
import com.example.lipambio.ui.SplashScreen
import com.example.lipambio.ui.TopUpScreen
import com.example.lipambio.ui.theme.LipaMbioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LipaMbioApp()
        }
    }
}

@Composable
fun LipaMbioApp() {
    val navController = rememberNavController()
    var isDarkTheme by remember { mutableStateOf(false) }
    
    LipaMbioTheme(darkTheme = isDarkTheme) {
        NavHost(navController = navController, startDestination = "splash") {
            composable("splash") {
                SplashScreen(onTimeout = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                })
            }
            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToSignup = {
                        navController.navigate("signup")
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate("forgot_password")
                    }
                )
            }
            composable("signup") {
                SignupScreen(
                    onSignupSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable("home") {
                val authViewModel: AuthViewModel = viewModel()
                HomeScreen(
                    userName = authViewModel.userName,
                    balance = authViewModel.balance,
                    transactions = authViewModel.transactions,
                    onLoad = { authViewModel.fetchUserProfile() },
                    onNavigateToSendRequest = {
                        navController.navigate("send_request")
                    },
                    onNavigateToTopUp = {
                        navController.navigate("top_up")
                    },
                    onNavigateToQRScanner = {
                        navController.navigate("qr_scanner")
                    },
                    onNavigateToSettings = {
                        navController.navigate("settings")
                    },
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable("send_request") {
                SendAndRequestScreen(onBack = {
                    navController.popBackStack()
                })
            }
            composable("top_up") {
                TopUpScreen(onBack = {
                    navController.popBackStack()
                })
            }
            composable("settings") {
                com.example.lipambio.ui.SettingsScreen(
                    onBack = { navController.popBackStack() },
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { isDarkTheme = it }
                )
            }
            composable("forgot_password") {
                ForgotPasswordScreen(onBack = {
                    navController.popBackStack()
                })
            }
            composable("qr_scanner") {
                QRScannerScreen(
                    onBack = { navController.popBackStack() },
                    onQRScanned = { qrResult ->
                        // For now, just pop back, you can handle the result later
                        navController.popBackStack()
                        // Optionally show a toast or navigate to payment with the scanned data
                    }
                )
            }
        }
    }
}
