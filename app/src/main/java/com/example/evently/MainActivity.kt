package com.example.evently

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.evently.features.attendance.presentation.AttendanceListScreen
import com.example.evently.features.attendance.presentation.BottomNavDestination
import com.example.evently.features.attendance.presentation.CertificateDetailScreen
import com.example.evently.features.attendance.presentation.CheckInFormScreen
import com.example.evently.features.attendance.presentation.EventlyBottomBar
import com.example.evently.ui.theme.EventlyTheme

sealed class Screen(val route: String) {
    data object AttendanceList : Screen("attendance_list")
    data object CertificateDetail : Screen("certificate_detail/{id}") {
        fun createRoute(id: String) = "certificate_detail/$id"
    }
    data object CheckInForm : Screen("check_in_form")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventlyTheme {
                EventlyApp()
            }
        }
    }
}

@Composable
fun EventlyApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Tentukan destinasi aktif untuk bottom bar
    val currentBottomNav = when {
        currentRoute == Screen.AttendanceList.route -> BottomNavDestination.EXPLORE
        currentRoute?.startsWith("certificate_detail") == true -> BottomNavDestination.CERTIFICATE
        currentRoute == Screen.CheckInForm.route -> BottomNavDestination.CERTIFICATE
        else -> BottomNavDestination.EXPLORE
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            EventlyBottomBar(
                selected = currentBottomNav,
                onItemSelected = { destination ->
                    when (destination) {
                        BottomNavDestination.EXPLORE, BottomNavDestination.HOME -> {
                            if (currentRoute != Screen.AttendanceList.route) {
                                navController.navigate(Screen.AttendanceList.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        BottomNavDestination.CERTIFICATE -> {
                            if (currentRoute != Screen.CheckInForm.route) {
                                navController.navigate(Screen.CheckInForm.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                        BottomNavDestination.PROFILE -> {
                            // Placeholder profil mahasiswa
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.AttendanceList.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Screen 1: My Events & Credentials
            composable(Screen.AttendanceList.route) {
                AttendanceListScreen(
                    onNavigateToDetail = { eventId ->
                        navController.navigate(Screen.CertificateDetail.createRoute(eventId))
                    },
                    onNavigateToForm = {
                        navController.navigate(Screen.CheckInForm.route)
                    }
                )
            }

            // Screen 2: Event Details & Certificate
            composable(Screen.CertificateDetail.route) {
                CertificateDetailScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Screen 3: Claim Certificate & Check-In
            composable(Screen.CheckInForm.route) {
                CheckInFormScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onSubmitSuccess = {
                        // Setelah submit berhasil, arahkan langsung ke halaman detail sertifikat
                        navController.navigate(Screen.CertificateDetail.createRoute("1")) {
                            popUpTo(Screen.AttendanceList.route)
                        }
                    }
                )
            }
        }
    }
}
