package com.example.psiconnect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.psiconnect.ui.components.*
import com.example.psiconnect.ui.theme.*
import com.example.psiconnect.ui.viewmodel.CadastroViewModel

@Composable
fun CadastroScreen(
    onVoltar: () -> Unit,
    vm: CadastroViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AzulClaro, AzulVioleta)
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Branco
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Criar conta",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                CampoTexto(
                    vm.nome,
                    vm::onNomeChange,
                    "Nome completo"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    vm.prontuario,
                    vm::onProntuarioChange,
                    "Prontuário"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    vm.email,
                    vm::onEmailChange,
                    "E-mail"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    vm.senha,
                    vm::onSenhaChange,
                    "Senha"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    vm.confirmarSenha,
                    vm::onConfirmarSenhaChange,
                    "Confirmar senha"
                )

                Spacer(modifier = Modifier.height(20.dp))

                BotaoPrincipal(
                    texto = "Cadastrar",
                    aoClicar = onVoltar
                )

                TextButton(onClick = onVoltar) {
                    Text("Voltar para login")
                }
            }
        }
    }
}