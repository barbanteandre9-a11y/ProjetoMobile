package com.example.psiconnect.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.psiconnect.data.repository.PsiConnectRepository
import com.example.psiconnect.data.session.SessionManager
import com.example.psiconnect.ui.screens.*
import com.example.psiconnect.ui.viewmodel.*

@Composable
fun MainNavigation(repository: PsiConnectRepository) {

    var telaAtual by remember {
        mutableStateOf("login")
    }

    val loginVm = viewModel<LoginViewModel> {
        LoginViewModel(repository)
    }

    val cadastroVm = viewModel<CadastroViewModel> {
        CadastroViewModel(repository)
    }

    when (telaAtual) {

        "login" -> {
            LoginScreen(
                onLogin = { perfil ->
                    telaAtual = if (perfil.equals("Aluno", ignoreCase = true)) {
                        "aluno"
                    } else {
                        "profissional"
                    }
                },
                onCadastro = {
                    cadastroVm.limparCampos()
                    telaAtual = "cadastro"
                },
                vm = loginVm
            )
        }

        "cadastro" -> {
            CadastroScreen(
                onVoltar = {
                    cadastroVm.limparCampos()
                    telaAtual = "login"
                },
                vm = cadastroVm
            )
        }

        "aluno" -> {
            val vm = viewModel<AlunoHomeViewModel> {
                AlunoHomeViewModel(repository)
            }
            AlunoHomeScreen(
                onAgendar = {
                    telaAtual = "agendamento"
                },
                onSair = {
                    loginVm.limparCampos()
                    telaAtual = "login"
                },
                vm = vm
            )
        }

        "profissional" -> {
            val vm = viewModel<ProfissionalHomeViewModel> {
                ProfissionalHomeViewModel(repository)
            }
            ProfissionalHomeScreen(
                onDisponibilizar = {
                    telaAtual = "agendamento"
                },
                onSair = {
                    loginVm.limparCampos()
                    telaAtual = "login"
                },
                vm = vm
            )
        }

        "agendamento" -> {
            val vm = viewModel<AgendamentoViewModel> {
                AgendamentoViewModel(repository)
            }
            AgendamentoScreen(
                onVoltar = {
                    telaAtual = if (SessionManager.sessaoAtual?.perfil == "Profissional") {
                        "profissional"
                    } else {
                        "aluno"
                    }
                },
                vm = vm
            )
        }
    }
}
