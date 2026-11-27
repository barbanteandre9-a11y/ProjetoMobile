from flask import Blueprint, jsonify, request
from flask_jwt_extended import get_jwt_identity, jwt_required
from app.database.repositories import consulta_repository, usuario_repository
from app.model.api_response import ApiResponse

consultas_bp = Blueprint('consultas', __name__)

def resposta(dados=None, mensagem=None, codigo=200):
    return jsonify(ApiResponse(dataResponse=dados, message=mensagem, response_code=codigo).to_dict()), codigo

def usuario_atual():
    return usuario_repository.recuperar_pelo_id(int(get_jwt_identity()))

@consultas_bp.route('/consultas', methods=['GET'])
@jwt_required()
def listar():
    usuario = usuario_atual()
    if not usuario or usuario['perfil'] not in ('Aluno','Profissional'):
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    consultas = consulta_repository.listar_por_usuario(usuario['id'], usuario['perfil'])
    return resposta([dict(c) for c in consultas])

@consultas_bp.route('/consulta/new', methods=['POST'])
@jwt_required()
def inserir():
    usuario = usuario_atual()
    if not usuario or usuario['perfil'] != 'Aluno':
        return resposta(mensagem='Apenas alunos podem agendar consultas.', codigo=403)
    dados = request.get_json(silent=True)
    horario_id = dados.get('horario_id') if isinstance(dados, dict) else None
    if type(horario_id) is not int or horario_id <= 0:
        return resposta(mensagem='Selecione um horário válido.', codigo=400)
    try:
        consulta = consulta_repository.inserir(usuario['id'], horario_id)
    except consulta_repository.ConflitoAgendamento as e:
        return resposta(mensagem=str(e), codigo=409)
    return resposta(dict(consulta), 'Consulta agendada com sucesso!', 201)

@consultas_bp.route('/consulta/<int:id>', methods=['PUT'])
@jwt_required()
def atualizar(id):
    usuario = usuario_atual()
    if not usuario:
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    dados = request.get_json(silent=True)
    if not isinstance(dados, dict) or not isinstance(dados.get('status'), str):
        return resposta(mensagem='Informe um status válido.', codigo=400)
    try:
        consulta = consulta_repository.atualizar_status(id, usuario['id'], usuario['perfil'], dados['status'], dados.get('link_meet'))
    except consulta_repository.ErroConsulta as e:
        return resposta(mensagem=str(e), codigo=e.codigo)
    return resposta(dict(consulta), 'Consulta cancelada com sucesso!' if consulta['status']=='Cancelado' else 'Status atualizado com sucesso!')

@consultas_bp.route('/consulta/<int:id>', methods=['DELETE'])
@jwt_required()
def remover(id):
    usuario = usuario_atual()
    if not usuario:
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    try:
        consulta_repository.remover(id, usuario['id'], usuario['perfil'])
    except consulta_repository.ErroConsulta as e:
        return resposta(mensagem=str(e), codigo=e.codigo)
    return resposta(mensagem='Atendimento excluído com sucesso!')
