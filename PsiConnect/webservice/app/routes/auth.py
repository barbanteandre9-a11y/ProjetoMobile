from flask import Blueprint, jsonify, request
from flask_jwt_extended import create_access_token

from app.database.repositories import usuario_repository
from app.model.api_response import ApiResponse

auth_bp = Blueprint("auth", __name__)


@auth_bp.route("/login", methods=["POST"])
def login():
    data = request.get_json()

    prontuario = data.get("prontuario")
    senha = data.get("senha")
    perfil = data.get("perfil", "Aluno")

    usuario = usuario_repository.recuperar_login(
        prontuario=prontuario,
        senha=senha,
        perfil=perfil,
    )

    if not usuario:
        return jsonify({"message": "Prontuário, senha ou perfil inválidos"}), 401

    access_token = create_access_token(identity=str(usuario["id"]))

    return jsonify(
        {
            "access_token": access_token,
            "usuario": dict(usuario),
        }
    ), 200


@auth_bp.route("/cadastro", methods=["POST"])
def cadastro():
    data = request.get_json()

    if usuario_repository.recuperar_pelo_prontuario(data["prontuario"]):
        return jsonify(
            ApiResponse(
                dataResponse=None,
                message="Prontuário já cadastrado",
                response_code=409,
            ).to_dict()
        ), 409

    usuario = usuario_repository.inserir(
        nome=data["nome"],
        prontuario=data["prontuario"],
        email=data["email"],
        senha=data["senha"],
        perfil=data.get("perfil", "Aluno"),
        especialidade=data.get("especialidade"),
    )

    return jsonify(
        ApiResponse(
            dataResponse=dict(usuario),
            message="Usuário cadastrado com sucesso",
            response_code=201,
        ).to_dict()
    ), 201