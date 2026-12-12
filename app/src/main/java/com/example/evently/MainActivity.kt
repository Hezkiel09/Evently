package com.example.evently

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.evently.core.auth.AuthRepository
import com.example.evently.core.ui.EventlyTheme
import com.example.evently.core.ui.components.EventlyNavItem

// Authentication
import com.example.evently.features.auth.presentation.AuthViewModel
import com.example.evently.features.auth.presentation.ForgotPasswordScreen
import com.example.evently.features.auth.presentation.LoginScreen
import com.example.evently.features.auth.presentation.RegisterScreen
import com.example.evently.features.auth.presentation.RoleSelectionScreen

// Home & Event
import com.example.evently.features.home.presentation.HomeScreen
import com.example.evently.features.home.presentation.HomeViewModel
import com.example.evently.features.crudevent.presentation.AddEditEventScreen
import com.example.evently.features.crudevent.presentation.AddEditViewModel

// Announcement
import com.example.evently.features.announcement.presentation.AnnouncementViewModel
import com.example.evently.features.announcement.presentation.screens.AnnouncementDetailScreen
import com.example.evently.features.announcement.presentation.screens.AnnouncementFeedScreen
import com.example.evently.features.announcement.presentation.screens.AnnouncementFormScreen

// Ticket
import com.example.evently.features.ticket.presentation.TicketFeatureRoute

// Schedule / Timeline
import com.example.evently.presentation.timeline.presentation.navigation.TimelineNavGraph
import com.example.evently.presentation.timeline.presentation.ui.TimelineViewModel

// Attendance & Certificate
import com.example.evently.features.attendance.presentation.AttendanceListScreen
import com.example.evently.features.attendance.presentation.CertificateDetailScreen
import com.example.evently.features.attendance.presentation.CheckInFormScreen


// ==========================================
// NAVIGATION ROUTES
// ==========================================

sealed class Screen(val route: String) {

    // Authentication
    object Login : Screen("login")
    object Register : Screen("register")
    object RoleSelection : Screen("role_selection")
    object ForgotPassword : Screen("forgot_password")

    // Home & Event
    object Home : Screen("home")
    object AddEditEvent : Screen("add_edit_event")

    // Ticket
    object Ticket : Screen("ticket_feature")

    // Schedule
    object Schedule : Screen("schedule")

    // Announcement
    object AnnouncementFeed : Screen("announcement_feed")
    object AnnouncementDetail : Screen("announcement_detail")
    object AnnouncementForm : Screen("announcement_form")

    // Attendance & Certificate
    object AttendanceList : Screen("attendance_list")

    object CertificateDetail : Screen("certificate_detail/{id}") {
        fun createRoute(id: String) = "certificate_detail/$id"
    }

    object CheckInForm : Screen("check_in_form")
}


// ==========================================
// MAIN ACTIVITY
// ==========================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            EventlyTheme {

                val navController = rememberNavController()

                // Shared ViewModels
                val authViewModel: AuthViewModel = viewModel()
                val announcementViewModel: AnnouncementViewModel = viewModel()
                val homeViewModel: HomeViewModel = viewModel()
                val addEditViewModel: AddEditViewModel = viewModel()
                val timelineViewModel: TimelineViewModel = viewModel()

                val isDebugBuild =
                    applicationInfo.flags and
                            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0

                val startDestination = if (isDebugBuild) {
                    Screen.Login.route
                } else if (AuthRepository().isUserLoggedIn()) {
                    Screen.Home.route
                } else {
                    Screen.Login.route
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {

                    // Authentication
                    authNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel
                    )

                    // Home & Event CRUD
                    catalogNavGraph(
                        navController = navController,
                        homeViewModel = homeViewModel,
                        addEditViewModel = addEditViewModel,
                        authViewModel = authViewModel,
                        timelineViewModel = timelineViewModel
                    )

                    // Ticket
                    composable(Screen.Ticket.route) {
                        TicketFeatureRoute()
                    }

                    // Schedule / Timeline
                    scheduleNavGraph(
                        navController = navController,
                        viewModel = timelineViewModel
                    )

                    // Announcement
                    announcementNavGraph(
                        navController = navController,
                        viewModel = announcementViewModel
                    )

                    // Attendance & Certificate
                    certificateNavGraph(navController)
                }
            }
        }
    }
}


