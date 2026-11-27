package com.example.psiconnect.data.repository

import com.example.psiconnect.data.domain.ConsultaDetalhe
import com.example.psiconnect.data.domain.DisponibilidadeDetalhe
import com.example.psiconnect.data.domain.UsuarioSessao
import com.example.psiconnect.data.local.dao.ConsultaDao
import com.example.psiconnect.data.local.dao.HorarioDao
import com.example.psiconnect.data.local.dao.UsuarioDao
import com.example.psiconnect.data.local.entity.ConsultaEntity
import com.example.psiconnect.data.local.entity.HorarioEntity
import com.example.psiconnect.data.local.entity.UsuarioEntity
import com.example.psiconnect.data.remote.api.PsiConnectApiService
import com.example.psiconnect.data.remote.dto.*
import com.example.psiconnect.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

class PsiConnectRepositoryImpl(
    private val usuarioDao: UsuarioDao,
    private val horarioDao: HorarioDao,
    private val consultaDao: ConsultaDao,
    private val apiService: PsiConnectApiService
) : PsiConnectRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    override suspend fun autenticar(
        prontuario: String,
        senha: String,
        perfil: String
    ): UsuarioSessao? = withContext(Dispatchers.IO) {
        val prontuarioLimpo = prontuario.trim()
        val senhaLimpa = senha.trim()

        try {
            val response = apiService.login(
                LoginRequest(
                    prontuario = prontuarioLimpo,
                    senha = senhaLimpa,
                    perfil = perfil
                )
            )

            if (response.isSuccessful && response.body() != null) {
                val loginData = response.body()!!
                val u = loginData.usuario
                val sessao = UsuarioSessao(
                    id = u.id,
                    nome = u.nome,
                    prontuario = u.prontuario,
                    perfil = u.perfil,
                    email = u.email
                )

                // Define token e usuário na sessão
                SessionManager.definirSessao(sessao, loginData.accessToken)

                // Salva usuário no cache Room
                usuarioDao.inserir(
                    UsuarioEntity(
                        id = u.id,
                        nome = u.nome,
                        prontuario = u.prontuario,
                        email = u.email ?: "",
                        senha = senhaLimpa,
                        perfil = u.perfil,
                        especialidade = u.especialidade
                    )
                )

                // Dispara sincronização inicial de dados remotos para o cache
                repositoryScope.launch {
                    try {
                        sincronizarConsultas()
                    } catch (_: Exception) {}
                    try {
                        sincronizarHorarios()
                    } catch (_: Exception) {}
                }

                return@withContext sessao
            } else if (response.code() == 401) {
                return@withContext null
            } else {
                // Tenta fallback offline
                return@withContext tentarLoginOffline(prontuarioLimpo, senhaLimpa, perfil)
            }
        } catch (e: Exception) {
            // Em caso de erro de rede (sem conexão/servidor indisponível), tenta o cache Room
            val usuarioOffline = tentarLoginOffline(prontuarioLimpo, senhaLimpa, perfil)
            if (usuarioOffline != null) {
                return@withContext usuarioOffline
            }
            throw RuntimeException("Não foi possível conectar ao webservice: ${e.message ?: "falha de conexão"}")
        }
    }

    private fun tentarLoginOffline(prontuario: String, senha: String, perfil: String): UsuarioSessao? {
        val cached = usuarioDao.autenticar(prontuario, senha, perfil) ?: return null
        val sessao = UsuarioSessao(
            id = cached.id,
            nome = cached.nome,
            prontuario = cached.prontuario,
            perfil = cached.perfil,
            email = cached.email
        )
        SessionManager.definirSessao(sessao, null)
        return sessao
    }

    override suspend fun cadastrarPaciente(
        nome: String,
        prontuario: String,
        email: String,
        senha: String,
        telefone: String?
    ): Long = withContext(Dispatchers.IO) {
        val request = CadastroRequest(
            nome = nome.trim(),
            prontuario = prontuario.trim(),
            email = email.trim(),
            senha = senha.trim(),
            perfil = "Aluno",
            especialidade = null
        )

        try {
            val response = apiService.cadastro(request)
            if (response.isSuccessful && response.body()?.dataResponse != null) {
                val created = response.body()!!.dataResponse!!
                usuarioDao.inserir(
                    UsuarioEntity(
                        id = created.id,
                        nome = created.nome,
                        prontuario = created.prontuario,
                        email = created.email ?: "",
                        senha = senha.trim(),
                        perfil = "Aluno"
                    )
                )
                return@withContext created.id
            } else if (response.code() == 409) {
                throw IllegalArgumentException("Já existe um estudante com este prontuário.")
            } else {
                val msg = response.body()?.message ?: "Erro ao cadastrar usuário no webservice."
                throw RuntimeException(msg)
            }
        } catch (e: Exception) {
            if (e is IllegalArgumentException) throw e
            throw RuntimeException("Erro ao comunicar com o webservice: ${e.message ?: "falha de conexão"}")
        }
    }

    override suspend fun cadastrarProfissional(
        nome: String,
        prontuario: String,
        email: String,
        senha: String,
        tipo: String
    ): Long = withContext(Dispatchers.IO) {
        val request = CadastroRequest(
            nome = nome.trim(),
            prontuario = prontuario.trim(),
            email = email.trim(),
            senha = senha.trim(),
            perfil = "Profissional",
            especialidade = tipo
        )

        try {
            val response = apiService.cadastro(request)
            if (response.isSuccessful && response.body()?.dataResponse != null) {
                val created = response.body()!!.dataResponse!!
                usuarioDao.inserir(
                    UsuarioEntity(
                        id = created.id,
                        nome = created.nome,
                        prontuario = created.prontuario,
                        email = created.email ?: "",
                        senha = senha.trim(),
                        perfil = "Profissional",
                        especialidade = tipo
                    )
                )
                return@withContext created.id
            } else if (response.code() == 409) {
                throw IllegalArgumentException("Já existe um profissional com este prontuário.")
            } else {
                val msg = response.body()?.message ?: "Erro ao cadastrar profissional no webservice."
                throw RuntimeException(msg)
            }
        } catch (e: Exception) {
            if (e is IllegalArgumentException) throw e
            throw RuntimeException("Erro ao comunicar com o webservice: ${e.message ?: "falha de conexão"}")
        }
    }

    override fun observarConsultasAluno(idPaciente: Long): Flow<List<ConsultaDetalhe>> {
        repositoryScope.launch {
            try {
                sincronizarConsultas()
            } catch (_: Exception) {}
        }
        return consultaDao.listarPorAluno(idPaciente)
    }

    override fun observarConsultasProfissional(idProfissional: Long): Flow<List<ConsultaDetalhe>> {
        repositoryScope.launch {
            try {
                sincronizarConsultas()
            } catch (_: Exception) {}
        }
        return consultaDao.listarPorProfissional(idProfissional)
    }

    override fun observarDisponibilidadesAbertas(): Flow<List<DisponibilidadeDetalhe>> {
        repositoryScope.launch {
            try {
                sincronizarHorarios()
            } catch (_: Exception) {}
        }
        return horarioDao.listarDisponiveis()
    }

    override fun observarDisponibilidadesProfissional(idProfissional: Long): Flow<List<DisponibilidadeDetalhe>> {
        repositoryScope.launch {
            try {
                sincronizarHorarios()
            } catch (_: Exception) {}
        }
        return horarioDao.listarPorProfissional(idProfissional)
    }

    private val cacheMutex = kotlinx.coroutines.sync.Mutex()

    private fun mensagemErro(response: retrofit2.Response<*>, padrao: String): String =
        runCatching { org.json.JSONObject(response.errorBody()?.string().orEmpty()).optString("message") }
            .getOrNull()?.takeIf { it.isNotBlank() } ?: padrao

    private fun ConsultaDto.entidade() = ConsultaEntity(
        id = id, alunoId = alunoId, alunoNome = alunoNome,
        profissionalId = profissionalId, profissionalNome = profissionalNome,
        horarioId = horarioId, data = data, horario = horario,
        status = status, linkMeet = linkMeet
    )
    private fun HorarioDto.entidade() = HorarioEntity(
        id = id, profissionalId = profissionalId, profissionalNome = profissionalNome,
        especialidade = especialidade, data = data, horario = horario, disponivel = disponivel
    )

    override suspend fun sincronizarConsultas(): Unit = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val sessao = SessionManager.sessaoAtual ?: return@withLock
            val response = apiService.listarConsultas()
            val lista = response.body()?.dataResponse
            if (!response.isSuccessful || lista == null)
                throw RuntimeException(mensagemErro(response, "Não foi possível atualizar as consultas."))
            if (SessionManager.sessaoAtual != sessao) return@withLock
            consultaDao.substituirPorUsuario(sessao.id, sessao.perfil, lista.map { it.entidade() })
        }
    }

    override suspend fun sincronizarHorarios(): Unit = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val sessao = SessionManager.sessaoAtual ?: return@withLock
            val response = apiService.listarHorarios()
            val lista = response.body()?.dataResponse
            if (!response.isSuccessful || lista == null)
                throw RuntimeException(mensagemErro(response, "Não foi possível atualizar os horários."))
            if (SessionManager.sessaoAtual != sessao) return@withLock
            horarioDao.substituirTodos(lista.map { it.entidade() })
        }
    }

    override suspend fun criarDisponibilidade(idProfissional: Long, data: String, horaInicio: String, horaFim: String): Long = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val response = apiService.criarHorario(NovoHorarioRequest(data.trim(), horaInicio.trim()))
            val dto = response.body()?.dataResponse
            if (!response.isSuccessful || dto == null)
                throw RuntimeException(mensagemErro(response, "Erro ao cadastrar horário no webservice."))
            horarioDao.inserir(dto.entidade())
            dto.id
        }
    }

    override suspend fun agendarConsulta(idPaciente: Long, idDisponibilidade: Long): Long = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val response = apiService.criarConsulta(NovaConsultaRequest(horarioId = idDisponibilidade))
            val dto = response.body()?.dataResponse
            if (!response.isSuccessful || dto == null)
                throw RuntimeException(mensagemErro(response, "Horário indisponível para agendamento."))
            consultaDao.inserir(dto.entidade())
            horarioDao.atualizarDisponibilidade(idDisponibilidade, 0)
            dto.id
        }
    }

    private suspend fun enviarStatus(id: Long, status: String, link: String? = null): Unit = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val response = apiService.atualizarConsulta(id, AtualizarStatusRequest(status, link))
            val dto = response.body()?.dataResponse
            if (!response.isSuccessful || dto == null)
                throw RuntimeException(mensagemErro(response, "Não foi possível atualizar a consulta."))
            consultaDao.inserir(dto.entidade())
            // Não inventar estado do horário no cache: a próxima sincronização consulta o servidor.
        }
    }

    override suspend fun disponibilizarReuniao(idAgendamento: Long, linkMeet: String) =
        enviarStatus(idAgendamento, "Disponível", linkMeet)

    override suspend fun atualizarStatusConsulta(idAgendamento: Long, novoStatus: String) {
        val status = when (novoStatus.uppercase()) {
            "ATENDIDO" -> "Atendido"
            "FALTOU", "FALTA" -> "Falta"
            "DISPONÍVEL", "DISPONIVEL" -> "Disponível"
            else -> novoStatus
        }
        enviarStatus(idAgendamento, status)
    }

    override suspend fun cancelarConsulta(idAgendamento: Long) = enviarStatus(idAgendamento, "Cancelado")

    override suspend fun excluirConsulta(idAgendamento: Long): Unit = withContext(Dispatchers.IO) {
        cacheMutex.withLock {
            val response = apiService.removerConsulta(idAgendamento)
            if (!response.isSuccessful)
                throw RuntimeException(mensagemErro(response, "Não foi possível excluir o atendimento."))
            consultaDao.deletarPorId(idAgendamento)
        }
    }
}
