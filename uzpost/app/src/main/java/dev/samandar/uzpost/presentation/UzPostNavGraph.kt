package dev.samandar.uzpost.presentation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.samandar.uzpost.calculator_feature.helper.ArMeasureScreenWithPermission
import dev.samandar.uzpost.calculator_feature.screen.CalculatorScreen
import dev.samandar.uzpost.calculator_feature.viewmodel.CalculatorViewModel
import dev.samandar.uzpost.order.presentation.view.OrderDetailsScreen
import dev.samandar.uzpost.presentation.screen.HomeScreen
import dev.samandar.uzpost.presentation.screen.ProfileScreen
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.event.SafeDropEvent
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens.MapPickerScreen
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens.ParcelCheckoutScreen
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.viewmodel.SafeDropViewModel

// Route constants o'zgarishsiz qoladi
object Routes {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val CALCULATOR = "calculator"
    const val CHECKOUT_SCREEN = "checkout_screen"
    const val AR_MEASURE = "ar_measure"
    const val MAP_PICKER = "map_picker/{isSender}"
    const val TRACK = "track/{trackCode}"
    const val CREATE = "create"
    const val INDEX = "index"
    const val FINANCE = "finance"
    const val ADD_CARD = "add_card"
    const val TRANSFERS = "transfers"
    const val PAYMENTS = "payments"
    const val REQUISITES = "requisites"

    fun trackWithCode(trackCode: String) = "track/$trackCode"
    fun mapPickerWithArg(isSender: Boolean) = "map_picker/$isSender"
}

