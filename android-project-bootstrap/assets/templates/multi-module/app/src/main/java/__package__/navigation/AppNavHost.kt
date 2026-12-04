package {{PACKAGE}}.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import {{PACKAGE}}.feature.home.navigation.HomeRoute
import {{PACKAGE}}.feature.home.navigation.homeScreen

/**
 * The app's navigation graph. Each feature contributes a `NavGraphBuilder.xxxScreen()` extension
 * and a `NavController.navigateToXxx()` extension; wire them together here.
 */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        homeScreen()
    }
}
