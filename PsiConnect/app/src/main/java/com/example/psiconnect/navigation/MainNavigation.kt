package com.example.psiconnect.navigation

import androidx.compose.runtime.*
import com.example.psiconnect.ui.screens.*

@Composable
fun MainNavigation() {

    var telaAtual by remember {
        mutableStateOf("login")
    }

    when (telaAtual) {

        "login" -> {
            LoginScreen(
                onLogin = { perfil ->
                    telaAtual = if (perfil == "Aluno") {
                        "aluno"
                    } else {
                        "profissional"
                    }
                },
                onCadastro = {
                    telaAtual = "cadastro"
                }
            )
        }

        "cadastro" -> {
            CadastroScreen(
                onVoltar = {
                    telaAtual = "login"
                }
            )
        }

        "aluno" -> {
            AlunoHomeScreen(
                onAgendar = {
                    telaAtual = "agendamento"
                },
                onSair = {
                    telaAtual = "login"
                }
            )
        }

        "profissional" -> {
            ProfissionalHomeScreen(
                onSair = {
                    telaAtual = "login"
                }
            )
        }

        "agendamento" -> {
            AgendamentoScreen(
                onVoltar = {
                    telaAtual = "aluno"
                }
            )
        }
    }
}