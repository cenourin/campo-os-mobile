package com.portfolio.campomobile.ui.login

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.repository.AuthRepository
import com.portfolio.campomobile.domain.usecase.LoginUseCase
import com.portfolio.campomobile.ui.theme.CampoMobileTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

/**
 * Teste instrumentado (roda em dispositivo/emulador via Android Studio, não no sandbox deste
 * ambiente). O ViewModel é construído diretamente com um repositório fake local — sem Hilt —
 * para manter o teste independente de infraestrutura de injeção de dependência.
 */
private class AuthRepositoryFakeParaTeste : AuthRepository {
    override fun observarSessao(): Flow<Tecnico?> = flowOf(null)
    override suspend fun login(usuario: String, senha: String): Result<Tecnico> =
        Result.success(Tecnico("tec-1", "Técnico Teste", "token"))
    override suspend fun logout() = Unit
}

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun criarViewModel() = LoginViewModel(LoginUseCase(AuthRepositoryFakeParaTeste()))

    @Test
    fun preencherCredenciaisDeDemonstracao_preencheOsCampos() {
        composeTestRule.setContent {
            CampoMobileTheme {
                LoginScreen(aoLogar = {}, viewModel = criarViewModel())
            }
        }

        composeTestRule.onNodeWithText("Preencher credenciais de demonstração").assertIsDisplayed()
        composeTestRule.onNodeWithText("Preencher credenciais de demonstração").performClick()

        composeTestRule.onNodeWithText("tecnico.demo").assertIsDisplayed()
    }

    @Test
    fun digitarUsuario_atualizaOCampoDeTexto() {
        composeTestRule.setContent {
            CampoMobileTheme {
                LoginScreen(aoLogar = {}, viewModel = criarViewModel())
            }
        }

        composeTestRule.onNodeWithText("Usuário").performTextInput("tecnico.teste")

        composeTestRule.onNodeWithText("tecnico.teste").assertIsDisplayed()
    }
}
