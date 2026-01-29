package com.example.ecommerce.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecommerce.R
import com.example.ecommerce.screens.ProductListScreen
import com.example.ecommerce.screens.ProductDetailScreen
import com.example.ecommerce.screens.CartScreen
import com.example.ecommerce.screens.LoginScreen
import com.example.ecommerce.screens.RegisterScreen
import com.example.ecommerce.screens.ProfileScreen
import com.example.ecommerce.screens.CheckoutScreen
import com.example.ecommerce.viewmodel.AuthViewModel
import com.example.ecommerce.viewmodel.ProductViewModel
import com.example.ecommerce.viewmodel.CartViewModel

enum class AppScreen(
    @StringRes val title: Int,
    val icon: ImageVector
) {
    ProductList(title = R.string.products, icon = Icons.Default.Home),
    ProductDetail(title = R.string.product_detail, icon = Icons.Default.Home),
    Cart(title = R.string.cart, icon = Icons.Default.ShoppingCart),
    Login(title = R.string.login, icon = Icons.Default.Person),
    Register(title = R.string.register, icon = Icons.Default.PersonAdd),
    Profile(title = R.string.profile, icon = Icons.Default.Person),
    Checkout(title = R.string.checkout, icon = Icons.Default.ShoppingCart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    currentScreen: AppScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    cartItemCount: Int = 0,
    userName: String? = null,
    onUserNameClick: () -> Unit = {}
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title), color = Color.White) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = Color.Black
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        actions = {
            // Show username if available and not on login/register screens
            if (userName != null && currentScreen != AppScreen.Login && currentScreen != AppScreen.Register) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onUserNameClick() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = userName.split(" ").firstOrNull() ?: userName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
            }

            // Cart icon with badge
            if (currentScreen != AppScreen.Cart && currentScreen != AppScreen.Login && currentScreen != AppScreen.Register) {
                BadgedBox(
                    badge = {
                        if (cartItemCount > 0) {
                            Badge(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ) {
                                Text("$cartItemCount")
                            }
                        }
                    }
                ) {
                    IconButton(onClick = { /* Navigate to cart handled by bottom nav */ }) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun BottomNavigationBar(
    currentDestination: NavDestination?,
    onTabSelected: (AppScreen) -> Unit,
    cartItemCount: Int = 0
) {
    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White
    ) {
        // Products Tab
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any {
                it.route == AppScreen.ProductList.name
            } == true,
            onClick = { onTabSelected(AppScreen.ProductList) },
            icon = {
                Icon(
                    imageVector = AppScreen.ProductList.icon,
                    contentDescription = stringResource(AppScreen.ProductList.title)
                )
            },
            label = { Text(stringResource(AppScreen.ProductList.title)) },
            alwaysShowLabel = true
        )

        // Cart Tab
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any {
                it.route == AppScreen.Cart.name
            } == true,
            onClick = { onTabSelected(AppScreen.Cart) },
            icon = {
                BadgedBox(
                    badge = {
                        if (cartItemCount > 0) {
                            Badge(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ) {
                                Text("$cartItemCount", color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = AppScreen.Cart.icon,
                        contentDescription = stringResource(AppScreen.Cart.title)
                    )
                }
            },
            label = { Text(stringResource(AppScreen.Cart.title)) },
            alwaysShowLabel = true
        )
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = when (backStackEntry?.destination?.route) {
        "${AppScreen.ProductDetail.name}/{productId}" -> AppScreen.ProductDetail
        AppScreen.ProductList.name -> AppScreen.ProductList
        AppScreen.Cart.name -> AppScreen.Cart
        AppScreen.Profile.name -> AppScreen.Profile
        AppScreen.Checkout.name -> AppScreen.Checkout
        AppScreen.Login.name -> AppScreen.Login
        AppScreen.Register.name -> AppScreen.Register
        else -> AppScreen.ProductList
    }

    val currentDestination = navController.currentDestination
    val cartItemCount by cartViewModel.cartItemCount.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val useInsets = currentScreen != AppScreen.ProductDetail

    Scaffold(
        contentWindowInsets = if (useInsets) ScaffoldDefaults.contentWindowInsets else WindowInsets(0),
        topBar = {
            AppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },
                cartItemCount = cartItemCount,
                userName = currentUser?.full_name,
                onUserNameClick = {
                    navController.navigate(AppScreen.Profile.name)
                }
            )
        },
        bottomBar = {
            when (currentScreen) {
                AppScreen.ProductList, AppScreen.ProductDetail, AppScreen.Cart -> {
                    BottomNavigationBar(
                        currentDestination = currentDestination,
                        cartItemCount = cartItemCount,
                        onTabSelected = { screen ->
                            navController.navigate(screen.name) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                else -> {}
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Login.name,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (currentScreen == AppScreen.ProductDetail) {
                        Modifier.padding(top = innerPadding.calculateTopPadding())
                    } else {
                        Modifier.padding(innerPadding)
                    }
                )
        ) {
            // Login Screen
            composable(route = AppScreen.Login.name) {
                LoginScreen(
                    onNavigateToRegister = {
                        navController.navigate(AppScreen.Register.name)
                    },
                    onLoginSuccess = {
                        navController.navigate(AppScreen.ProductList.name) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    authViewModel = authViewModel
                )
            }

            // Register Screen
            composable(route = AppScreen.Register.name) {
                RegisterScreen(
                    onNavigateToLogin = {
                        navController.navigate(AppScreen.Login.name)
                    },
                    onRegisterSuccess = {
                        navController.navigate(AppScreen.ProductList.name) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    authViewModel = authViewModel
                )
            }

            // Product List Screen
            composable(route = AppScreen.ProductList.name) {
                ProductListScreen(
                    viewModel = productViewModel,
                    onProductClick = { product ->
                        navController.navigate("${AppScreen.ProductDetail.name}/${product.id}")
                    },
                )
            }

            // Product Detail Screen
            composable(
                route = "${AppScreen.ProductDetail.name}/{productId}",
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getInt("productId")
                ProductDetailScreen(
                    productId = productId,
                    viewModel = productViewModel,
                    cartViewModel = cartViewModel,
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                )
            }

            // Cart Screen
            composable(route = AppScreen.Cart.name) {
                CartScreen(
                    cartViewModel = cartViewModel,

                    onCheckoutClick = {
                        navController.navigate(AppScreen.Checkout.name)
                    }
                )
            }

            // Profile Screen
            composable(route = AppScreen.Profile.name) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    onLogout = {
                        navController.navigate(AppScreen.Login.name) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // Checkout Screen
            composable(route = AppScreen.Checkout.name) {
                CheckoutScreen(
                    cartViewModel = cartViewModel,
                    authViewModel = authViewModel,
                    onNavigateBack = {
                        navController.navigateUp()
                    },
                    onOrderComplete = {
                        navController.navigate(AppScreen.ProductList.name) {
                            popUpTo(AppScreen.ProductList.name) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}