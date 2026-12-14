package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.DpsBrand
import com.example.data.model.SavedRig
import com.example.ui.components.SavedRigEditorSheet
import com.example.ui.components.TicketSubmittedDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PaymentsInfoScreen
import com.example.ui.screens.RequestScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.signOutFromFirebase
import com.example.ui.theme.DiezzelPowerTheme
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.util.dialPhoneNumber

const val ROUTE_HOME = "home"
const val ROUTE_SERVICES = "services"
const val ROUTE_REQUEST = "request"
const val ROUTE_PAYMENTS = "payments"

private data class DpsDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val dpsDestinations = listOf(
    DpsDestination(
        route = ROUTE_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home",
    ),
    DpsDestination(
        route = ROUTE_SERVICES,
        labelRes = R.string.nav_services,
        selectedIcon = Icons.Rounded.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tab_services",
    ),
    DpsDestination(
        route = ROUTE_REQUEST,
        labelRes = R.string.nav_request,
        selectedIcon = Icons.AutoMirrored.Rounded.Send,
        unselectedIcon = Icons.AutoMirrored.Outlined.Send,
        testTag = "nav_tab_request",
    ),
    DpsDestination(
        route = ROUTE_PAYMENTS,
        labelRes = R.string.nav_payments,
        selectedIcon = Icons.Rounded.CreditCard,
        unselectedIcon = Icons.Outlined.CreditCard,
        testTag = "nav_tab_payments",
    ),
)

@Composable
fun DpsApp(
    viewModel: DpsViewModel,
    userEmail: String? = null,
    userDisplayName: String? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.syncErrorMessage) {
        val message = uiState.syncErrorMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearErrorMessage()
        }
    }

    DiezzelPowerTheme(darkTheme = uiState.preferences.darkModeEnabled) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        var showRigEditor by remember { mutableStateOf(false) }
        var editingRig by remember { mutableStateOf<SavedRig?>(null) }

        fun navigateTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar {
                            dpsDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute != ROUTE_HOME) {
                        ExtendedFloatingActionButton(
                            onClick = { dialPhoneNumber(context, DpsBrand.PHONE_DIAL) },
                            icon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            text = { Text("24HR Call") },
                            containerColor = EmergencyCrimson,
                            contentColor = Color.White,
                            modifier = Modifier.testTag("fab_emergency_call"),
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            modifier = Modifier.statusBarsPadding(),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            dpsDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val label = stringResource(dest.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    onRequestServiceClick = { service ->
                                        service?.let { viewModel.preselectService(it) }
                                        navigateTab(ROUTE_REQUEST)
                                    },
                                    onExploreServicesClick = {
                                        navigateTab(ROUTE_SERVICES)
                                    },
                                    onSelectTownAndViewCoverage = { town ->
                                        viewModel.selectTown(town)
                                        navigateTab(ROUTE_SERVICES)
                                    },
                                    onOpenPaymentsClick = {
                                        navigateTab(ROUTE_PAYMENTS)
                                    },
                                )
                            }

                            composable(ROUTE_SERVICES) {
                                ServicesScreen(
                                    uiState = uiState,
                                    onRequestService = { service ->
                                        viewModel.preselectService(service)
                                        navigateTab(ROUTE_REQUEST)
                                    },
                                    onSelectTown = viewModel::selectTown,
                                    onEstimatorMilesChange = viewModel::setEstimatorMiles,
                                )
                            }

                            composable(ROUTE_REQUEST) {
                                RequestScreen(
                                    uiState = uiState,
                                    onToggleService = viewModel::toggleService,
                                    onSelectTown = viewModel::selectTown,
                                    onSubmitRequest = viewModel::submitRequest,
                                    onAddRigClick = {
                                        editingRig = null
                                        showRigEditor = true
                                    },
                                    onEditRig = { rig ->
                                        editingRig = rig
                                        showRigEditor = true
                                    },
                                    onDeleteRig = viewModel::deleteRig,
                                    onDeleteRequest = viewModel::deleteRequest,
                                )
                            }

                            composable(ROUTE_PAYMENTS) {
                                PaymentsInfoScreen(
                                    darkModeEnabled = uiState.preferences.darkModeEnabled,
                                    onToggleDarkMode = viewModel::setDarkModeEnabled,
                                    userDisplayName = userDisplayName,
                                    userEmail = userEmail,
                                    onSignOutClick = {
                                        signOutFromFirebase(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showRigEditor) {
            SavedRigEditorSheet(
                existingRig = editingRig,
                onDismiss = {
                    showRigEditor = false
                    editingRig = null
                },
                onSave = { rig ->
                    viewModel.saveRig(rig)
                    showRigEditor = false
                    editingRig = null
                },
            )
        }

        uiState.lastSubmittedRequest?.let { submitted ->
            TicketSubmittedDialog(
                request = submitted,
                onDismiss = viewModel::clearLastSubmitted,
            )
        }
    }
}
