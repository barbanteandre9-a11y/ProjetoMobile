from app.database.connection import get_db


def recuperar_login(prontuario, senha, perfil):
    db = get_db()
    return db.execute(
        """
        SELECT id, nome, prontuario, email, perfil, especialidade
        FROM usuario
        WHERE prontuario = ?
          AND senha = ?
          AND perfil = ?
        """,
        (prontuario, senha, perfil),
    ).fetchone()


def recuperar_pelo_id(usuario_id):
    db = get_db()
    return db.execute(
        """
        SELECT id, nome, prontuario, email, perfil, especialidade
        FROM usuario
        WHERE id = ?
        """,
        (usuario_id,),
    ).fetchone()


def recuperar_pelo_prontuario(prontuario):
    db = get_db()
    return db.execute(
        "SELECT id FROM usuario WHERE prontuario = ?",
        (prontuario,),
    ).fetchone()


def inserir(nome, prontuario, email, senha, perfil, especialidade=None):
    db = get_db()
    cursor = db.execute(
        """
        INSERT INTO usuario (nome, prontuario, email, senha, perfil, especialidade)
        VALUES (?, ?, ?, ?, ?, ?)
        """,
        (nome, prontuario, email, senha, perfil, especialidade),
    )
    db.commit()
    return recuperar_pelo_id(cursor.lastrowid)