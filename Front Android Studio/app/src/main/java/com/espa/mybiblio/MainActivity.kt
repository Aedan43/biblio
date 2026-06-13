package com.espa.mybiblio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.espa.mybiblio.data.MyBiblioRepository
import com.espa.mybiblio.data.local.MyBiblioDatabase
import com.espa.mybiblio.ui.CatalogViewModel
import com.espa.mybiblio.ui.CatalogViewModelFactory
import com.espa.mybiblio.ui.theme.MyBiblioTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Gérer le cas où la permission est refusée
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askNotificationPermission()
        val database = MyBiblioDatabase.getDatabase(this)
        val repository = MyBiblioRepository(database.bookDao())
        setContent {
            MyBiblioTheme {
                MainApp(repository)
            }
        }
    }
}

@Composable
fun MainApp(repository: MyBiblioRepository) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var currentUserRole by remember { mutableStateOf<String?>(null) }
    val showBottomBar = currentRoute in listOf("dashboard", "catalog", "loans", "profile", "librarian_dashboard", "payments")

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomBar,
        drawerContent = {
            if (showBottomBar) {
                ModalDrawerSheet {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(100.dp)
                            .background(Color(0xFF004D73), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("My Biblio", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    NavigationDrawerItem(
                        label = { Text("Mon Profil") },
                        selected = currentRoute == "profile",
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate("profile")
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    NavigationDrawerItem(
                        label = { Text("Catalogue") },
                        selected = currentRoute == "catalog",
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate("catalog")
                        },
                        icon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    NavigationDrawerItem(
                        label = { Text("Déconnexion", color = Color.Red) },
                        selected = false,
                        onClick = {
                            scope.launch {
                                // 1. On ferme le tiroir et on attend la fin de l'animation
                                drawerState.close()
                                
                                // 2. On vide le token
                                com.espa.mybiblio.data.remote.RetrofitClient.clearToken()
                                
                                // 3. On réinitialise l'état de l'utilisateur
                                currentUserRole = null
                                
                                // 4. On navigue vers le login en vidant toute la pile de navigation
                                navController.navigate("login") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null, tint = Color.Red) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomBar(currentRoute = currentRoute, userRole = currentUserRole) { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        ) { innerPadding: PaddingValues ->
            NavHost(
                navController = navController,
                startDestination = "login",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("login") {
                    LoginScreen(
                        onLoginSuccess = { user ->
                            currentUserRole = user?.role
                            val dest = if (user?.role == "bibliothecaire") "librarian_dashboard" else "dashboard"
                            navController.navigate(dest) { popUpTo("login") { inclusive = true } }
                        },
                        onNavigateToRegister = { navController.navigate("register") },
                        onNavigateToForgotPassword = { navController.navigate("forgot_password") },
                        onNavigateToMembership = { navController.navigate("membership") }
                    )
                }
                composable("librarian_dashboard") {
                    LibrarianDashboardScreen(
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onNavigateToAddBook = { navController.navigate("add_book") },
                        onNavigateToScan = { mode -> navController.navigate("scan?mode=$mode") },
                        onNavigateToImport = { navController.navigate("import_catalog") },
                        onLogout = {
                            com.espa.mybiblio.data.remote.RetrofitClient.clearToken()
                            currentUserRole = null
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }
                composable("dashboard") {
                    DashboardScreen(
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onBookClick = { id -> navController.navigate("detail/$id") },
                        onNavigateToCatalog = { category -> 
                            val route = if (category != null) "catalog?category=$category" else "catalog"
                            navController.navigate(route) 
                        },
                        onNavigateToLoans = { navController.navigate("loans") },
                        onScanClick = { navController.navigate("scan") }
                    )
                }
                composable("catalog?category={category}") { backStackEntry ->
                    val category = backStackEntry.arguments?.getString("category")
                    val vm: CatalogViewModel = viewModel(factory = CatalogViewModelFactory(repository))
                    CatalogScreen(
                        vm, 
                        initialCategory = category ?: "Tout",
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onBookClick = { id -> navController.navigate("detail/$id") }, 
                        onScanClick = { navController.navigate("scan") }
                    )
                }
                composable("detail/{bookId}") { backStackEntry: NavBackStackEntry ->
                    val id = backStackEntry.arguments?.getString("bookId")
                    BookDetailScreen(bookId = id, onBack = { navController.popBackStack() })
                }
                composable("loans") {
                    LoansScreen(
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onScanClick = { navController.navigate("scan") }
                    )
                }
                composable("payments") { PaymentScreen() }
                composable("wishlist") {
                    WishlistScreen(
                        onBack = { navController.popBackStack() },
                        onBookClick = { id -> navController.navigate("detail/$id") }
                    )
                }
                composable("digital_card/{memberId}") { backStackEntry ->
                    val memberId = backStackEntry.arguments?.getString("memberId") ?: ""
                    DigitalCardScreen(
                        onBack = { navController.popBackStack() },
                        memberId = memberId
                    )
                }
                composable("profile") {
                    ProfileScreen(
                        onMenuClick = { scope.launch { drawerState.open() } },
                        userRole = currentUserRole,
                        onLogout = {
                            com.espa.mybiblio.data.remote.RetrofitClient.clearToken()
                            currentUserRole = null
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onNavigateToDigitalCard = { id -> navController.navigate("digital_card/$id") },
                        onNavigateToWishlist = { navController.navigate("wishlist") },
                        onNavigateToImport = { navController.navigate("import_catalog") }
                    )
                }
                composable("scan?mode={mode}") { backStackEntry: NavBackStackEntry ->
                    val mode = backStackEntry.arguments?.getString("mode")
                    QRScannerScreen(
                        onBack = { navController.popBackStack() },
                        onScanSuccess = { res ->
                            when (mode) {
                                "loan" -> navController.navigate("process_loan/$res") { popUpTo("scan") { inclusive = true } }
                                "return" -> navController.navigate("process_return/$res") { popUpTo("scan") { inclusive = true } }
                                else -> navController.navigate("detail/$res") { popUpTo("scan") { inclusive = true } }
                            }
                        }
                    )
                }
                composable("process_loan/{bookId}") { backStackEntry: NavBackStackEntry ->
                    val id = backStackEntry.arguments?.getString("bookId")
                    ProcessLoanScreen(bookId = id, onBack = { navController.popBackStack() }, onSuccess = { navController.popBackStack() })
                }
                composable("process_return/{bookId}") { backStackEntry: NavBackStackEntry ->
                    val id = backStackEntry.arguments?.getString("bookId")
                    ProcessReturnScreen(bookId = id, onBack = { navController.popBackStack() }, onSuccess = { navController.popBackStack() })
                }
                composable("add_book") { AddBookScreen(onBack = { navController.popBackStack() }) }
                composable("import_catalog") { ImportCatalogScreen(onBack = { navController.popBackStack() }) }
                composable("register") { RegisterScreen(onRegisterSuccess = { navController.popBackStack() }, onBack = { navController.popBackStack() }) }
                composable("forgot_password") { ForgotPasswordScreen(onBack = { navController.popBackStack() }) }
                composable("membership") { MembershipScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}

@Composable
fun BottomBar(currentRoute: String?, userRole: String?, onNavigate: (String) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        val items = if (userRole == "bibliothecaire") {
            listOf(
                Triple("Dashboard", "librarian_dashboard", Icons.AutoMirrored.Filled.MenuBook),
                Triple("Catalogue", "catalog", Icons.Default.Search),
                Triple("Emprunts", "loans", Icons.AutoMirrored.Filled.ListAlt),
                Triple("Profil", "profile", Icons.Default.Person)
            )
        } else {
            listOf(
                Triple("Accueil", "dashboard", Icons.Default.Home),
                Triple("Catalogue", "catalog", Icons.AutoMirrored.Filled.MenuBook),
                Triple("Paiements", "payments", Icons.Default.AccountBalanceWallet),
                Triple("Compte", "profile", Icons.Default.Person)
            )
        }
        items.forEach { (label, route, icon) ->
            val isSel = currentRoute == route
            NavigationBarItem(
                selected = isSel,
                onClick = { onNavigate(route) },
                icon = { Icon(icon, contentDescription = null, tint = if (isSel) Color.Black else Color.Gray) },
                label = { Text(label, fontSize = 12.sp) }
            )
        }
    }
}
