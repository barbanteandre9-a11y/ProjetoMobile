from flask import Blueprint, jsonify, request
from flask_jwt_extended import get_jwt_identity, jwt_required

from app.database.repositories import horario_repository
from app.model.api_response import ApiResponse

horarios_bp = Blueprint("horarios", __name__)


@horarios_bp.route("/horarios", methods=["GET"])
@jwt_required()
def listar():
    data = request.args.get("data")
    horarios = horario_repository.listar_disponiveis(data=data)

    return jsonify(
        ApiResponse(
            dataResponse=[dict(h) for h in horarios],
            message=None,
            response_code=200,
        ).to_dict()
    ), 200


@horarios_bp.route("/horario/new", methods=["POST"])
@jwt_required()
def inserir():
    data = request.get_json()
    profissional_id = int(get_jwt_identity())

    horario = horario_repository.inserir(
        profissional_id=profissional_id,
        data=data["data"],
        horario=data["horario"],
    )

    return jsonify(
        ApiResponse(
            dataResponse=dict(horario),
            message=None,
            response_code=201,
        ).to_dict()
    ), 201


@horarios_bp.route("/horario/<int:id>", methods=["DELETE"])
@jwt_required()
def remover(id):
    horario_repository.remover(horario_id=id)

    return jsonify(
        ApiResponse(
            dataResponse=None,
            message=None,
            response_code=200,
        ).to_dict()
    ), 200