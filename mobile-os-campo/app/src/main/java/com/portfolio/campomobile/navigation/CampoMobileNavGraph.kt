package com.portfolio.campomobile.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.portfolio.campomobile.ui.login.LoginScreen
import com.portfolio.campomobile.ui.ordens.detail.OrdemDetailScreen
import com.portfolio.campomobile.ui.ordens.list.OrdensListScreen

@Composable
fun CampoMobileNavGraph(appViewModel: AppViewModel = hiltViewModel()) {
    when (val estado = appViewModel.sessao.collectAsState().value) {
        SessaoEstado.Carregando -> TelaDeCarregamento()
        is SessaoEstado.Definida -> {
            val navController = rememberNavController()
            val destinoInicial = if (estado.tecnico != null) Routes.OrdensList.rota else Routes.Login.rota

            NavHost(navController = navController, startDestination = destinoInicial) {
                composable(Routes.Login.rota) {
                    LoginScreen(
                        aoLogar = {
                            navController.navigate(Routes.OrdensList.rota) {
                                popUpTo(Routes.Login.rota) { inclusive = true }
                            }
                        },
                    )
                }

                composable(Routes.OrdensList.rota) {
                    OrdensListScreen(
                        aoAbrirOrdem = { ordemId -> navController.navigate(Routes.OrdemDetail.criarRota(ordemId)) },
                        aoSair = {
                            navController.navigate(Routes.Login.rota) {
                                popUpTo(0)
                            }
                        },
                    )
                }

                composable(
                    route = Routes.OrdemDetail.rota,
                    arguments = listOf(navArgument(Routes.OrdemDetail.ARG_ORDEM_ID) { type = NavType.StringType }),
                ) {
                    OrdemDetailScreen(aoVoltar = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun TelaDeCarregamento() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
