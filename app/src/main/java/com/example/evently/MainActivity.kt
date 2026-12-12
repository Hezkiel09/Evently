package com.example.evently

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.evently.core.ui.EventlyTheme
import com.example.evently.core.ui.components.EventlyNavigationBar
import com.example.evently.core.ui.components.EventlyNavItem
import com.example.evently.features.announcement.presentation.AnnouncementViewModel
import com.example.evently.features.announcement.presentation.screens.AnnouncementDetailScreen
import com.example.evently.features.announcement.presentation.screens.AnnouncementFeedScreen
import com.example.evently.features.announcement.presentation.screens.AnnouncementFormScreen
import com.example.evently.features.attendance.presentation.AttendanceListScreen
import com.example.evently.features.attendance.presentation.CertificateDetailScreen
import com.example.evently.features.attendance.presentation.CheckInFormScreen
import com.example.evently.features.ticket.presentation.TicketFeatureRoute
import com.example.evently.features.ticket.presentation.TicketViewModel

// Definisi Rute Navigasi Proyek Evently
sealed class Screen(val route: String) {
    // Modul 3: Fitur Sertifikasi & Kehadiran (Steven)
    data object AttendanceList : Screen("attendance_list")
    data object CertificateDetail : Screen("certificate_detail/{id}") {
        fun createRoute(id: String) = "certificate_detail/$id"
    }
    data object CheckInForm : Screen("check_in_form")

    // Modul 4: Fitur Pengumuman (Jefry Hindrayanto)
    data object AnnouncementFeed : Screen("announcement_feed")
    data object AnnouncementDetail : Screen("announcement_detail")
    data object AnnouncementForm : Screen("announcement_form")

    // Modul 2: Fitur Tiket (Noel)
    data object Ticket : Screen("ticket_feature")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventlyTheme {
                EventlyMainApp()
            }
        }
    }
}

@Composable
fun EventlyMainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Inisialisasi ViewModel terintegrasi
    val announcementViewModel: AnnouncementViewModel = viewModel()
    val ticketViewModel: TicketViewModel = viewModel()

    // Sinkronisasi tab aktif pada EventlyNavigationBar (Navbar resmi Jefry)
    val selectedNavItem = when {
        currentRoute == Screen.AttendanceList.route -> EventlyNavItem.EXPLORE
        currentRoute?.startsWith("certificate_detail") == true -> EventlyNavItem.EXPLORE
        currentRoute == Screen.CheckInForm.route -> EventlyNavItem.EXPLORE
        currentRoute == Screen.Ticket.route -> EventlyNavItem.TICKET
        currentRoute == Screen.AnnouncementFeed.route -> EventlyNavItem.ANNOUNCEMENT
        currentRoute == Screen.AnnouncementDetail.route -> EventlyNavItem.ANNOUNCEMENT
        currentRoute == Screen.AnnouncementForm.route -> EventlyNavItem.ANNOUNCEMENT
        else -> EventlyNavItem.EXPLORE
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            EventlyNavigationBar(
                selectedItem = selectedNavItem,
                onItemSelected = { item ->
                    when (item) {
                        EventlyNavItem.HOME, EventlyNavItem.EXPLORE -> {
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
                        EventlyNavItem.TICKET -> {
                            if (currentRoute != Screen.Ticket.route) {
                                navController.navigate(Screen.Ticket.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        EventlyNavItem.ANNOUNCEMENT -> {
                            if (currentRoute != Screen.AnnouncementFeed.route) {
                                navController.navigate(Screen.AnnouncementFeed.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        EventlyNavItem.PROFILE -> {
                            // Slot profil mahasiswa / akun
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
            // Modul 3: Fitur Sertifikasi & Kehadiran (Steven)
            certificateNavGraph(navController)

            // Modul 4: Fitur Pengumuman (Jefry Hindrayanto)
            announcementNavGraph(navController, announcementViewModel)

            // Modul 2: Fitur Tiket (Noel)
            ticketNavGraph(navController, ticketViewModel)
        }
    }
}

// NavGraph Fitur 3: Sertifikasi & Kehadiran
fun NavGraphBuilder.certificateNavGraph(navController: NavHostController) {
    // 1. Daftar Event & Riwayat Kehadiran (My Events & Credentials)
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

    // 2. Detail Event & Sertifikat Resmi (Event Details)
    composable(Screen.CertificateDetail.route) {
        CertificateDetailScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }

    // 3. Form Validasi & Klaim Sertifikat (Claim Certificate & Check-In)
    composable(Screen.CheckInForm.route) {
        CheckInFormScreen(
            onNavigateBack = {
                navController.popBackStack()
            },
            onSubmitSuccess = {
                // Berpindah langsung ke tampilan sertifikat terverifikasi setelah check-in berhasil
                navController.navigate(Screen.CertificateDetail.createRoute("1")) {
                    popUpTo(Screen.AttendanceList.route)
                }
            }
        )
    }
}

// NavGraph Fitur 4: Pengumuman (Jefry)
fun NavGraphBuilder.announcementNavGraph(
    navController: NavHostController,
    viewModel: AnnouncementViewModel
) {
    composable(Screen.AnnouncementFeed.route) {
        val announcements by viewModel.announcements.collectAsState()

        AnnouncementFeedScreen(
            announcements = announcements,
            onAnnouncementClick = { item ->
                viewModel.selectAnnouncement(item)
                navController.navigate(Screen.AnnouncementDetail.route)
            },
            onFabClick = {
                viewModel.selectAnnouncement(null)
                navController.navigate(Screen.AnnouncementForm.route)
            }
        )
    }

    composable(Screen.AnnouncementDetail.route) {
        val selectedAnnouncement by viewModel.selectedAnnouncement.collectAsState()

        selectedAnnouncement?.let { announcement ->
            AnnouncementDetailScreen(
                announcement = announcement,
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate(Screen.AnnouncementForm.route) },
                onDeleteClick = {
                    navController.popBackStack()
                    viewModel.deleteAnnouncement(announcement.id)
                }
            )
        } ?: run {
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }
    }

    composable(Screen.AnnouncementForm.route) {
        val selectedAnnouncement by viewModel.selectedAnnouncement.collectAsState()
        val events by viewModel.events.collectAsState()

        AnnouncementFormScreen(
            initialAnnouncement = selectedAnnouncement,
            eventOptions = events,
            onBackClick = { navController.popBackStack() },
            onSubmit = { title, eventId, content ->
                viewModel.saveAnnouncement(
                    title = title,
                    eventId = eventId,
                    content = content,
                    editingId = selectedAnnouncement?.id
                )
                navController.popBackStack(Screen.AnnouncementFeed.route, inclusive = false)
            }
        )
    }
}

// NavGraph Fitur 2: Tiket (Noel)
fun NavGraphBuilder.ticketNavGraph(
    navController: NavHostController,
    viewModel: TicketViewModel
) {
    composable(Screen.Ticket.route) {
        TicketFeatureRoute(viewModel = viewModel)
    }
}
