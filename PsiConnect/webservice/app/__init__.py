import click
from flask import Flask
from flask_jwt_extended import JWTManager

from app.database.connection import close_db
from app.database.init_db import init_db
from config import Config

jwt = JWTManager()


def create_app():
    app = Flask(__name__)
    app.config.from_object(Config)
    app.teardown_appcontext(close_db)

    from app.routes.auth import auth_bp
    from app.routes.consulta import consultas_bp
    from app.routes.horario import horarios_bp

    app.register_blueprint(auth_bp)
    app.register_blueprint(consultas_bp)
    app.register_blueprint(horarios_bp)

    register_commands(app)
    jwt.init_app(app)

    return app


def register_commands(app: Flask):
    @app.cli.command("init-db")
    def init_db_command():
        """Inicializa o banco de dados do PsiConnect."""
        init_db()
        click.echo("Banco de dados psiconnect.db inicializado com sucesso!")