package com.example.psiconnect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.psiconnect.ui.components.*
import com.example.psiconnect.ui.theme.*
import com.example.psiconnect.ui.viewmodel.CadastroViewModel

@Composable
fun CadastroScreen(
    onVoltar: () -> Unit,
    vm: CadastroViewModel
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

                Spacer(modifier = Modifier.height(16.dp))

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
                    valor = vm.nome,
                    aoAlterar = vm::onNomeChange,
                    label = "Nome completo"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    valor = vm.prontuario,
                    aoAlterar = vm::onProntuarioChange,
                    label = "Prontuário"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    valor = vm.email,
                    aoAlterar = vm::onEmailChange,
                    label = "E-mail"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    valor = vm.senha,
                    aoAlterar = vm::onSenhaChange,
                    label = "Senha",
                    isSenha = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                CampoTexto(
                    valor = vm.confirmarSenha,
                    aoAlterar = vm::onConfirmarSenhaChange,
                    label = "Confirmar senha",
                    isSenha = true
                )

                vm.erroCadastro?.let { erro ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = erro,
                        color = Vermelho,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                BotaoPrincipal(
                    texto = "Cadastrar",
                    aoClicar = {
                        vm.fazerCadastro {
                            onVoltar()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        vm.limparCampos()
                        onVoltar()
                    }
                ) {
                    Text("Voltar para login")
                }
            }
        }
    }
}
