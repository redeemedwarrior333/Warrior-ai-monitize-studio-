package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.configureAppCheck
import com.example.data.model.PublishStatus
import com.example.data.model.UserRole
import com.example.data.repository.StudioRepository
import com.example.ui.screens.AdminControlScreen
import com.example.ui.screens.AnalyticsCenterScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessBuilderScreen
import com.example.ui.screens.BusinessCoachScreen
import com.example.ui.screens.DesignStudioScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MarketingDepartmentScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.ProductGeneratorScreen
import com.example.ui.screens.PublishingCenterScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.screens.StudioModule
import com.example.ui.theme.RedeemedWarriorTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.CommerceViewModel
import com.example.ui.viewmodel.GrowthViewModel
import com.example.ui.viewmodel.ProductStudioViewModel
import com.example.ui.viewmodel.SessionViewModel
import com.example.ui.viewmodel.StudioOpState

private const val ROUTE_HOME = "home"

private data class PrimaryNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val repository = StudioRepository(applicationContext)

        setContent {
            val sessionVm: SessionViewModel = viewModel(factory = SessionViewModel.provideFactory(repository))
            val themeMode by sessionVm.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            RedeemedWarriorTheme(darkTheme = darkTheme) {
                StudioAppRoot(
                    repository = repository,
                    sessionVm = sessionVm,
                    themeMode = themeMode
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioAppRoot(
    repository: StudioRepository,
    sessionVm: SessionViewModel,
    themeMode: String
) {
    val context = LocalContext.current
    val firebaseUser by sessionVm.firebaseUser.collectAsStateWithLifecycle()
    val currentUser by sessionVm.currentUser.collectAsStateWithLifecycle()
    val authState by sessionVm.authState.collectAsStateWithLifecycle()
    val profileLoadError by sessionVm.profileLoadError.collectAsStateWithLifecycle()

    if (firebaseUser == null) {
        AuthScreen(
            authState = authState,
            onGoogleAuthSuccess = { fbUser -> sessionVm.onGoogleAuthSuccess(fbUser) },
            onGoogleAuthError = { msg -> sessionVm.onGoogleAuthError(msg) },
            onClearError = { sessionVm.clearAuthError() }
        )
        return
    }

    val activeFirebaseUid = firebaseUser!!.uid

    key(activeFirebaseUid) {
        val user = currentUser
        if (user == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (profileLoadError != null) {
                        Text(
                            text = "Unable to Open Studio",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profileLoadError ?: "Please check your connection and try again.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { sessionVm.retryProfileSync() }) {
                                Text("Retry")
                            }
                            OutlinedButton(onClick = { sessionVm.signOut(context) }) {
                                Text("Sign Out")
                            }
                        }
                    } else {
                        CircularProgressIndicator()
                        Text(
                            text = "Preparing your Redeemed Warrior Studio...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else if (user.isSuspended) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Account Suspended",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "This creator account (${user.email}) is currently suspended by the Platform Owner.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = { sessionVm.signOut(context) }) {
                        Text("Sign Out")
                    }
                }
            }
        } else {
            AuthenticatedStudioShell(
                user = user,
                repository = repository,
                sessionVm = sessionVm,
                themeMode = themeMode
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedStudioShell(
    user: com.example.data.local.UserAccountEntity,
    repository: StudioRepository,
    sessionVm: SessionViewModel,
    themeMode: String
) {
    val context = LocalContext.current

        val productVm: ProductStudioViewModel = viewModel(
            key = "prod_${user.id}",
            factory = ProductStudioViewModel.provideFactory(repository, user.id)
        )
        val commerceVm: CommerceViewModel = viewModel(
            key = "comm_${user.id}",
            factory = CommerceViewModel.provideFactory(repository, user.id)
        )
        val growthVm: GrowthViewModel = viewModel(
            key = "growth_${user.id}",
            factory = GrowthViewModel.provideFactory(repository, user.id)
        )
        val adminVm: AdminViewModel = viewModel(
            key = "admin_${user.id}",
            factory = AdminViewModel.provideFactory(repository, sessionVm.currentUser)
        )

        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route ?: ROUTE_HOME

        val snackbarHostState = remember { SnackbarHostState() }
        var showHubSheet by remember { mutableStateOf(false) }

        val products by productVm.products.collectAsStateWithLifecycle()
        val selectedProductId by productVm.selectedProductId.collectAsStateWithLifecycle()
        val brandKit by productVm.brandKit.collectAsStateWithLifecycle()
        val blueprints by productVm.blueprints.collectAsStateWithLifecycle()
        val latestBlueprint by productVm.latestBlueprint.collectAsStateWithLifecycle()
        val launchSteps by productVm.launchSteps.collectAsStateWithLifecycle()
        val latestDesignConcept by productVm.latestDesignConcept.collectAsStateWithLifecycle()
        val opState by productVm.opState.collectAsStateWithLifecycle()

        val storefronts by commerceVm.storefronts.collectAsStateWithLifecycle()
        val discounts by commerceVm.discounts.collectAsStateWithLifecycle()
        val orders by commerceVm.orders.collectAsStateWithLifecycle()
        val expenses by commerceVm.expenses.collectAsStateWithLifecycle()
        val publishingRecords by commerceVm.publishingRecords.collectAsStateWithLifecycle()
        val credentials by commerceVm.credentials.collectAsStateWithLifecycle()
        val enabledMarketplaces by commerceVm.enabledMarketplaces.collectAsStateWithLifecycle()
        val commerceBusy by commerceVm.isBusy.collectAsStateWithLifecycle()
        val pendingStripeUrl by commerceVm.pendingStripeUrl.collectAsStateWithLifecycle()

        val marketingAssets by growthVm.marketingAssets.collectAsStateWithLifecycle()
        val coachMessages by growthVm.coachMessages.collectAsStateWithLifecycle()
        val coachGoals by growthVm.coachGoals.collectAsStateWithLifecycle()
        val preselectedMarketingProduct by growthVm.preselectedProductId.collectAsStateWithLifecycle()
        val growthBusy by growthVm.isBusy.collectAsStateWithLifecycle()

        val plans by sessionVm.plans.collectAsStateWithLifecycle()
        val announcements by sessionVm.announcements.collectAsStateWithLifecycle()
        val userUsageLogs by sessionVm.userUsageLogs.collectAsStateWithLifecycle()
        val userTickets by sessionVm.userTickets.collectAsStateWithLifecycle()

        val sessionMsg by sessionVm.statusMessage.collectAsStateWithLifecycle()
        val commerceMsg by commerceVm.statusMessage.collectAsStateWithLifecycle()
        val growthMsg by growthVm.statusMessage.collectAsStateWithLifecycle()
        val adminMsg by adminVm.statusMessage.collectAsStateWithLifecycle()

        LaunchedEffect(opState) {
            when (val st = opState) {
                is StudioOpState.Success -> {
                    snackbarHostState.showSnackbar(st.message)
                    productVm.clearOpState()
                }
                is StudioOpState.Error -> {
                    snackbarHostState.showSnackbar(st.message)
                    productVm.clearOpState()
                }
                else -> Unit
            }
        }
        LaunchedEffect(sessionMsg) {
            sessionMsg?.let { snackbarHostState.showSnackbar(it); sessionVm.clearStatus() }
        }
        LaunchedEffect(commerceMsg) {
            commerceMsg?.let { snackbarHostState.showSnackbar(it); commerceVm.clearStatus() }
        }
        LaunchedEffect(growthMsg) {
            growthMsg?.let { snackbarHostState.showSnackbar(it); growthVm.clearStatus() }
        }
        LaunchedEffect(adminMsg) {
            adminMsg?.let { snackbarHostState.showSnackbar(it); adminVm.clearStatus() }
        }

        val primaryNavItems = listOf(
            PrimaryNavItem(ROUTE_HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
            PrimaryNavItem(StudioModule.PRODUCT_GENERATOR.route, stringResource(R.string.nav_create), Icons.Rounded.AutoAwesome),
            PrimaryNavItem(StudioModule.DESIGN_STUDIO.route, stringResource(R.string.nav_design), Icons.Rounded.Brush),
            PrimaryNavItem(StudioModule.PERSONAL_STORE.route, stringResource(R.string.nav_store), Icons.Rounded.Storefront),
            PrimaryNavItem(StudioModule.MARKETING_DEPT.route, stringResource(R.string.nav_growth), Icons.Rounded.Campaign)
        )

        fun navigateToRoute(route: String) {
            navController.navigate(route) {
                popUpTo(ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        if (showHubSheet) {
            ModalBottomSheet(onDismissRequest = { showHubSheet = false }) {
                val visibleModules = StudioModule.entries.filter {
                    it != StudioModule.ADMIN_CONTROL || user.role == UserRole.ADMIN.name
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "All Studio Departments",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(visibleModules, key = { it.route }) { mod ->
                            ListItem(
                                headlineContent = { Text(mod.title, fontWeight = FontWeight.SemiBold) },
                                supportingContent = { Text(mod.subtitle) },
                                leadingContent = {
                                    Icon(mod.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                modifier = Modifier
                                    .clickable {
                                        showHubSheet = false
                                        navigateToRoute(mod.route)
                                    }
                                    .testTag("hub_item_${mod.route}")
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        val activeTitle = StudioModule.entries.firstOrNull { it.route == currentRoute }?.title
            ?: stringResource(R.string.app_name)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = activeTitle,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            if (currentRoute != ROUTE_HOME) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.testTag("top_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        actions = {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .clickable { navigateToRoute(StudioModule.MEMBERSHIP.route) }
                                    .padding(end = 4.dp)
                                    .testTag("header_credits_badge")
                            ) {
                                Text(
                                    text = "${user.creditsRemaining} cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = { showHubSheet = true },
                                modifier = Modifier.testTag("all_modules_hub_button")
                            ) {
                                Icon(Icons.Rounded.Apps, contentDescription = "All studio modules")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar {
                            primaryNavItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateToRoute(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_bar_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            primaryNavItems.forEach { item ->
                                NavigationRailItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateToRoute(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME
                        ) {
                            composable(ROUTE_HOME) {
                                HomeDashboardScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    themeMode = themeMode,
                                    products = products,
                                    orders = orders,
                                    publishingRecords = publishingRecords,
                                    launchSteps = launchSteps,
                                    announcements = announcements,
                                    onNavigate = { mod -> navigateToRoute(mod.route) },
                                    onOpenProductInDesign = { p ->
                                        productVm.selectProduct(p.id)
                                        navigateToRoute(StudioModule.DESIGN_STUDIO.route)
                                    },
                                    onToggleTheme = {
                                        val next = if (themeMode == "DARK") "LIGHT" else "DARK"
                                        sessionVm.setThemeMode(next)
                                    },
                                    onSignOut = { sessionVm.signOut(context) }
                                )
                            }

                            composable(StudioModule.PRODUCT_GENERATOR.route) {
                                ProductGeneratorScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    products = products,
                                    selectedProductId = selectedProductId,
                                    opState = opState,
                                    viewModel = productVm,
                                    onOpenInDesignStudio = { p ->
                                        productVm.selectProduct(p.id)
                                        navigateToRoute(StudioModule.DESIGN_STUDIO.route)
                                    }
                                )
                            }

                            composable(StudioModule.DESIGN_STUDIO.route) {
                                DesignStudioScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    products = products,
                                    selectedProductId = selectedProductId,
                                    brandKit = brandKit,
                                    latestConcept = latestDesignConcept,
                                    viewModel = productVm,
                                    onGoToGenerator = { navigateToRoute(StudioModule.PRODUCT_GENERATOR.route) }
                                )
                            }

                            composable(StudioModule.BUSINESS_BUILDER.route) {
                                BusinessBuilderScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    blueprints = blueprints,
                                    latestBlueprint = latestBlueprint,
                                    launchSteps = launchSteps,
                                    viewModel = productVm
                                )
                            }

                            composable(StudioModule.PUBLISHING_CENTER.route) {
                                PublishingCenterScreen(
                                    user = user,
                                    products = products,
                                    records = publishingRecords,
                                    credentials = credentials,
                                    enabledMarketplaces = enabledMarketplaces,
                                    isBusy = commerceBusy,
                                    viewModel = commerceVm,
                                    onGoToGenerator = { navigateToRoute(StudioModule.PRODUCT_GENERATOR.route) }
                                )
                            }

                            composable(StudioModule.PERSONAL_STORE.route) {
                                StorefrontScreen(
                                    user = user,
                                    storefronts = storefronts,
                                    products = products,
                                    discounts = discounts,
                                    orders = orders,
                                    credentials = credentials,
                                    pendingStripeUrl = pendingStripeUrl,
                                    viewModel = commerceVm,
                                    onGoToGenerator = { navigateToRoute(StudioModule.PRODUCT_GENERATOR.route) }
                                )
                            }

                            composable(StudioModule.MARKETING_DEPT.route) {
                                MarketingDepartmentScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    products = products,
                                    assets = marketingAssets,
                                    preselectedProductId = preselectedMarketingProduct,
                                    isBusy = growthBusy,
                                    viewModel = growthVm,
                                    onGoToGenerator = { navigateToRoute(StudioModule.PRODUCT_GENERATOR.route) }
                                )
                            }

                            composable(StudioModule.ANALYTICS_CENTER.route) {
                                AnalyticsCenterScreen(
                                    user = user,
                                    products = products,
                                    orders = orders,
                                    expenses = expenses,
                                    publishingRecords = publishingRecords,
                                    marketingAssets = marketingAssets,
                                    viewModel = commerceVm,
                                    onLaunchMarketingForProduct = { prodId ->
                                        growthVm.setPreselectedProduct(prodId)
                                        navigateToRoute(StudioModule.MARKETING_DEPT.route)
                                    }
                                )
                            }

                            composable(StudioModule.BUSINESS_COACH.route) {
                                BusinessCoachScreen(
                                    user = user,
                                    isLiveAiConnected = sessionVm.isLiveAiConnected,
                                    messages = coachMessages,
                                    goals = coachGoals,
                                    productCount = products.size,
                                    publishedCount = products.count { it.isListedInStore } +
                                        publishingRecords.count { it.status == PublishStatus.PUBLISHED_LIVE.name },
                                    isBusy = growthBusy,
                                    viewModel = growthVm
                                )
                            }

                            composable(StudioModule.MEMBERSHIP.route) {
                                MembershipScreen(
                                    user = user,
                                    plans = plans,
                                    usageLogs = userUsageLogs,
                                    tickets = userTickets,
                                    viewModel = sessionVm
                                )
                            }

                            composable(StudioModule.ADMIN_CONTROL.route) {
                                val allUsers by adminVm.allUsers.collectAsStateWithLifecycle()
                                val allProducts by adminVm.allProducts.collectAsStateWithLifecycle()
                                val allOrders by adminVm.allOrders.collectAsStateWithLifecycle()
                                val allUsageLogs by adminVm.allUsageLogs.collectAsStateWithLifecycle()
                                val allTickets by adminVm.allTickets.collectAsStateWithLifecycle()
                                val adminEnabledMarketplaces by adminVm.enabledMarketplaces.collectAsStateWithLifecycle()

                                AdminControlScreen(
                                    currentUser = user,
                                    allUsers = allUsers,
                                    allProducts = allProducts,
                                    allOrders = allOrders,
                                    allUsageLogs = allUsageLogs,
                                    allTickets = allTickets,
                                    plans = plans,
                                    announcements = announcements,
                                    enabledMarketplaces = adminEnabledMarketplaces,
                                    viewModel = adminVm
                                )
                            }
                        }
                }
            }
        }
    }
}
