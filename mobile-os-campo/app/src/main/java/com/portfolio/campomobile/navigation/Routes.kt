package com.portfolio.campomobile.navigation

sealed class Routes(val rota: String) {
    data object Login : Routes("login")
    data object OrdensList : Routes("ordens")
    data object OrdemDetail : Routes("ordens/{ordemId}") {
        const val ARG_ORDEM_ID = "ordemId"
        fun criarRota(ordemId: String) = "ordens/$ordemId"
    }
}
