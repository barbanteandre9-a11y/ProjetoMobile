package com.example.psiconnect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.psiconnect.ui.components.*
import com.example.psiconnect.ui.theme.*
import com.example.psiconnect.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit,
    onCadastro: () -> Unit,
    vm: LoginViewModel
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
        Text(
            text = "PsiConnect",
            style = MaterialTheme.typography.headlineLarge,
            color = Branco
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Conectando você ao cuidado psicológico",
            color = Branco
        )

        Spacer(modifier = Modifier.height(35.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Branco
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Bem-vindo!",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text("Selecione seu perfil")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = vm.perfil == "Aluno",
                        onClick = { vm.onPerfilChange("Aluno") },
                        label = { Text("Aluno") }
                    )

                    FilterChip(
                        selected = vm.perfil == "Profissional",
                        onClick = { vm.onPerfilChange("Profissional") },
                        label = { Text("Profissional") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                CampoTexto(
                    valor = vm.prontuario,
                    aoAlterar = vm::onProntuarioChange,
                    label = "Prontuário / Usuário"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CampoTexto(
                    valor = vm.senha,
                    aoAlterar = vm::onSenhaChange,
                    label = "Senha",
                    isSenha = true
                )

                vm.erroLogin?.let { erro ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = erro,
                        color = Vermelho,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                BotaoPrincipal(
                    texto = "Entrar",
                    aoClicar = {
                        vm.fazerLogin { perfil ->
                            onLogin(perfil)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = onCadastro) {
                    Text("Ainda não possui conta? Cadastre-se")
                }
            }
        }
    }
}