// ==========================================
// AUTHENTICATION NAVIGATION
// ==========================================

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel
) {

    composable(Screen.Login.route) {

        LoginScreen(
            viewModel = authViewModel,

            onLoginSuccess = {
                homeViewModel.loadUserRole()

                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) {
                        inclusive = true
                    }
                }
            },

            onNavigateToRegister = {
                navController.navigate(Screen.Register.route)
            },

            onNavigateToForgot = {
                navController.navigate(Screen.ForgotPassword.route)
            }
        )
    }

    composable(Screen.Register.route) {

        RegisterScreen(
            viewModel = authViewModel,

            onNavigateToRoleSelection = {
                navController.navigate(Screen.RoleSelection.route)
            },

            onNavigateToLogin = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.RoleSelection.route) {

        RoleSelectionScreen(
            viewModel = authViewModel,

            onRegistrationSuccess = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            },

            onBackClick = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.ForgotPassword.route) {

        ForgotPasswordScreen(
            viewModel = authViewModel,
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }
}


// ==========================================
// HOME & EVENT CRUD NAVIGATION
// ==========================================

fun NavGraphBuilder.catalogNavGraph(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    addEditViewModel: AddEditViewModel,
    authViewModel: AuthViewModel,
    timelineViewModel: TimelineViewModel
) {

    composable(Screen.Home.route) {

        val authState by authViewModel.uiState.collectAsState()

        HomeScreen(
            viewModel = homeViewModel,

            isLoggingOut = authState.isLoading,
            authErrorMessage = authState.errorMessage,

            onAddEventClick = {
                addEditViewModel.resetForm()
                navController.navigate(Screen.AddEditEvent.route)
            },

            onEditEventClick = { eventUiModel ->

                val event = homeViewModel.findEvent(eventUiModel.id)

                if (event != null) {
                    addEditViewModel.loadEvent(event)
                } else {
                    addEditViewModel.resetForm()
                }

                navController.navigate(Screen.AddEditEvent.route)
            },

            // Join Event -> Schedule
            onJoinEventClick = { eventUiModel ->
                timelineViewModel.loadTimelines(eventUiModel.id)
                navController.navigate(Screen.Schedule.route)
            },

            onLogoutClick = {
                authViewModel.signOut {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = true
                        }
                    }
                }
            },

            onNavItemClick = { navItem ->

                when (navItem) {

                    EventlyNavItem.HOME -> {
                        // Already on Home
                    }

                    EventlyNavItem.EXPLORE -> {
                        navController.navigate(Screen.AttendanceList.route)
                    }

                    EventlyNavItem.TICKET -> {
                        navController.navigate(Screen.Ticket.route)
                    }

                    EventlyNavItem.ANNOUNCEMENT -> {
                        navController.navigate(Screen.AnnouncementFeed.route)
                    }

                    EventlyNavItem.PROFILE -> {
                        // Profile can be implemented later
                    }
                }
            }
        )
    }

    // Add / Edit Event
    composable(Screen.AddEditEvent.route) {

        AddEditEventScreen(
            viewModel = addEditViewModel,

            onBackClick = {
                homeViewModel.refreshEvents()
                navController.popBackStack()
            }
        )
    }
}


// ==========================================
// SCHEDULE / TIMELINE NAVIGATION
// ==========================================

fun NavGraphBuilder.scheduleNavGraph(
    navController: NavHostController,
    viewModel: TimelineViewModel
) {

    composable(Screen.Schedule.route) {

        TimelineNavGraph(
            viewModel = viewModel
        )
    }
}


// ==========================================
// ATTENDANCE & CERTIFICATE NAVIGATION
// ==========================================

fun NavGraphBuilder.certificateNavGraph(
    navController: NavHostController
) {

    composable(Screen.AttendanceList.route) {

        AttendanceListScreen(

            onNavigateToDetail = { eventId ->
                navController.navigate(
                    Screen.CertificateDetail.createRoute(eventId)
                )
            },

            onNavigateToForm = {
                navController.navigate(Screen.CheckInForm.route)
            }
        )
    }

    composable(Screen.CertificateDetail.route) {

        CertificateDetailScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }

    composable(Screen.CheckInForm.route) {

        CheckInFormScreen(

            onNavigateBack = {
                navController.popBackStack()
            },

            onSubmitSuccess = {
                navController.navigate(
                    Screen.CertificateDetail.createRoute("1")
                ) {
                    popUpTo(Screen.AttendanceList.route)
                }
            }
        )
    }
}


// ==========================================
// ANNOUNCEMENT NAVIGATION
// ==========================================

fun NavGraphBuilder.announcementNavGraph(
    navController: NavHostController,
    viewModel: AnnouncementViewModel
) {

    composable(Screen.AnnouncementFeed.route) {

        LaunchedEffect(Unit) {
            viewModel.loadData()
        }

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
            },

            onNavItemClick = { navItem ->

                when (navItem) {

                    EventlyNavItem.HOME -> {
                        navController.navigate(Screen.Home.route)
                    }

                    EventlyNavItem.EXPLORE -> {
                        navController.navigate(Screen.AttendanceList.route)
                    }

                    EventlyNavItem.TICKET -> {
                        navController.navigate(Screen.Ticket.route)
                    }

                    EventlyNavItem.ANNOUNCEMENT -> {
                        // Already on Announcement
                    }

                    EventlyNavItem.PROFILE -> {
                        // Profile
                    }
                }
            }
        )
    }

    // Announcement Detail
    composable(Screen.AnnouncementDetail.route) {

        val selectedAnnouncement by
        viewModel.selectedAnnouncement.collectAsState()

        selectedAnnouncement?.let { announcement ->

            AnnouncementDetailScreen(
                announcement = announcement,

                onBackClick = {
                    navController.popBackStack()
                },

                onEditClick = {
                    navController.navigate(Screen.AnnouncementForm.route)
                },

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

    // Announcement Form
    composable(Screen.AnnouncementForm.route) {

        val selectedAnnouncement by
        viewModel.selectedAnnouncement.collectAsState()

        val events by viewModel.events.collectAsState()

        AnnouncementFormScreen(
            initialAnnouncement = selectedAnnouncement,
            eventOptions = events,

            onBackClick = {
                navController.popBackStack()
            },

            onSubmit = { title, eventId, content ->

                viewModel.saveAnnouncement(
                    title = title,
                    eventId = eventId,
                    content = content,
                    editingId = selectedAnnouncement?.id
                )

                navController.popBackStack(
                    Screen.AnnouncementFeed.route,
                    inclusive = false
                )
            }
        )
    }
}