from app.database.connection import get_db


def listar_por_usuario(usuario_id, perfil):
    db = get_db()
    coluna_filtro = "c.aluno_id" if perfil == "Aluno" else "c.profissional_id"

    return db.execute(
        f"""
        SELECT
            c.id,
            c.aluno_id,
            a.nome AS aluno_nome,
            c.profissional_id,
            p.nome AS profissional_nome,
            c.horario_id,
            c.data,
            c.horario,
            c.status,
            c.link_meet
        FROM consulta c
        JOIN usuario a ON a.id = c.aluno_id
        JOIN usuario p ON p.id = c.profissional_id
        WHERE {coluna_filtro} = ?
        ORDER BY c.data, c.horario
        """,
        (usuario_id,),
    ).fetchall()


def recuperar_pelo_id(consulta_id):
    db = get_db()
    return db.execute(
        """
        SELECT
            c.id,
            c.aluno_id,
            a.nome AS aluno_nome,
            c.profissional_id,
            p.nome AS profissional_nome,
            c.horario_id,
            c.data,
            c.horario,
            c.status,
            c.link_meet
        FROM consulta c
        JOIN usuario a ON a.id = c.aluno_id
        JOIN usuario p ON p.id = c.profissional_id
        WHERE c.id = ?
        """,
        (consulta_id,),
    ).fetchone()


def inserir(aluno_id, profissional_id, data, horario, horario_id=None, link_meet=""):
    db = get_db()
    cursor = db.execute(
        """
        INSERT INTO consulta (
            aluno_id,
            profissional_id,
            horario_id,
            data,
            horario,
            status,
            link_meet
        )
        VALUES (?, ?, ?, ?, ?, 'Aguardando', ?)
        """,
        (aluno_id, profissional_id, horario_id, data, horario, link_meet),
    )

    if horario_id is not None:
        db.execute("UPDATE horario SET disponivel = 0 WHERE id = ?", (horario_id,))

    db.commit()
    return recuperar_pelo_id(cursor.lastrowid)


def atualizar_status(consulta_id, status, link_meet=None):
    db = get_db()
    if link_meet is not None:
        db.execute(
            "UPDATE consulta SET status = ?, link_meet = ? WHERE id = ?",
            (status, link_meet, consulta_id),
        )
    else:
        db.execute(
            "UPDATE consulta SET status = ? WHERE id = ?",
            (status, consulta_id),
        )
    db.commit()
    return recuperar_pelo_id(consulta_id)


def remover(consulta_id):
    db = get_db()
    consulta = recuperar_pelo_id(consulta_id)
    if consulta and consulta["horario_id"] is not None:
        db.execute(
            "UPDATE horario SET disponivel = 1 WHERE id = ?",
            (consulta["horario_id"],),
        )
    db.execute("DELETE FROM consulta WHERE id = ?", (consulta_id,))
    db.commit()