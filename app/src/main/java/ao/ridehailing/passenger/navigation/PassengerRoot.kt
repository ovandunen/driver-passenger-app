package ao.ridehailing.passenger.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.feature.auth.AuthScreen
import ao.ridehailing.passenger.feature.auth.OnboardingScreen
import ao.ridehailing.passenger.feature.history.HistoryScreen
import ao.ridehailing.passenger.feature.home.HomeScreen
import ao.ridehailing.passenger.feature.market.MarketplaceScreen
import ao.ridehailing.passenger.feature.pay.CardScreen
import ao.ridehailing.passenger.feature.pay.MethodsScreen
import ao.ridehailing.passenger.feature.pay.PayScreen
import ao.ridehailing.passenger.feature.pay.RateScreen
import ao.ridehailing.passenger.feature.profile.ProfileScreen
import ao.ridehailing.passenger.feature.promo.PromoScreen
import ao.ridehailing.passenger.feature.ride.RideScreen
import ao.ridehailing.passenger.feature.safety.ReportScreen

object Routes {
    const val Auth = "auth"
    const val Otp = "otp"
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Ride = "ride"
    const val Pay = "pay/{rideId}/{amount}/{method}"
    const val Rate = "rate/{rideId}/{amount}"
    const val History = "history"
    const val Profile = "profile"
    const val Methods = "methods"
    const val Card = "card"
    const val Promo = "promo"
    const val Report = "report"
    const val Catalogue = "catalogue/{service}"
}

@Composable
fun PassengerRoot(nav: NavHostController = rememberNavController()) {
    val start = if (BuildConfig.DEV_BYPASS_LOGIN) Routes.Home else Routes.Auth
    NavHost(navController = nav, startDestination = start) {
        composable(Routes.Auth) {
            AuthScreen(
                onDone = { nav.navigate(Routes.Home) { popUpTo(Routes.Auth) { inclusive = true } } },
                onOnboarding = { nav.navigate(Routes.Onboarding) },
            )
        }
        composable(Routes.Onboarding) {
            OnboardingScreen(onDone = { nav.navigate(Routes.Home) { popUpTo(Routes.Auth) { inclusive = true } } })
        }
        composable(Routes.Home) {
            HomeScreen(
                onRide = { nav.navigate(Routes.Ride) },
                onHistory = { nav.navigate(Routes.History) },
                onProfile = { nav.navigate(Routes.Profile) },
                onCatalogue = { service -> nav.navigate("catalogue/$service") },
            )
        }
        composable(Routes.Ride) {
            RideScreen(
                onPay = { id, amount, method -> nav.navigate("pay/$id/$amount/$method") },
                onHome = { nav.popBackStack(Routes.Home, false) },
                onDone = { id, amount -> finishRide(nav, id, amount) },
            )
        }
        composable(
            Routes.Pay,
            arguments = listOf(
                navArgument("rideId") { type = NavType.StringType },
                navArgument("amount") { type = NavType.LongType },
                navArgument("method") { type = NavType.StringType },
            ),
        ) { entry ->
            PayScreen(
                rideId = entry.arguments?.getString("rideId").orEmpty(),
                amountKz = entry.arguments?.getLong("amount") ?: 0L,
                method = entry.arguments?.getString("method") ?: "CASH",
                onRate = { id, amount -> finishRide(nav, id, amount) },
                onHome = { nav.popBackStack(Routes.Home, false) },
                onMethods = { nav.navigate(Routes.Methods) },
            )
        }
        composable(
            Routes.Rate,
            arguments = listOf(
                navArgument("rideId") { type = NavType.StringType },
                navArgument("amount") { type = NavType.LongType },
            ),
        ) { entry ->
            RateScreen(
                rideId = entry.arguments?.getString("rideId").orEmpty(),
                amountKz = entry.arguments?.getLong("amount") ?: 0L,
                onHome = { nav.popBackStack(Routes.Home, false) },
                onReport = { nav.navigate(Routes.Report) },
            )
        }
        composable(Routes.History) {
            HistoryScreen(onHome = { nav.popBackStack(Routes.Home, false) }, onProfile = { nav.navigate(Routes.Profile) })
        }
        composable(Routes.Profile) {
            ProfileScreen(
                onMethods = { nav.navigate(Routes.Methods) },
                onHistory = { nav.navigate(Routes.History) },
                onPromo = { nav.navigate(Routes.Promo) },
                onLogout = { nav.navigate(Routes.Auth) { popUpTo(Routes.Home) { inclusive = true } } },
                onHome = { nav.popBackStack(Routes.Home, false) },
            )
        }
        composable(Routes.Methods) {
            MethodsScreen(onAddCard = { nav.navigate(Routes.Card) }, onBack = { nav.popBackStack() })
        }
        composable(Routes.Card) { CardScreen(onDone = { nav.popBackStack() }) }
        composable(Routes.Promo) { PromoScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.Report) { ReportScreen(onDone = { nav.popBackStack() }) }
        composable(Routes.Catalogue, arguments = listOf(navArgument("service") { type = NavType.StringType })) { entry ->
            MarketplaceScreen(service = entry.arguments?.getString("service").orEmpty(), onBack = { nav.popBackStack() })
        }
    }
}

private fun finishRide(nav: NavHostController, rideId: String, amount: Long) {
    nav.navigate("rate/$rideId/$amount") {
        popUpTo(Routes.Ride) { inclusive = true }
        launchSingleTop = true
    }
}
