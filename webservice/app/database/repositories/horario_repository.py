from datetime import datetime
from zoneinfo import ZoneInfo
from app.database.connection import get_db

SELECT_HORARIO = '''SELECT h.id, h.profissional_id, u.nome AS profissional_nome,
    u.especialidade, h.data, h.horario, h.disponivel
    FROM horario h JOIN usuario u ON u.id=h.profissional_id'''

def data_hora(data, horario):
    try:
        return datetime.strptime(f'{data} {horario}', '%d/%m/%Y %H:%M').replace(tzinfo=ZoneInfo('America/Sao_Paulo'))
    except (ValueError, TypeError):
        return None

def horario_futuro(data, horario):
    dt = data_hora(data, horario)
    return dt is not None and dt > datetime.now(ZoneInfo('America/Sao_Paulo'))

def listar_disponiveis(data=None):
    sql = SELECT_HORARIO + " WHERE h.disponivel=1 AND NOT EXISTS (SELECT 1 FROM consulta c WHERE c.horario_id=h.id AND c.status <> 'Cancelado')"
    params = ()
    if data:
        sql += ' AND h.data=?'
        params = (data,)
    return [h for h in get_db().execute(sql, params).fetchall() if horario_futuro(h['data'], h['horario'])]

def listar_por_profissional(profissional_id, data=None):
    sql = SELECT_HORARIO + ' WHERE h.profissional_id=?'
    params = (profissional_id,)
    if data:
        sql += ' AND h.data=?'
        params += (data,)
    return get_db().execute(sql, params).fetchall()

def recuperar_pelo_id(horario_id):
    return get_db().execute(SELECT_HORARIO + ' WHERE h.id=?', (horario_id,)).fetchone()

def inserir(profissional_id, data, horario):
    db = get_db()
    with db:
        db.execute('BEGIN IMMEDIATE')
        cursor = db.execute('''INSERT INTO horario (profissional_id,data,horario,disponivel)
            VALUES (?,?,?,1) ON CONFLICT(profissional_id,data,horario) DO NOTHING''', (profissional_id,data,horario))
        resultado = recuperar_pelo_id(cursor.lastrowid) if cursor.rowcount else None
    return resultado

def marcar_disponibilidade(horario_id, disponivel):
    db = get_db()
    with db:
        db.execute('UPDATE horario SET disponivel=? WHERE id=?', (int(bool(disponivel)), horario_id))

def remover(horario_id, profissional_id):
    db = get_db()
    with db:
        db.execute('BEGIN IMMEDIATE')
        cursor = db.execute('''DELETE FROM horario WHERE id=? AND profissional_id=? AND disponivel=1
            AND NOT EXISTS (SELECT 1 FROM consulta WHERE horario_id=horario.id)''', (horario_id, profissional_id))
        return cursor.rowcount == 1
