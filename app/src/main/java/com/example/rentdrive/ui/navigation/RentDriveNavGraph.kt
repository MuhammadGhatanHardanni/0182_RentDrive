package com.example.rentdrive.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rentdrive.AppContainer
import com.example.rentdrive.R
import com.example.rentdrive.ui.screens.admin.AdminCategoriesScreen
import com.example.rentdrive.ui.screens.admin.AdminDashboardScreen
import com.example.rentdrive.ui.screens.admin.AdminRentalsScreen
import com.example.rentdrive.ui.screens.admin.AdminReturnsScreen
import com.example.rentdrive.ui.screens.admin.AdminUsersScreen
import com.example.rentdrive.ui.screens.admin.AdminVehiclesScreen
import com.example.rentdrive.ui.screens.archive.LocalArchiveScreen
import com.example.rentdrive.ui.screens.auth.LoginScreen
import com.example.rentdrive.ui.screens.auth.RegisterScreen
import com.example.rentdrive.ui.screens.customer.BookingFormScreen
import com.example.rentdrive.ui.screens.customer.CustomerCatalogScreen
import com.example.rentdrive.ui.screens.customer.CustomerRentalsScreen
import com.example.rentdrive.ui.screens.customer.RentalDetailScreen
import com.example.rentdrive.ui.screens.customer.VehicleDetailScreen
import com.example.rentdrive.ui.screens.profile.ProfileScreen
import com.example.rentdrive.ui.theme.CanvasBg
import com.example.rentdrive.utils.AppConstants
import com.example.rentdrive.viewmodel.AuthViewModel
import com.example.rentdrive.viewmodel.CategoryViewModel
import com.example.rentdrive.viewmodel.LocalArchiveViewModel
import com.example.rentdrive.viewmodel.ProfileViewModel
import com.example.rentdrive.viewmodel.RentDriveViewModelFactory
import com.example.rentdrive.viewmodel.RentalViewModel
import com.example.rentdrive.viewmodel.ReturnViewModel
import com.example.rentdrive.viewmodel.UserManagementViewModel
import com.example.rentdrive.viewmodel.VehicleViewModel

