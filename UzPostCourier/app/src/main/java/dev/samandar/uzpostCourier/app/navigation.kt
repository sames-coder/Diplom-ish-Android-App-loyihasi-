package dev.samandar.uzpostCourier.app


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.CourierDashboardScreen
import dev.samandar.uzpostCourier.presentation.delivery.Delivery_screen.DeliveryActionScreen

object Routes {
    const val DASHBOARD = "dashboard"
    const val DELIVERY = "delivery/{trackCode}" // Dinamik yo'nalish

    // Trek kodni xavfsiz jo'natish uchun yordamchi funksiya
    fun deliveryWithCode(code: String) = "delivery/$code"
}

@Composable
fun CourierNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        // 1. ASOSIY RO'YXAT EKRANI
        composable(Routes.DASHBOARD) {
            CourierDashboardScreen(
                onNavigateToDeliveryOptions = { trackCode ->
                    // Kartochka bosilganda trek kod bilan Kamera ekraniga o'tamiz
                    navController.navigate(Routes.deliveryWithCode(trackCode))
                }
            )
        }

        // 2. KAMERA VA TASDIQLASH EKRANI (Safe Drop Action)
        composable(
            route = Routes.DELIVERY,
            arguments = listOf(navArgument("trackCode") { type = NavType.StringType })
        ) { backStackEntry ->
            // Argumentni ushlab olamiz
            val trackCode = backStackEntry.arguments?.getString("trackCode") ?: ""

            DeliveryActionScreen(
                trackCode = trackCode,
                onBackClick = {
                    navController.popBackStack()
                },
                onSuccessFinish = {
                    // Muvaffaqiyatli yetkazilgach, orqadagi barcha ekranlarni tozalab Dashboard'ga qaytamiz
                    // (Kuryer "Orqaga" tugmasini bossa, yana tasdiqlangan posilkaga qaytib qolmasligi uchun)
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
    }
}