@Composable
fun UzPostNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // 🔥 1. PREMIUM ANIMATSIYA SOZLAMALARI
    val animDuration = 500 // Biroz uzoqroq vaqt silliqlikni ta'minlaydi
    // Apple-style silliq tormozlanish (Juda tez boshlanib, oxirida sekin joyiga tushadi)
    val premiumEasing = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1.0f)

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,

        // 🔥 2. YANGI EKRAN OCHILISHI (Enter)
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth }, // O'ngdan keladi
                animationSpec = tween(animDuration, easing = premiumEasing)
            ) + fadeIn(animationSpec = tween(animDuration, easing = premiumEasing))
        },

        // 🔥 3. JORIY EKRANNING ORQAGA O'TISHI (Exit - Parallax & Depth)
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth / 4 }, // To'liq chiqmaydi, yarmida qoladi
                animationSpec = tween(animDuration, easing = premiumEasing)
            ) + fadeOut(animationSpec = tween(animDuration, easing = premiumEasing)) +
                    scaleOut(targetScale = 0.95f, animationSpec = tween(animDuration, easing = premiumEasing)) // Biros kichrayadi (3D Depth)
        },

        // 🔥 4. ORQADAGI EKRANNING QAYTIB KELISHI (PopEnter)
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth / 4 }, // Orqadan keladi
                animationSpec = tween(animDuration, easing = premiumEasing)
            ) + fadeIn(animationSpec = tween(animDuration, easing = premiumEasing)) +
                    scaleIn(initialScale = 0.95f, animationSpec = tween(animDuration, easing = premiumEasing)) // Asl holatiga kattalashadi
        },

        // 🔥 5. JORIY EKRANNI YOPISH VA CHIQIB KETISH (PopExit)
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth }, // O'ngga to'liq chiqib ketadi
                animationSpec = tween(animDuration, easing = premiumEasing)
            ) + fadeOut(animationSpec = tween(animDuration, easing = premiumEasing))
        }
    ) {
        // ==========================================
        // 🚀 EKRANLAR (Ro'yxat)
        // ==========================================
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToCalculator = { navController.navigate(Routes.CALCULATOR) },
                onNavigateToCreateParcel = { navController.navigate(Routes.CHECKOUT_SCREEN) },
                onNavigateToIndexSearch = { navController.navigate(Routes.INDEX) },
                onNavigateToTrack = { code -> navController.navigate(Routes.trackWithCode(code)) },
                onNavigateToTransfers = { navController.navigate(Routes.TRANSFERS) },
                onNavigateToPayments = { navController.navigate(Routes.PAYMENTS) },
                onNavigateToRequisites = { navController.navigate(Routes.REQUISITES) },
                onNavigateToAddCard = { navController.navigate(Routes.ADD_CARD) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.CALCULATOR) { backStackEntry ->
            val viewModel: CalculatorViewModel = hiltViewModel()
            val savedStateHandle = backStackEntry.savedStateHandle
            val arResult = savedStateHandle.get<FloatArray>("ar_result")

            LaunchedEffect(arResult) {
                if (arResult != null && arResult.size == 3) {
                    viewModel.onArMeasurementComplete(arResult[0], arResult[1], arResult[2])
                    savedStateHandle.remove<FloatArray>("ar_result")
                }
            }
            CalculatorScreen(
                onBack = { navController.popBackStack() },
                onOpenArMeasure = { navController.navigate(Routes.AR_MEASURE) },
                viewModel = viewModel
            )
        }

        composable(Routes.AR_MEASURE) {
            ArMeasureScreenWithPermission(
                onBack = { navController.popBackStack() },
                onMeasureDone = { l, w, h ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "ar_result",
                        floatArrayOf(l, w, h)
                    )
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.CHECKOUT_SCREEN) { backStackEntry ->
            val safeDropViewModel: SafeDropViewModel = hiltViewModel()

            val savedStateHandle = backStackEntry.savedStateHandle
            val mapAddress = savedStateHandle.get<String>("map_address")
            val mapLat = savedStateHandle.get<Double>("map_lat")
            val mapLng = savedStateHandle.get<Double>("map_lng")
            val mapIsSender = savedStateHandle.get<Boolean>("map_is_sender")

            LaunchedEffect(mapAddress, mapLat, mapLng, mapIsSender) {
                if (mapAddress != null && mapLat != null && mapLng != null && mapIsSender != null) {
                    if (mapIsSender) {
                        safeDropViewModel.onEvent(SafeDropEvent.OnSenderAddressSelected(mapAddress, mapLat, mapLng))
                    } else {
                        safeDropViewModel.onEvent(SafeDropEvent.OnReceiverAddressSelected(mapAddress, mapLat, mapLng))
                    }
                    savedStateHandle.remove<String>("map_address")
                    savedStateHandle.remove<Double>("map_lat")
                    savedStateHandle.remove<Double>("map_lng")
                    savedStateHandle.remove<Boolean>("map_is_sender")
                }
            }

            ParcelCheckoutScreen(
                safeDropViewModel = safeDropViewModel,
                onBackClick = { navController.popBackStack() },
                onCompleteOrderClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onOpenMapPicker = { isSender ->
                    navController.navigate(Routes.mapPickerWithArg(isSender))
                },
                navController = navController
            )
        }

        composable(
            route = Routes.MAP_PICKER,
            arguments = listOf(navArgument("isSender") { type = NavType.BoolType })
        ) { backStackEntry ->
            val isSender = backStackEntry.arguments?.getBoolean("isSender") ?: true

            MapPickerScreen(
                isSender = isSender,
                onBackClick = { navController.popBackStack() },
                onLocationConfirmed = { addressText, lat, lng ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set("map_address", addressText)
                        set("map_lat", lat)
                        set("map_lng", lng)
                        set("map_is_sender", isSender)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onNavigateToOrderDetails = { code -> navController.navigate(Routes.trackWithCode(code)) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TRACK,
            arguments = listOf(navArgument("trackCode") { type = NavType.StringType })
        ) {
            OrderDetailsScreen(onBackClick = { navController.popBackStack() })
        }

        // Placeholderlar
        composable(Routes.CREATE) { }
        composable(Routes.INDEX) { }
        composable(Routes.ADD_CARD) { }
        composable(Routes.TRANSFERS) { }
        composable(Routes.PAYMENTS) { }
        composable(Routes.REQUISITES) { }
    }
}