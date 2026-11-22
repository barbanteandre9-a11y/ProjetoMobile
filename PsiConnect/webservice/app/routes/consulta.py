from flask import Blueprint, jsonify, request
from flask_jwt_extended import get_jwt_identity, jwt_required

from app.database.repositories import consulta_repository, horario_repository, usuario_repository
from app.model.api_response import ApiResponse

consultas_bp = Blueprint("consultas", __name__)


@consultas_bp.route("/consultas", methods=["GET"])
@jwt_required()
def listar():
    usuario_id = int(get_jwt_identity())
    usuario = usuario_repository.recuperar_pelo_id(usuario_id)

    consultas = consulta_repository.listar_por_usuario(
        usuario_id=usuario_id,
        perfil=usuario["perfil"],
    )

    return jsonify(
        ApiResponse(
            dataResponse=[dict(c) for c in consultas],
            message=None,
            response_code=200,
        ).to_dict()
    ), 200


@consultas_bp.route("/consulta/new", methods=["POST"])
@jwt_required()
def inserir():
    data = request.get_json()
    aluno_id = int(get_jwt_identity())

    horario_id = data.get("horario_id")
    if horario_id is not None:
        slot = horario_repository.recuperar_pelo_id(horario_id)
        if not slot or slot["disponivel"] == 0:
            return jsonify(
                ApiResponse(
                    dataResponse=None,
                    message="Horário indisponível",
                    response_code=400,
                ).to_dict()
            ), 400
        profissional_id = slot["profissional_id"]
        data_consulta = slot["data"]
        hora_consulta = slot["horario"]
    else:
        profissional_id = data["profissional_id"]
        data_consulta = data["data"]
        hora_consulta = data["horario"]

    consulta = consulta_repository.inserir(
        aluno_id=aluno_id,
        profissional_id=profissional_id,
        horario_id=horario_id,
        data=data_consulta,
        horario=hora_consulta,
        link_meet=data.get("link_meet", ""),
    )

    return jsonify(
        ApiResponse(
            dataResponse=dict(consulta),
            message=None,
            response_code=201,
        ).to_dict()
    ), 201


@consultas_bp.route("/consulta/<int:id>", methods=["PUT"])
@jwt_required()
def atualizar(id):
    data = request.get_json()
    consulta = consulta_repository.atualizar_status(
        consulta_id=id,
        status=data["status"],
        link_meet=data.get("link_meet"),
    )

    return jsonify(
        ApiResponse(
            dataResponse=dict(consulta),
            message=None,
            response_code=200,
        ).to_dict()
    ), 200


@consultas_bp.route("/consulta/<int:id>", methods=["DELETE"])
@jwt_required()
def remover(id):
    consulta_repository.remover(consulta_id=id)

    return jsonify(
        ApiResponse(
            dataResponse=None,
            message=None,
            response_code=200,
        ).to_dict()
    ), 200