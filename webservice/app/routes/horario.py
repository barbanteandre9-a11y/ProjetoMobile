from flask import Blueprint, jsonify, request
from flask_jwt_extended import get_jwt_identity, jwt_required
from app.database.repositories import horario_repository, usuario_repository
from app.model.api_response import ApiResponse

horarios_bp = Blueprint('horarios', __name__)

def resposta(dados=None, mensagem=None, codigo=200):
    return jsonify(ApiResponse(dataResponse=dados, message=mensagem, response_code=codigo).to_dict()), codigo

def usuario_atual():
    return usuario_repository.recuperar_pelo_id(int(get_jwt_identity()))

@horarios_bp.route('/horarios', methods=['GET'])
@jwt_required()
def listar():
    usuario = usuario_atual()
    if not usuario or usuario['perfil'] not in ('Aluno','Profissional'):
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    data = request.args.get('data')
    if usuario['perfil']=='Profissional':
        horarios = horario_repository.listar_por_profissional(usuario['id'], data)
    else:
        horarios = horario_repository.listar_disponiveis(data)
    return resposta([dict(h) for h in horarios])

@horarios_bp.route('/horario/new', methods=['POST'])
@jwt_required()
def inserir():
    usuario = usuario_atual()
    if not usuario or usuario['perfil']!='Profissional':
        return resposta(mensagem='Apenas profissionais podem disponibilizar horários.', codigo=403)
    dados = request.get_json(silent=True)
    if not isinstance(dados, dict):
        return resposta(mensagem='Data ou horário inválido.', codigo=400)
    dt = horario_repository.data_hora(dados.get('data'), dados.get('horario'))
    if dt is None:
        return resposta(mensagem='Data ou horário inválido.', codigo=400)
    data, hora = dt.strftime('%d/%m/%Y'), dt.strftime('%H:%M')
    if not horario_repository.horario_futuro(data, hora):
        return resposta(mensagem='Não é possível disponibilizar horários passados.', codigo=400)
    horario = horario_repository.inserir(usuario['id'], data, hora)
    if horario is None:
        return resposta(mensagem='Você já disponibilizou este horário para esta data.', codigo=409)
    return resposta(dict(horario), 'Horário disponibilizado com sucesso!', 201)

@horarios_bp.route('/horario/<int:id>', methods=['DELETE'])
@jwt_required()
def remover(id):
    usuario = usuario_atual()
    if not usuario or usuario['perfil']!='Profissional':
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    horario = horario_repository.recuperar_pelo_id(id)
    if not horario:
        return resposta(mensagem='Horário não encontrado.', codigo=404)
    if horario['profissional_id']!=usuario['id']:
        return resposta(mensagem='Usuário sem permissão.', codigo=403)
    if not horario_repository.remover(id, usuario['id']):
        return resposta(mensagem='Horário ocupado ou com histórico de consultas.', codigo=409)
    return resposta(mensagem='Horário excluído com sucesso!')
