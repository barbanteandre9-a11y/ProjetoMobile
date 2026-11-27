package com.example.psiconnect.data.repository

import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.domain.UsuarioSessao
import kotlinx.coroutines.flow.Flow

interface PsiConnectRepository {
    suspend fun autenticar(prontuario: String, senha: String, perfil: String): UsuarioSessao?
    suspend fun cadastrarPaciente(nome: String, prontuario: String, email: String, senha: String, telefone: String? = null): Long
    suspend fun cadastrarProfissional(nome: String, prontuario: String, email: String, senha: String, tipo: String = "PROFISSIONAL"): Long

    fun observarConsultasAluno(idPaciente: Long): Flow<List<ConsultaDetalhe>>
    fun observarConsultasProfissional(idProfissional: Long): Flow<List<ConsultaDetalhe>>
    fun observarDisponibilidadesAbertas(): Flow<List<DisponibilidadeDetalhe>>
    fun observarDisponibilidadesProfissional(idProfissional: Long): Flow<List<DisponibilidadeDetalhe>>

    suspend fun sincronizarConsultas()
    suspend fun sincronizarHorarios()

    suspend fun criarDisponibilidade(idProfissional: Long, data: String, horaInicio: String, horaFim: String): Long
    suspend fun agendarConsulta(idPaciente: Long, idDisponibilidade: Long): Long
    suspend fun disponibilizarReuniao(idAgendamento: Long, linkMeet: String = "https://meet.google.com/psi-conn-ect")
    suspend fun atualizarStatusConsulta(idAgendamento: Long, novoStatus: String)

    suspend fun cancelarConsulta(idAgendamento: Long)
    suspend fun excluirConsulta(idAgendamento: Long)
}
