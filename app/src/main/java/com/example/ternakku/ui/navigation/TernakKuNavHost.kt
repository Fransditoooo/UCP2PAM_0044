package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.di.AppContainer
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.LoginViewModel
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.auth.RegisterViewModel
import com.example.ternakku.ui.hewan.HewanFormScreen
import com.example.ternakku.ui.hewan.HewanFormViewModel
import com.example.ternakku.ui.hewan.HewanListScreen
import com.example.ternakku.ui.hewan.HewanListViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan"
    const val HEWAN_FORM = "hewan/form?hewanId={hewanId}"

    fun hewanForm(hewanId: Int? = null): String =
        if (hewanId == null) "hewan/form?hewanId=-1" else "hewan/form?hewanId=$hewanId"
}

@Composable
fun TernakKuNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val startDestination = if (container.sessionManager.isLoggedIn) Routes.HEWAN_LIST else Routes.LOGIN

    val sessionExpired by container.sessionManager.sessionExpired.collectAsStateWithLifecycle()

    // Token kadaluarsa / ditolak server → kembali ke halaman login.
    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            container.sessionManager.onExpiryHandled()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel(
                factory = LoginViewModel.factory(container.authRepository)
            )
            LoginScreen(
                viewModel = vm,
                onLoggedIn = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val vm: RegisterViewModel = viewModel(
                factory = RegisterViewModel.factory(container.authRepository)
            )
            RegisterScreen(
                viewModel = vm,
                onRegistered = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HEWAN_LIST) {
            val vm: HewanListViewModel = viewModel(
                factory = HewanListViewModel.factory(container.hewanRepository)
            )

            // Muat ulang setiap kali layar ini kembali ditampilkan (mis. setelah simpan).
            LaunchedEffect(Unit) { vm.load(isRefresh = vm.uiState.value.items.isNotEmpty()) }

            HewanListScreen(
                viewModel = vm,
                username = container.sessionManager.username,
                onAddClick = { navController.navigate(Routes.hewanForm()) },
                onItemClick = { hewan -> navController.navigate(Routes.hewanForm(hewan.id)) },
                onLogout = {
                    container.authRepository.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = rawId.takeIf { it > 0 }

            val vm: HewanFormViewModel = viewModel(
                key = "hewan_form_${hewanId ?: "new"}",
                factory = HewanFormViewModel.factory(container.hewanRepository, hewanId)
            )

            HewanFormScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