@Composable
fun RentDriveNavGraph(container: AppContainer) {
    val factory = remember(container) { RentDriveViewModelFactory(container) }
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val userViewModel: UserManagementViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
    val vehicleViewModel: VehicleViewModel = viewModel(factory = factory)
    val rentalViewModel: RentalViewModel = viewModel(factory = factory)
    val returnViewModel: ReturnViewModel = viewModel(factory = factory)
    val archiveViewModel: LocalArchiveViewModel = viewModel(factory = factory)

    val session by authViewModel.sessionState.collectAsStateWithLifecycle()
    var loginBannerMessage by remember { mutableStateOf<String?>(null) }

    val startDestination = remember {
        val current = container.sessionManager.sessionState.value
        when {
            !current.isLoggedIn -> Routes.LOGIN
            current.isAdmin -> Routes.ADMIN_DASHBOARD
            else -> Routes.CUSTOMER_CATALOG
        }
    }

    LaunchedEffect(Unit) {
        authViewModel.sessionExpiredEvent.collect { msg ->
            loginBannerMessage = msg
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val adminTabs = remember {
        listOf(
            BottomNavTab(Routes.ADMIN_DASHBOARD, R.string.nav_dashboard, Icons.Default.Dashboard),
            BottomNavTab(Routes.ADMIN_VEHICLES, R.string.nav_fleet, Icons.Default.DirectionsCar),
            BottomNavTab(Routes.ADMIN_RENTALS, R.string.nav_rentals, Icons.AutoMirrored.Filled.ReceiptLong),
            BottomNavTab(Routes.ADMIN_RETURNS, R.string.nav_returns, Icons.AutoMirrored.Filled.AssignmentReturn)
        )
    }
    val customerTabs = remember {
        listOf(
            BottomNavTab(Routes.CUSTOMER_CATALOG, R.string.nav_home, Icons.Default.Home),
            BottomNavTab(Routes.CUSTOMER_RENTALS, R.string.nav_history, Icons.AutoMirrored.Filled.ReceiptLong),
            BottomNavTab(Routes.CUSTOMER_PROFILE, R.string.nav_profile, Icons.Default.AccountCircle)
        )
    }

    val activeTabs = when {
        currentRoute in adminTabs.map { it.route } -> adminTabs
        currentRoute in customerTabs.map { it.route } -> customerTabs
        else -> emptyList()
    }

    fun navigateBottomTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (activeTabs.isNotEmpty()) {
                RentDriveSoftPillBottomBar(activeTabs, currentRoute, ::navigateBottomTab)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
            NavHost(navController = navController, startDestination = startDestination) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        initialBannerMessage = loginBannerMessage,
                        onLoginSuccess = { role ->
                            loginBannerMessage = null
                            val dest = if (role.equals(AppConstants.Roles.ADMIN, ignoreCase = true)) {
                                Routes.ADMIN_DASHBOARD
                            } else {
                                Routes.CUSTOMER_CATALOG
                            }
                            navController.navigate(dest) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToRegister = {
                            loginBannerMessage = null
                            navController.navigate(Routes.REGISTER)
                        }
                    )
                }

                composable(Routes.REGISTER) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onRegisterSuccess = { msg -> loginBannerMessage = msg; navController.popBackStack() },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.CUSTOMER_CATALOG) {
                    CustomerCatalogScreen(
                        customerName = session.namaLengkap,
                        verificationStatus = session.statusVerifikasi,
                        vehicleViewModel = vehicleViewModel,
                        rentalViewModel = rentalViewModel,
                        onVehicleClick = { navController.navigate(Routes.vehicleDetail(it)) },
                        onOpenRentals = { navigateBottomTab(Routes.CUSTOMER_RENTALS) },
                        onOpenProfile = { navigateBottomTab(Routes.CUSTOMER_PROFILE) }
                    )
                }

                composable(Routes.CUSTOMER_RENTALS) {
                    CustomerRentalsScreen(
                        rentalViewModel = rentalViewModel,
                        archiveViewModel = archiveViewModel,
                        onRentalClick = { navController.navigate(Routes.rentalDetail(it)) }
                    )
                }

                composable(Routes.CUSTOMER_ARCHIVE) {
                    LocalArchiveScreen(
                        viewModel = archiveViewModel,
                        title = stringResource(R.string.archive_title_customer),
                        subtitle = stringResource(R.string.archive_subtitle_customer),
                        showBackButton = true,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.CUSTOMER_PROFILE) {
                    ProfileScreen(
                        profileViewModel = profileViewModel,
                        authViewModel = authViewModel,
                        accessToken = container.sessionManager.getAccessToken(),
                        showBackButton = false,
                        onOpenLocalArchive = { navController.navigate(Routes.CUSTOMER_ARCHIVE) },
                        onLoggedOut = {
                            loginBannerMessage = "Anda telah keluar dari aplikasi."
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.ADMIN_DASHBOARD) {
                    AdminDashboardScreen(
                        adminName = session.namaLengkap,
                        vehicleViewModel = vehicleViewModel,
                        rentalViewModel = rentalViewModel,
                        userViewModel = userViewModel,
                        onNavigateProfile = { navController.navigate(Routes.ADMIN_PROFILE) },
                        onNavigateCategories = { navController.navigate(Routes.ADMIN_CATEGORIES) },
                        onNavigateVehicles = { navigateBottomTab(Routes.ADMIN_VEHICLES) },
                        onNavigateRentals = { navigateBottomTab(Routes.ADMIN_RENTALS) },
                        onNavigateReturns = { navigateBottomTab(Routes.ADMIN_RETURNS) },
                        onNavigateUsers = { navController.navigate(Routes.ADMIN_USERS) },
                        onNavigateLocalArchive = { navController.navigate(Routes.ADMIN_ARCHIVE) }
                    )
                }

                composable(Routes.ADMIN_CATEGORIES) {
                    AdminCategoriesScreen(categoryViewModel, onNavigateBack = { navController.popBackStack() })
                }

                composable(Routes.ADMIN_USERS) {
                    AdminUsersScreen(
                        viewModel = userViewModel,
                        accessToken = container.sessionManager.getAccessToken(),
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ADMIN_VEHICLES) {
                    AdminVehiclesScreen(vehicleViewModel) { navController.navigate(Routes.vehicleDetail(it)) }
                }

                composable(Routes.ADMIN_RENTALS) {
                    AdminRentalsScreen(rentalViewModel) { navController.navigate(Routes.rentalDetail(it)) }
                }

                composable(Routes.ADMIN_RETURNS) {
                    AdminReturnsScreen(returnViewModel)
                }

                composable(Routes.ADMIN_ARCHIVE) {
                    LocalArchiveScreen(
                        viewModel = archiveViewModel,
                        title = stringResource(R.string.archive_title_admin),
                        subtitle = stringResource(R.string.archive_subtitle_admin),
                        showBackButton = true,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ADMIN_PROFILE) {
                    ProfileScreen(
                        profileViewModel = profileViewModel,
                        authViewModel = authViewModel,
                        accessToken = container.sessionManager.getAccessToken(),
                        showBackButton = true,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenLocalArchive = { navController.navigate(Routes.ADMIN_ARCHIVE) },
                        onLoggedOut = {
                            loginBannerMessage = "Anda telah keluar dari sesi Admin."
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.VEHICLE_DETAIL, listOf(navArgument("vehicleId") { type = NavType.IntType })) { entry ->
                    VehicleDetailScreen(
                        vehicleId = entry.arguments?.getInt("vehicleId") ?: 0,
                        vehicleViewModel = vehicleViewModel,
                        isAdmin = session.isAdmin,
                        isVerified = session.isVerified,
                        verificationStatus = session.statusVerifikasi,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToVerification = { navigateBottomTab(Routes.CUSTOMER_PROFILE) },
                        onBookNow = { navController.navigate(Routes.bookingForm(it)) }
                    )
                }

                composable(Routes.BOOKING_FORM, listOf(navArgument("vehicleId") { type = NavType.IntType })) { entry ->
                    BookingFormScreen(
                        vehicleId = entry.arguments?.getInt("vehicleId") ?: 0,
                        vehicleViewModel = vehicleViewModel,
                        rentalViewModel = rentalViewModel,
                        isVerified = session.isVerified,
                        verificationStatus = session.statusVerifikasi,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToVerification = { navigateBottomTab(Routes.CUSTOMER_PROFILE) },
                        onBookingCreated = { id ->
                            navController.navigate(Routes.rentalDetail(id)) { popUpTo(Routes.CUSTOMER_CATALOG) }
                        }
                    )
                }

                composable(Routes.RENTAL_DETAIL, listOf(navArgument("rentalId") { type = NavType.IntType })) { entry ->
                    RentalDetailScreen(
                        rentalId = entry.arguments?.getInt("rentalId") ?: 0,
                        rentalViewModel = rentalViewModel,
                        isAdmin = session.isAdmin,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenLocalArchive = {
                            navController.navigate(if (session.isAdmin) Routes.ADMIN_ARCHIVE else Routes.CUSTOMER_ARCHIVE)
                        }
                    )
                }
            }
        }
    }
}
