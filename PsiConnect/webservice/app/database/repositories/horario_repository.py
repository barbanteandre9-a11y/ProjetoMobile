from app.database.connection import get_db


def listar_disponiveis(data=None):
    db = get_db()
    if data:
        return db.execute(
            """
            SELECT
                h.id,
                h.profissional_id,
                u.nome AS profissional_nome,
                u.especialidade,
                h.data,
                h.horario,
                h.disponivel
            FROM horario h
            JOIN usuario u ON u.id = h.profissional_id
            WHERE h.disponivel = 1 AND h.data = ?
            ORDER BY h.data, h.horario
            """,
            (data,),
        ).fetchall()

    return db.execute(
        """
        SELECT
            h.id,
            h.profissional_id,
            u.nome AS profissional_nome,
            u.especialidade,
            h.data,
            h.horario,
            h.disponivel
        FROM horario h
        JOIN usuario u ON u.id = h.profissional_id
        WHERE h.disponivel = 1
        ORDER BY h.data, h.horario
        """
    ).fetchall()


def recuperar_pelo_id(horario_id):
    db = get_db()
    return db.execute(
        """
        SELECT
            h.id,
            h.profissional_id,
            u.nome AS profissional_nome,
            u.especialidade,
            h.data,
            h.horario,
            h.disponivel
        FROM horario h
        JOIN usuario u ON u.id = h.profissional_id
        WHERE h.id = ?
        """,
        (horario_id,),
    ).fetchone()


def inserir(profissional_id, data, horario):
    db = get_db()
    cursor = db.execute(
        """
        INSERT INTO horario (profissional_id, data, horario, disponivel)
        VALUES (?, ?, ?, 1)
        """,
        (profissional_id, data, horario),
    )
    db.commit()
    return recuperar_pelo_id(cursor.lastrowid)


def marcar_disponibilidade(horario_id, disponivel):
    db = get_db()
    db.execute(
        "UPDATE horario SET disponivel = ? WHERE id = ?",
        (1 if disponivel else 0, horario_id),
    )
    db.commit()


def remover(horario_id):
    db = get_db()
    db.execute("DELETE FROM horario WHERE id = ?", (horario_id,))
    db.commit()