from datetime import datetime
from zoneinfo import ZoneInfo
from app.database.connection import get_db
from app.database.repositories import horario_repository

ATIVOS = ('Aguardando', 'Disponível')
FINALIZADOS = ('Atendido', 'Falta')

class ConflitoAgendamento(Exception):
    pass

class ErroConsulta(Exception):
    def __init__(self, mensagem, codigo=409):
        super().__init__(mensagem)
        self.codigo = codigo

SELECT_CONSULTA = '''SELECT c.id, c.aluno_id, a.nome AS aluno_nome,
    c.profissional_id, p.nome AS profissional_nome, c.horario_id,
    c.data, c.horario, c.status, c.link_meet
    FROM consulta c JOIN usuario a ON a.id=c.aluno_id
    JOIN usuario p ON p.id=c.profissional_id'''

def listar_por_usuario(usuario_id, perfil):
    coluna = {'Aluno': 'c.aluno_id', 'Profissional': 'c.profissional_id'}[perfil]
    return get_db().execute(SELECT_CONSULTA + f' WHERE {coluna} = ?', (usuario_id,)).fetchall()

def recuperar_pelo_id(consulta_id):
    return get_db().execute(SELECT_CONSULTA + ' WHERE c.id = ?', (consulta_id,)).fetchone()

def inserir(aluno_id, horario_id):
    db = get_db()
    with db:
        db.execute('BEGIN IMMEDIATE')
        slot = horario_repository.recuperar_pelo_id(horario_id)
        if not slot or not slot['disponivel']:
            raise ConflitoAgendamento('Este horário não está mais disponível.')
        if not horario_repository.horario_futuro(slot['data'], slot['horario']):
            raise ConflitoAgendamento('Este horário já passou. Selecione outro.')
        conflito = db.execute('''SELECT 1 FROM consulta WHERE aluno_id=? AND data=?
            AND horario=? AND status <> 'Cancelado' ''',
            (aluno_id, slot['data'], slot['horario'])).fetchone()
        if conflito:
            raise ConflitoAgendamento('Você já possui uma consulta nesta data e horário.')
        ocupado = db.execute("SELECT 1 FROM consulta WHERE horario_id=? AND status <> 'Cancelado'", (horario_id,)).fetchone()
        if ocupado:
            raise ConflitoAgendamento('Este horário não está mais disponível.')
        reserva = db.execute('UPDATE horario SET disponivel=0 WHERE id=? AND disponivel=1', (horario_id,))
        if reserva.rowcount != 1:
            raise ConflitoAgendamento('Este horário não está mais disponível.')
        cursor = db.execute('''INSERT INTO consulta (aluno_id, profissional_id, horario_id, data, horario, status, link_meet)
            VALUES (?, ?, ?, ?, ?, 'Aguardando', '')''',
            (aluno_id, slot['profissional_id'], horario_id, slot['data'], slot['horario']))
        resultado = recuperar_pelo_id(cursor.lastrowid)
    return resultado

def _validar_dono(consulta, usuario_id, perfil):
    if consulta is None:
        raise ErroConsulta('Consulta não encontrada.', 404)
    coluna = {'Aluno': 'aluno_id', 'Profissional': 'profissional_id'}.get(perfil)
    if coluna is None or consulta[coluna] != usuario_id:
        raise ErroConsulta('Você não tem permissão para esta consulta.', 403)

def atualizar_status(consulta_id, usuario_id, perfil, status, link_meet=None):
    db = get_db()
    with db:
        db.execute('BEGIN IMMEDIATE')
        consulta = recuperar_pelo_id(consulta_id)
        _validar_dono(consulta, usuario_id, perfil)
        anterior = consulta['status']
        if anterior not in ATIVOS:
            raise ErroConsulta('Uma consulta finalizada ou cancelada não pode ser alterada.')
        if perfil == 'Aluno':
            if status != 'Cancelado':
                raise ErroConsulta('O aluno pode apenas cancelar sua consulta.', 403)
            if not horario_repository.horario_futuro(consulta['data'], consulta['horario']):
                raise ErroConsulta('Não é possível cancelar uma consulta cujo horário já começou.')
            db.execute("UPDATE consulta SET status='Cancelado', link_meet=NULL WHERE id=?", (consulta_id,))
            if consulta['horario_id'] is not None:
                db.execute('''UPDATE horario SET disponivel=1 WHERE id=? AND NOT EXISTS
                    (SELECT 1 FROM consulta WHERE horario_id=horario.id AND status <> 'Cancelado')''', (consulta['horario_id'],))
        elif perfil == 'Profissional':
            if status == 'Disponível' and anterior == 'Aguardando':
                # Preserva o fluxo existente de liberação do Meet; não cria uma reunião.
                if not isinstance(link_meet, str) or not link_meet.startswith('https://meet.google.com/') or len(link_meet) <= len('https://meet.google.com/'):
                    raise ErroConsulta('Informe um link válido do Google Meet.', 400)
                db.execute('UPDATE consulta SET status=?, link_meet=? WHERE id=?', (status, link_meet, consulta_id))
            elif status in FINALIZADOS:
                inicio = horario_repository.data_hora(consulta['data'], consulta['horario'])
                if inicio is None or inicio > datetime.now(ZoneInfo('America/Sao_Paulo')):
                    raise ErroConsulta('Só é possível finalizar a consulta a partir do horário agendado.')
                db.execute('UPDATE consulta SET status=? WHERE id=?', (status, consulta_id))
            else:
                raise ErroConsulta('Alteração de status não permitida.')
        resultado = recuperar_pelo_id(consulta_id)
    return resultado

def remover(consulta_id, usuario_id, perfil):
    db = get_db()
    with db:
        db.execute('BEGIN IMMEDIATE')
        consulta = recuperar_pelo_id(consulta_id)
        _validar_dono(consulta, usuario_id, perfil)
        if perfil != 'Profissional':
            raise ErroConsulta('Apenas o profissional pode excluir atendimentos finalizados.', 403)
        if consulta['status'] not in FINALIZADOS:
            raise ErroConsulta('Somente atendimentos finalizados podem ser excluídos.')
        db.execute('DELETE FROM consulta WHERE id=?', (consulta_id,))
        # Nunca reabrir o horário de um atendimento finalizado.
        if consulta['horario_id'] is not None:
            db.execute('UPDATE horario SET disponivel=0 WHERE id=?', (consulta['horario_id'],))
